package de.everforge.mod;

import de.everforge.mod.compat.enderlink.EnderVaultNetwork;
import de.everforge.mod.harvester.Harvesters;
import net.neoforged.bus.api.IEventBus;
import de.everforge.mod.server.audit.PlayerCommandAudit;
import de.everforge.mod.server.audit.PlayerPresenceTracker;
import de.everforge.mod.server.create.CreateLogisticsNetworkManager;
import de.everforge.mod.server.opac.OpenPacAutoMode;
import de.everforge.mod.server.opac.OpenPacServerForceloadHotfix;
import de.everforge.mod.server.ratatouille.CompostConfig;
import de.everforge.mod.server.worldedit.WorldEditOpenPacIntegration;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Common entry point for the Everforge Mod.
 *
 * Client-only branding lives below de.everforge.mod.client. Optional server
 * integrations are installed only when their runtime mods are present.
 */
@Mod(EverforgeMod.MOD_ID)
public final class EverforgeMod {
    public static final String MOD_ID = "everforge_mod";

    public EverforgeMod(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, CompostConfig.SPEC, "everforge-compost-server.toml");
        PlayerCommandAudit.install();
        PlayerPresenceTracker.install();
        bus.addListener(EnderVaultNetwork::register);

        ModList mods = ModList.get();
        if (mods.isLoaded("create")) {
            Harvesters.register(bus);
            CreateLogisticsNetworkManager.install();
        }
        if (mods.isLoaded("openpartiesandclaims")) {
            OpenPacServerForceloadHotfix.install();
            OpenPacAutoMode.install();
        }
        if (mods.isLoaded("worldedit") && mods.isLoaded("openpartiesandclaims")) {
            WorldEditOpenPacIntegration.install();
        }
    }
}
