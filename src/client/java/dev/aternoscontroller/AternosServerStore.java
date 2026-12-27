package dev.aternoscontroller;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class AternosServerStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aternos-controller.txt");
    private static final Pattern ADDRESS = Pattern.compile("^[A-Za-z0-9](?:[A-Za-z0-9.-]{0,251}[A-Za-z0-9])?(?::[0-9]{1,5})?$");
    private static final List<String> SERVERS = new ArrayList<>();
    private AternosServerStore() {}

    public static synchronized List<String> all() { return List.copyOf(SERVERS); }

    public static synchronized boolean add(String address) {
        String clean = address == null ? "" : address.trim();
        if (clean.isEmpty() || clean.length() > 255 || !ADDRESS.matcher(clean).matches() || SERVERS.contains(clean)) return false;
        int colon = clean.lastIndexOf(':');
        if (colon > 0) {
            try {
                int port = Integer.parseInt(clean.substring(colon + 1));
                if (port < 1 || port > 65535) return false;
            } catch (NumberFormatException ignored) { return false; }
        }
        if (clean.contains("..") || clean.startsWith(".") || clean.endsWith(".")) return false;
        SERVERS.add(clean);
        save();
        return true;
    }

    public static synchronized void remove(String address) {
        if (SERVERS.remove(address)) save();
    }

    public static synchronized void load() {
        SERVERS.clear();
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String clean = line.trim();
                    if (isValid(clean) && !SERVERS.contains(clean)) SERVERS.add(clean);
                }
            }
        } catch (IOException e) {
            AternosControllerClient.LOGGER.error("Could not load saved server addresses", e);
        }
    }

    private static boolean isValid(String address) {
        if (address == null || address.length() > 255 || !ADDRESS.matcher(address).matches()) return false;
        if (address.contains("..") || address.startsWith(".") || address.endsWith(".")) return false;
        int colon = address.lastIndexOf(':');
        if (colon > 0) {
            try {
                int port = Integer.parseInt(address.substring(colon + 1));
                return port >= 1 && port <= 65535;
            } catch (NumberFormatException ignored) { return false; }
        }
        return true;
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, SERVERS, StandardCharsets.UTF_8);
        } catch (IOException e) {
            AternosControllerClient.LOGGER.error("Could not save server addresses", e);
        }
    }
}
