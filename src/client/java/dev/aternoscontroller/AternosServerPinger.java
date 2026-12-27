package dev.aternoscontroller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AternosServerPinger {
    public record Status(String label, boolean online, int playersOnline, int playersMax, String version, long latencyMs) {
        public static Status checking() { return new Status("Checking...", false, -1, -1, "", -1); }
        public static Status offline() { return new Status("Offline / Unreachable", false, -1, -1, "", -1); }
        public String summary() {
            if (!online) return label;
            String players = playersOnline >= 0 ? "  •  " + playersOnline + "/" + playersMax : "";
            String ver = version.isBlank() ? "" : "  •  " + version;
            return "Online  •  " + latencyMs + " ms" + players + ver;
        }
    }

    private static final Map<String, Status> CACHE = new ConcurrentHashMap<>();
    private AternosServerPinger() {}

    public static Status get(String address) {
        return CACHE.getOrDefault(address, new Status("Not checked", false, -1, -1, "", -1));
    }

    public static void refresh(String address) {
        CACHE.put(address, Status.checking());
        Thread worker = new Thread(() -> CACHE.put(address, ping(address)), "aternos-ping-" + address);
        worker.setDaemon(true);
        worker.start();
    }

    private static Status ping(String address) {
        String host = address;
        int port = 25565;
        int colon = address.lastIndexOf(':');
        if (colon > 0 && address.indexOf(':') == colon) {
            host = address.substring(0, colon);
            try { port = Integer.parseInt(address.substring(colon + 1)); }
            catch (NumberFormatException ignored) { return Status.offline(); }
        }
        if (host.isBlank() || port < 1 || port > 65535) return Status.offline();

        long started = System.nanoTime();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 3500);
            socket.setSoTimeout(3500);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            java.io.ByteArrayOutputStream handshakeBytes = new java.io.ByteArrayOutputStream();
            DataOutputStream handshake = new DataOutputStream(handshakeBytes);
            writeVarInt(handshake, 0);
            writeVarInt(handshake, -1);
            writeString(handshake, host);
            handshake.writeShort(port);
            writeVarInt(handshake, 1);
            writePacket(out, handshakeBytes.toByteArray());

            java.io.ByteArrayOutputStream requestBytes = new java.io.ByteArrayOutputStream();
            writeVarInt(new DataOutputStream(requestBytes), 0);
            writePacket(out, requestBytes.toByteArray());

            readVarInt(in);
            int packetId = readVarInt(in);
            if (packetId != 0) return Status.offline();
            int jsonLength = readVarInt(in);
            if (jsonLength < 1 || jsonLength > 1_000_000) return Status.offline();
            byte[] jsonBytes = in.readNBytes(jsonLength);
            if (jsonBytes.length != jsonLength) return Status.offline();
            String json = new String(jsonBytes, StandardCharsets.UTF_8);

            int online = numberAfter(json, "\\\"online\\\"\\s*:\\s*(\\d+)", -1);
            int max = numberAfter(json, "\\\"max\\\"\\s*:\\s*(\\d+)", -1);
            String version = stringAfter(json, "\\\"name\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");
            try {
                java.io.ByteArrayOutputStream pingBytes = new java.io.ByteArrayOutputStream();
                DataOutputStream pingPacket = new DataOutputStream(pingBytes);
                writeVarInt(pingPacket, 1);
                pingPacket.writeLong(System.currentTimeMillis());
                writePacket(out, pingBytes.toByteArray());
                readVarInt(in);
                int responseId = readVarInt(in);
                if (responseId == 1) in.readLong();
            } catch (IOException ignored) {
                // A valid status response is enough to report the server as online.
            }
            long latency = (System.nanoTime() - started) / 1_000_000L;
            return new Status("Online", true, online, max, version, latency);
        } catch (Exception ignored) {
            return Status.offline();
        }
    }

    private static int numberAfter(String input, String regex, int fallback) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(input);
        if (!m.find()) return fallback;
        try { return Integer.parseInt(m.group(1)); } catch (NumberFormatException e) { return fallback; }
    }

    private static String stringAfter(String input, String regex) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex).matcher(input);
        return m.find() ? m.group(1).replace("\\/", "/") : "";
    }

    private static void writePacket(DataOutputStream out, byte[] packet) throws IOException {
        writeVarInt(out, packet.length);
        out.write(packet);
        out.flush();
    }
    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }
    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & -128) != 0) {
            out.writeByte(value & 127 | 128);
            value >>>= 7;
        }
        out.writeByte(value);
    }
    private static int readVarInt(DataInputStream in) throws IOException {
        int value = 0, position = 0;
        byte current;
        do {
            current = in.readByte();
            value |= (current & 127) << position;
            position += 7;
            if (position >= 32) throw new IOException("VarInt too long");
        } while ((current & 128) != 0);
        return value;
    }
}
