package dev.azzurone.beaconfreedom;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NatureBlessingConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("beacon-freedom.json");

    public static boolean enabled = true;
    public static int stage1Bonus = 10;
    public static int stage2Bonus = 15;
    public static int stage3Bonus = 20;
    public static int stage4Bonus = 30;

    private NatureBlessingConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            NatureBlessingConfig loaded = GSON.fromJson(reader, NatureBlessingConfig.class);
            if (loaded != null) {
                enabled = loaded.enabled;
                stage1Bonus = clamp(loaded.stage1Bonus);
                stage2Bonus = clamp(loaded.stage2Bonus);
                stage3Bonus = clamp(loaded.stage3Bonus);
                stage4Bonus = clamp(loaded.stage4Bonus);
            }
        } catch (Exception exception) {
            BeaconFreedom.LOGGER.error("Could not load Beacon Freedom configuration.", exception);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(new Snapshot(enabled, stage1Bonus, stage2Bonus, stage3Bonus, stage4Bonus), writer);
            }
        } catch (Exception exception) {
            BeaconFreedom.LOGGER.error("Could not save Beacon Freedom configuration.", exception);
        }
    }

    public static int bonusForStage(int stage) {
        if (!enabled) return 0;
        return switch (stage) {
            case 1 -> stage1Bonus;
            case 2 -> stage2Bonus;
            case 3 -> stage3Bonus;
            case 4 -> stage4Bonus;
            default -> 0;
        };
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private record Snapshot(boolean enabled, int stage1Bonus, int stage2Bonus, int stage3Bonus, int stage4Bonus) {}
}
