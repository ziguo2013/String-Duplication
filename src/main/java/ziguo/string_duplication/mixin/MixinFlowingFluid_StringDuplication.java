package ziguo.string_duplication.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ziguo.string_duplication.StringDuplication;

/**
 * When water flow spreads into a disarmed tripwire, the fluid drops the item
 * via beforeDestroyingBlock then places water via setBlock. We re-place the
 * tripwire after spreadTo completes, so water will try again next tick,
 * dropping another item each time - recreating the MC-270548 duplication.
 */
@Mixin(FlowingFluid.class)
public class MixinFlowingFluid_StringDuplication {

    @Inject(method = "spreadTo", at = @At("TAIL"))
    private void stringDup$duplicateOnFluidSpread(
            LevelAccessor levelAccessor,
            BlockPos blockPos,
            BlockState blockState,
            Direction direction,
            FluidState fluidState,
            CallbackInfo ci
    ) {
        if (!StringDuplication.enabled) return;
        if (!(blockState.getBlock() instanceof TripWireBlock)) return;
        if (!blockState.getValue(TripWireBlock.DISARMED)) return;

        // Re-place the disarmed tripwire so water will try again next fluid tick.
        levelAccessor.setBlock(blockPos, blockState, 2); // UPDATE_CLIENTS, no neighbor updates
    }
}
