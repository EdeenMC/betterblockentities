package betterblockentities.mixin.core;

/* local */
import betterblockentities.client.render.immediate.blockentity.extentions.BlockEntityExt;
import betterblockentities.client.render.immediate.blockentity.misc.LidControllerSync;

/* minecraft */
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/* mixin */
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    /**
     * Synchronizes the new chest half after its block entity is created but before
     * the renderer is notified, preventing it from briefly rendering as a closed chest.
     */
    @Inject(method = "setBlocksDirty", at = @At("HEAD"))
    private void bbe$syncLidControllerBeforeRenderUpdate(BlockPos blockPos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        LidControllerSync.sync((ClientLevel)(Object)this, blockPos, newState);
    }

    @Inject(method = "setServerVerifiedBlockState", at = @At("TAIL"))
    public void bbe$syncLidControllers(BlockPos blockPos, BlockState blockState, int i, CallbackInfo ci) {
        LidControllerSync.sync((ClientLevel)(Object)this, blockPos, blockState);
    }

    /**
     * keep the being broken flag of block entities in sync with the block breaking map, so extractBlockEntity only
     * has to check a boolean. only runs on block breaking updates.
     */
    @WrapOperation(
            method = "destroyBlockProgress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/BlockDestructionProgress;updateTick(J)V"
            )
    )
    public void bbe$onBlockBreakStart(BlockDestructionProgress instance, long l, Operation<Void> original, @Local(name = "pos") BlockPos pos) {
        this.bbe$setBreaking(pos, true);

        original.call(instance, l);
    }

    @WrapOperation(
            method = "destroyBlockProgress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;removeProgress(Lnet/minecraft/server/level/BlockDestructionProgress;)V"
            )
    )
    public void bbe$onBlockBreakEnd(ClientLevel instance, BlockDestructionProgress blockDestructionProgress, Operation<Void> original) {
        original.call(instance, blockDestructionProgress);

        BlockPos removedPos = blockDestructionProgress.getPos();
        var remainingProgress = instance.destructionProgress().get(removedPos.asLong());
        this.bbe$setBreaking(removedPos, remainingProgress != null && !remainingProgress.isEmpty());
    }

    @Unique
    private void bbe$setBreaking(BlockPos pos, boolean breaking) {
        /* CHECK only returns an existing block entity and never creates one */
        BlockEntity blockEntity = ((ClientLevel)(Object)this).getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        if (blockEntity == null) return;

        ((BlockEntityExt)blockEntity).bbe$setBeingBroken(breaking);
    }
}
