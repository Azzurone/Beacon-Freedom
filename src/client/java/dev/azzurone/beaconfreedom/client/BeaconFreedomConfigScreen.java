package dev.azzurone.beaconfreedom.client;

import dev.azzurone.beaconfreedom.NatureBlessingConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BeaconFreedomConfigScreen {
    private BeaconFreedomConfigScreen() {}

    public static Screen build(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("beacon_freedom.config.title"))
            .setSavingRunnable(NatureBlessingConfig::save);

        ConfigCategory nature = builder.getOrCreateCategory(
            Component.translatable("beacon_freedom.config.nature")
        );
        ConfigEntryBuilder entries = builder.entryBuilder();

        nature.addEntry(entries.startBooleanToggle(
                Component.translatable("beacon_freedom.config.enabled"),
                NatureBlessingConfig.enabled)
            .setDefaultValue(true)
            .setSaveConsumer(value -> NatureBlessingConfig.enabled = value)
            .build());

        nature.addEntry(entries.startIntSlider(
                Component.translatable("beacon_freedom.config.stage1"),
                NatureBlessingConfig.stage1Bonus, 0, 100)
            .setDefaultValue(10)
            .setSaveConsumer(value -> NatureBlessingConfig.stage1Bonus = value)
            .build());
        nature.addEntry(entries.startIntSlider(
                Component.translatable("beacon_freedom.config.stage2"),
                NatureBlessingConfig.stage2Bonus, 0, 100)
            .setDefaultValue(15)
            .setSaveConsumer(value -> NatureBlessingConfig.stage2Bonus = value)
            .build());
        nature.addEntry(entries.startIntSlider(
                Component.translatable("beacon_freedom.config.stage3"),
                NatureBlessingConfig.stage3Bonus, 0, 100)
            .setDefaultValue(20)
            .setSaveConsumer(value -> NatureBlessingConfig.stage3Bonus = value)
            .build());
        nature.addEntry(entries.startIntSlider(
                Component.translatable("beacon_freedom.config.stage4"),
                NatureBlessingConfig.stage4Bonus, 0, 100)
            .setDefaultValue(30)
            .setSaveConsumer(value -> NatureBlessingConfig.stage4Bonus = value)
            .build());

        return builder.build();
    }
}
