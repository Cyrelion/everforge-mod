package de.everforge.mod.server.ratatouille;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-authoritative compatibility settings for the optional Ratatouille mod. */
public final class CompostConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLE_FLUID_STRATIFICATION;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("compostTower");
        ENABLE_FLUID_STRATIFICATION = builder
            .comment("Keep Ratatouille's height-dependent fluid extraction. Set false to allow output fluids on every tower layer.")
            .define("enableFluidStratification", true);
        builder.pop();
        SPEC = builder.build();
    }

    private CompostConfig() {}

    public static boolean unrestrictedExtraction() {
        // During loading/unloading, preserve the original behavior until the server spec exists.
        return SPEC.isLoaded() && !ENABLE_FLUID_STRATIFICATION.get();
    }
}
