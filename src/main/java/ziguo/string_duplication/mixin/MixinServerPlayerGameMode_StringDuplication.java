package ziguo.string_duplication.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ziguo.string_duplication.StringDuplication;

/**
 * When a player left-clicks tripwire with shears, disarm the entire chain
 * instead of breaking. Intercepts destroyBlock before it calls removeBlock.
 */
@Mixin(ServerPlayerGameMode.class)
public class MixinServerPlayerGameMode_StringDuplication {

    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void stringDup$cancelShearsTripwireDestroy(BlockPos blockPos, CallbackInfoReturnable<Boolean> cir) {
        if (!StringDuplication.enabled) return;

        BlockState blockState = this.player.level().getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof TripWireBlock tripWireBlock)) return;

        if (this.player.getMainHandItem().getItem() instanceof ShearsItem
                || this.player.getOffhandItem().getItem() instanceof ShearsItem) {
            Level level = this.player.level();

            // Disarm the clicked block
            level.setBlock(blockPos, blockState.setValue(TripWireBlock.DISARMED, true), Block.UPDATE_NONE);

            // Disarm the entire connected tripwire chain in all horizontal directions
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos currentPos = blockPos.relative(direction);
                for (int i = 0; i < 42; i++) {
                    BlockState currentState = level.getBlockState(currentPos);
                    if (currentState.is(tripWireBlock)) {
                        level.setBlock(currentPos, currentState.setValue(TripWireBlock.DISARMED, true), Block.UPDATE_NONE);
                        currentPos = currentPos.relative(direction);
                    } else {
                        break;
                    }
                }
            }

            level.gameEvent(this.player, GameEvent.SHEAR, blockPos);
            cir.setReturnValue(true);
        }
    }
}
