package betterblockentities.mixin.render;

/* local */
import betterblockentities.client.render.immediate.blockentity.extentions.BlockEntityExt;

/* minecraft */
import betterblockentities.platform.GlobalScope;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/* mojang */
import com.mojang.blaze3d.vertex.PoseStack;

/* mixin */
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* java/misc */
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.SortedSet;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Shadow private ClientLevel level;
    @Shadow @Final private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

    /**
     * keep the being broken flag of block entities in sync with the block breaking map, so extractBlockEntity only
     * has to check a boolean. only runs on block breaking updates.
     */
    @WrapOperation(
            method = "destroyBlockProgress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/BlockDestructionProgress;updateTick(I)V"
            )
    )
    private void bbe$onBlockBreakStart(BlockDestructionProgress instance, int tick, Operation<Void> original, @Local(argsOnly = true) BlockPos pos) {
        this.bbe$setBreaking(pos, true);

        original.call(instance, tick);
    }

    @WrapOperation(
            method = "destroyBlockProgress",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;removeProgress(Lnet/minecraft/server/level/BlockDestructionProgress;)V"
            )
    )
    private void bbe$onBlockBreakEnd(LevelRenderer instance, BlockDestructionProgress blockDestructionProgress, Operation<Void> original) {
        original.call(instance, blockDestructionProgress);

        BlockPos removedPos = blockDestructionProgress.getPos();
        SortedSet<BlockDestructionProgress> remainingProgress = this.destructionProgress.get(removedPos.asLong());
        this.bbe$setBreaking(removedPos, remainingProgress != null && !remainingProgress.isEmpty());
    }

    @Unique
    private void bbe$setBreaking(BlockPos pos, boolean breaking) {
        if (this.level == null) return;

        /* CHECK only returns an existing block entity and never creates one */
        BlockEntity blockEntity = this.level.getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK);
        if (blockEntity == null) return;

        ((BlockEntityExt)blockEntity).bbe$setBeingBroken(breaking);
    }

    @Inject(at = @At("HEAD"), method = "cullTerrain")
    private void bbe$captureFrustum(Camera camera, Frustum frustum, boolean bl, CallbackInfo ci) {
        GlobalScope.frustum = frustum;
    }

    @Inject(at = @At("HEAD"), method = "extractLevel")
    private void bbe$updateAltRenderDispatcher(DeltaTracker deltaTracker, Camera camera, float deltaPartialTick, CallbackInfo ci) {
        GlobalScope.altRenderDispatcher.prepare(camera.position());
    }

    @Inject(at = @At("HEAD"), method = "submitBlockEntities")
    private void bbe$updateSignRenderState(CallbackInfo ci) {
        GlobalScope.limitVanillaSignRendering = true;
    }

    /*
     *  give ourselves a lower priority so we can make sure this executes before any other mixins here
    */
    @Inject(method = "submitBlockEntities", at = @At("RETURN"), order = 900)
    private void bbe$submitAltRenderers(PoseStack poseStack, LevelRenderState levelRenderState, SubmitNodeStorage submitNodeStorage, CallbackInfo ci) {
        GlobalScope.limitVanillaSignRendering = false;

        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        double camX = cameraPos.x();
        double camY = cameraPos.y();
        double camZ = cameraPos.z();

        for (BlockEntityRenderState renderState : GlobalScope.altBlockEntityRenderStates) {
            BlockPos blockPos = renderState.blockPos;
            poseStack.pushPose();
            poseStack.translate(blockPos.getX() - camX, blockPos.getY() - camY, blockPos.getZ() - camZ);
            GlobalScope.altRenderDispatcher.submit(
                    renderState, poseStack, submitNodeStorage, levelRenderState.cameraRenderState
            );
            poseStack.popPose();
        }
    }


    @Inject(at = @At("TAIL"), method = "renderLevel")
    private void bbe$clearRenderStates(CallbackInfo ci) {
        GlobalScope.altBlockEntityRenderStates.clear();
        GlobalScope.altRenderDispatcher.clearStateRendererPairs();
    }
}
