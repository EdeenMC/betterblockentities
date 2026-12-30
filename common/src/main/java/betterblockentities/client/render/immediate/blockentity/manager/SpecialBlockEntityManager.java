package betterblockentities.client.render.immediate.blockentity.manager;

/* local */
import betterblockentities.client.gui.config.ConfigCache;

/* minecraft */
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* java/misc */
import org.jspecify.annotations.Nullable;

/**
 * Special cases where we might need special behavior : push the render-state at all times etc...
 */
public final class SpecialBlockEntityManager {
    private SpecialBlockEntityManager() {}

    public static @Nullable BlockEntityRenderState extractManagedState(BlockEntity blockEntity, CameraRenderState cameraRenderState, float partialTicks, ModelFeatureRenderer.CrumblingOverlay breakProgress, boolean isGloballyRendered) {
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity == null) {
            return null;
        }

        if (blockEntity instanceof SignBlockEntity signBlockEntity) {
            return SignManager.extractSignState(
                    cameraEntity,
                    signBlockEntity,
                    cameraRenderState,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );
        }
        else if (blockEntity instanceof ShelfBlockEntity shelfBlockEntity) {
            return ShelfManager.extractShelfState(
                    shelfBlockEntity,
                    cameraRenderState,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );
        }
        else if (blockEntity instanceof CampfireBlockEntity campfireBlockEntity) {
            return CampfireManager.extractCampfireState(
                    campfireBlockEntity,
                    cameraRenderState,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );
        }
        return null;
    }

    private static class CampfireManager {
        private static @Nullable BlockEntityRenderState extractCampfireState(
                CampfireBlockEntity blockEntity,
                CameraRenderState cameraRenderState,
                float partialTicks,
                ModelFeatureRenderer.CrumblingOverlay breakProgress,
                boolean isGloballyRendered
        ) {
            /* only gets here when it has items, see CampfireBlockEntityMixin */
            return Minecraft.getInstance().getBlockEntityRenderDispatcher().tryExtractRenderState(
                    blockEntity,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );
        }
    }

    private static class ShelfManager {
        private static @Nullable BlockEntityRenderState extractShelfState(
                ShelfBlockEntity blockEntity,
                CameraRenderState cameraRenderState,
                float partialTicks,
                ModelFeatureRenderer.CrumblingOverlay breakProgress,
                boolean isGloballyRendered
        ) {
            /* only gets here when it has items, see ShelfBlockEntityMixin */
            return Minecraft.getInstance().getBlockEntityRenderDispatcher().tryExtractRenderState(
                    blockEntity,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );
        }
    }

    private static class SignManager {
        private static @Nullable BlockEntityRenderState extractSignState(
                Entity cameraEntity,
                SignBlockEntity blockEntity,
                CameraRenderState cameraRenderState,
                float partialTicks,
                ModelFeatureRenderer.CrumblingOverlay breakProgress,
                boolean isGloballyRendered)
        {
            if (!ConfigCache.signText) {
                return null;
            }

            if (!checkDistanceToCamera(cameraEntity, blockEntity)) {
                return null;
            }

            if (!ConfigCache.signTextCulling) {
                return Minecraft.getInstance().getBlockEntityRenderDispatcher().tryExtractRenderState(
                        blockEntity,
                        partialTicks,
                        breakProgress,
                        isGloballyRendered
                );
            }

            boolean drawFront = isCameraFrontFacing(blockEntity, cameraRenderState);

            /* if the side facing the camera has no text, don't extract this render-state */
            if (!blockEntity.getText(drawFront ? SignTextSlot.FRONT : SignTextSlot.BACK).hasMessage(false)) {
                return null;
            }

            SignRenderState editorState = Minecraft.getInstance().getBlockEntityRenderDispatcher().tryExtractRenderState(
                    blockEntity,
                    partialTicks,
                    breakProgress,
                    isGloballyRendered
            );

            if (editorState == null) {
                return null;
            }

            /* invalidate the side facing away so it doesn't render */
            if (drawFront) {
                editorState.backText = null;
            } else {
                editorState.frontText = null;
            }

            return editorState;
        }

        private static boolean isCameraFrontFacing(SignBlockEntity blockEntity, CameraRenderState cameraRenderState) {
            BlockState blockState = blockEntity.getBlockState();
            SignBlock signBlock = (SignBlock)blockState.getBlock();
            BlockPos blockPos = blockEntity.getBlockPos();
            Vec3 camPos = cameraRenderState.pos;

            Vec3 off = signBlock.getSignHitboxCenterPosition(blockState);
            double sx = blockPos.getX() + off.x;
            double sz = blockPos.getZ() + off.z;

            /* vector from sign center to camera (XZ only) */
            double dx = camPos.x - sx;
            double dz = camPos.z - sz;

            /* fast side test: dot(frontNormal, toCam) > 0, front normal is derived from the sign's yaw degrees */
            double rotRad = signBlock.getYRotationDegrees(blockState) * (Math.PI / 180.0);
            double nx = -Math.sin(rotRad);
            final double nz =  Math.cos(rotRad);

            /* small epsilon, reduces flicker */
            return (nx * dx + nz * dz) > 1e-3;
        }

        private static boolean checkDistanceToCamera(Entity cameraEntity, SignBlockEntity blockEntity) {
            double maxDistSq = (double) ConfigCache.signTextRenderDistance * (double) ConfigCache.signTextRenderDistance;

            var pos = blockEntity.getBlockPos();
            double cx = pos.getX() + 0.5;
            double cy = pos.getY() + 0.5;
            double cz = pos.getZ() + 0.5;

            if (cameraEntity.distanceToSqr(cx, cy, cz) > maxDistSq) {
                return false;
            }

            return true;
        }
    }
}
