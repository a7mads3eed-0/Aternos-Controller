package dev.aternoscontroller;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AternosServerStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aternos-controller.txt");
    private static final List<String> SERVERS = new ArrayList<>();
    private AternosServerStore() {}
    public static synchronized List<String> all() { return List.copyOf(SERVERS); }
    public static synchronized boolean add(String address) {
        String clean = address == null ? "" : address.trim();
        if (clean.isEmpty() || clean.length() > 255 || clean.contains(" ") || SERVERS.contains(clean)) return false;
        SERVERS.add(clean); save(); return true;
    }
    public static synchronized void remove(String address) { if (SERVERS.remove(address)) save(); }
    public static synchronized void load() {
        SERVERS.clear();
        try {
            if (Files.exists(FILE)) for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String clean = line.trim();
                if (!clean.isEmpty() && !clean.contains(" ") && !SERVERS.contains(clean)) SERVERS.add(clean);
            }
        } catch (IOException e) { AternosControllerClient.LOGGER.error("Could not load saved server addresses", e); }
    }
    private static synchronized void save() {
        try { Files.createDirectories(FILE.getParent()); Files.write(FILE, SERVERS, StandardCharsets.UTF_8); }
        catch (IOException e) { AternosControllerClient.LOGGER.error("Could not save server addresses", e); }
    }
}