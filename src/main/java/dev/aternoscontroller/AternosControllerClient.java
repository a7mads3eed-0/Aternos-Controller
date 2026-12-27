package dev.aternoscontroller;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AternosControllerClient implements ClientModInitializer {
    public static final String MOD_ID = "aternos_controller";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Aternos Controller loaded. Initial project scaffold is ready.");
    }
}
