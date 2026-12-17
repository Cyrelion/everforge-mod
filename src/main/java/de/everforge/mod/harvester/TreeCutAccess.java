package de.everforge.mod.harvester;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

final class TreeCutAccess {
    private static final boolean OPEN_PAC = ModList.get().isLoaded("openpartiesandclaims");

    static boolean allows(Level level, Contraption contraption, BlockPos target) {
        return level.isClientSide || !OPEN_PAC || Claims.allows(level, contraption, target);
    }

    // Keep references to the optional integration out of the common class's signatures.
    private static final class Claims {
        static boolean allows(Level level, Contraption contraption, BlockPos target) {
            // Same effective assembly/placement anchor and protection check as OpenPAC's
            // tickBreaker hook. Check secondary tree cuts and instant plants here as well.
            return contraption instanceof xaero.pac.common.server.core.accessor.ICreateContraption actor
                && xaero.pac.common.server.core.ServerCore.isCreateModAllowed(level, target, actor);
        }
    }

    static boolean requestBreak(MovementContext context, ServerLevel level, BlockPos pos, BlockState state) {
        if (!allows(level, context.contraption, pos))
            return false;
        // A global [Minecraft] player has no relationship to this contraption. Use Create's
        // per-actor player without borrowing a player's identity or granting permissions.
        if (!(context.temporaryData instanceof DeployerFakePlayer)) {
            var player = new DeployerFakePlayer(level, null);
            player.onMinecartContraption = context.contraption instanceof MountedContraption;
            context.temporaryData = player;
        }
        var player = (DeployerFakePlayer) context.temporaryData;
        player.setPos(context.position);
        var event = new BlockEvent.BreakEvent(level, pos, state, player);
        NeoForge.EVENT_BUS.post(event);
        return !event.isCanceled() && level.getBlockState(pos) == state;
    }

    static void release(MovementContext context) {
        if (context.temporaryData instanceof DeployerFakePlayer player) {
            player.discard();
            context.temporaryData = null;
        }
    }
}
