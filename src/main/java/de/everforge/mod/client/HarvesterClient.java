package de.everforge.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import de.everforge.mod.EverforgeMod;
import de.everforge.mod.harvester.AdvancedHarvesterEntity;
import de.everforge.mod.harvester.Harvesters;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = EverforgeMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class HarvesterClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("create"))
            event.enqueueWork(HarvesterPonder::install);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        if (ModList.get().isLoaded("create"))
            event.registerBlockEntityRenderer(Harvesters.TYPE.get(), Renderer::new);
    }

    private static final class Renderer extends SmartBlockEntityRenderer<AdvancedHarvesterEntity> {
        Renderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected void renderSafe(AdvancedHarvesterEntity entity, float ticks, PoseStack pose,
                                  MultiBufferSource buffers, int light, int overlay) {
            super.renderSafe(entity, ticks, pose, buffers, light, overlay);
            var state = entity.getBlockState();
            var blade = CachedBuffers.partial(AllPartialModels.HARVESTER_BLADE, state);
            HarvesterRenderer.transform(entity.getLevel(), state.getValue(BlockStateProperties.HORIZONTAL_FACING),
                blade, 0, new Vec3(0, 6, 9));
            blade.light(light).renderInto(pose, buffers.getBuffer(RenderType.cutoutMipped()));
        }
    }
}
