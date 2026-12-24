package com.aetherforge;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AetherConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue COLLECTOR_BASE_GEN;
    public static final ModConfigSpec.IntValue COLLECTOR_SKY_BONUS;
    public static final ModConfigSpec.IntValue COLLECTOR_NIGHT_BONUS;
    public static final ModConfigSpec.BooleanValue FURNACE_DOUBLE_ORES;
    public static final ModConfigSpec.IntValue OBELISK_RANGE;
    public static final ModConfigSpec.DoubleValue OBELISK_DAMAGE;
    public static final ModConfigSpec.IntValue CHRONO_RADIUS;
    public static final ModConfigSpec.IntValue FE_PER_AETHER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("aether_network");
        COLLECTOR_BASE_GEN = b.comment("Base Aether generated per tick by Aether Collector")
                .defineInRange("collectorBaseGen", 8, 1, 200);
        COLLECTOR_SKY_BONUS = b.comment("Bonus Aether per tick when Collector sees the sky")
                .defineInRange("collectorSkyBonus", 6, 0, 200);
        COLLECTOR_NIGHT_BONUS = b.comment("Bonus Aether per tick during night")
                .defineInRange("collectorNightBonus", 8, 0, 200);
        FE_PER_AETHER = b.comment("Forge Energy (FE) equivalent per 1 Aether for mod compatibility")
                .defineInRange("fePerAether", 4, 1, 100);
        b.pop();

        b.push("machines");
        FURNACE_DOUBLE_ORES = b.comment("If true, Runic Furnace doubles raw iron, gold, copper, and aether ore")
                .define("furnaceDoubleOres", true);
        OBELISK_RANGE = b.comment("Attack range of the Aether Obelisk in blocks")
                .defineInRange("obeliskRange", 10, 4, 24);
        OBELISK_DAMAGE = b.comment("Magic damage dealt per shot by the Aether Obelisk")
                .defineInRange("obeliskDamage", 6.0, 1.0, 40.0);
        CHRONO_RADIUS = b.comment("Tick acceleration radius of the Chrono Coil")
                .defineInRange("chronoRadius", 4, 1, 8);
        b.pop();

        SPEC = b.build();
    }

    private AetherConfig() {}
}
