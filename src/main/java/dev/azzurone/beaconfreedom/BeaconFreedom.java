package dev.azzurone.beaconfreedom;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BeaconFreedom implements ModInitializer {
    public static final String MOD_ID = "beacon_freedom";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Beacon Freedom loaded. Mining penalties are disabled only within active beacon ranges.");
    }
}
