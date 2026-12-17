package de.everforge.mod.mixin;

import java.util.List;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// TreeCutter only exposes a bulk destroy method. Read its selection without invoking that method.
@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.saw.TreeCutter$Tree", remap = false)
public interface TreeSelection {
    @Accessor("logs") List<BlockPos> everforge$logs();
    @Accessor("leaves") List<BlockPos> everforge$leaves();
    @Accessor("attachments") List<BlockPos> everforge$attachments();
}
