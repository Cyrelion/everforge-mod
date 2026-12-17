package de.everforge.mod.client;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

final class HarvesterPonder implements PonderPlugin {
    static void install() {
        PonderIndex.addPlugin(new HarvesterPonder());
    }

    @Override
    public String getModId() {
        return "everforge";
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ResourceLocation.fromNamespaceAndPath(getModId(), "advanced_mechanical_harvester"))
            .addStoryBoard("selective_harvest", (scene, util) -> {
                scene.title("selective_harvest", "Harvesting roots while keeping fungi");
                scene.configureBasePlate(0, 0, 5);
                scene.world().showSection(util.select().layer(0), Direction.UP);
                scene.idle(5);
                scene.world().showSection(util.select().layer(1), Direction.DOWN);
                scene.idle(10);
                scene.overlay().showText(75)
                    .text("Before assembly, set the front filter to allow roots and Nether sprouts.")
                    .pointAt(util.vector().centerOf(2, 1, 3));
                scene.idle(85);
                scene.world().setBlock(util.grid().at(1, 1, 1), Blocks.AIR.defaultBlockState(), true);
                scene.world().setBlock(util.grid().at(3, 1, 1), Blocks.AIR.defaultBlockState(), true);
                scene.overlay().showText(70)
                    .text("The fungus stays on the nylium and can grow into a huge fungus.")
                    .pointAt(util.vector().centerOf(2, 1, 1));
                scene.idle(80);
            });

        helper.forComponents(ResourceLocation.fromNamespaceAndPath(getModId(), "advanced_mechanical_tree_harvester"))
            .addStoryBoard("tree_protection", (scene, util) -> {
                scene.title("tree_protection", "Protecting plants while felling trees");
                scene.configureBasePlate(0, 0, 5);
                scene.world().showSection(util.select().layer(0), Direction.UP);
                scene.idle(5);
                scene.world().showSection(util.select().layer(1), Direction.DOWN);
                scene.idle(10);
                scene.overlay().showText(75)
                    .text("Without a filter the tool stays idle. Insert a List Filter in allow mode.")
                    .pointAt(util.vector().centerOf(2, 1, 3));
                scene.idle(85);
                scene.world().setBlock(util.grid().at(1, 1, 1), Blocks.AIR.defaultBlockState(), true);
                scene.world().setBlock(util.grid().at(3, 1, 1), Blocks.AIR.defaultBlockState(), true);
                scene.overlay().showText(70)
                    .text("Matches are protected. Include the warped fungus and soil to clear only the roots and wart block.")
                    .pointAt(util.vector().centerOf(2, 1, 1));
                scene.idle(80);
            });
    }
}
