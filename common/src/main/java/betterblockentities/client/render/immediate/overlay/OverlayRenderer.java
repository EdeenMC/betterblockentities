package betterblockentities.client.render.immediate.overlay;

/* local */
import betterblockentities.client.render.immediate.blockentity.extentions.BlockEntityExt;
import betterblockentities.client.render.immediate.blockentity.misc.RenderingMode;

/* minecraft */
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.level.block.entity.BlockEntity;

/* mojang */
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;

/* java/misc */

public final class OverlayRenderer {
    private OverlayRenderer() { }

    public static <S> boolean manageCrumblingOverlay(BlockEntity blockEntity, PoseStack poseStack, Model<? super S> model, S state, int light, int overlayCoords, int tint, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        return manageCrumblingOverlay(blockEntity, poseStack, model, state, light, overlayCoords, tint, crumblingOverlay, OverlayDrawPhase.BEFORE_TRANSLUCENT_TERRAIN);
    }

    public static <S> boolean manageCrumblingOverlay(BlockEntity blockEntity, PoseStack poseStack, Model<? super S> model, S state, int light, int overlayCoords, int tint, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, OverlayDrawPhase phase) {
        if (crumblingOverlay == null)
            return false;

        BlockEntityExt blockEntityExt = (BlockEntityExt)blockEntity;
        if (blockEntityExt.bbe$getRenderingMode() == RenderingMode.TERRAIN && blockEntityExt.bbe$isTerrainMeshReady()) {
            OverlayNodeCollection.submitCrumblingOverlay(poseStack, model, state, light, overlayCoords, tint, crumblingOverlay, phase);
            return true;
        }
        return false;
    }

    public static <S> void submitCrumblingOverlay(PoseStack poseStack, Model<? super S> model, S state, int light, int overlayCoords, int tint, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        OverlayNodeCollection.submitCrumblingOverlay(poseStack, model, state, light, overlayCoords, tint, crumblingOverlay, OverlayDrawPhase.BEFORE_TRANSLUCENT_TERRAIN);
    }

    public static void renderCrumblingOverlays(MultiBufferSource.BufferSource crumblingBufferSource, PoseStack poseStack, OverlayDrawPhase phase) {
        for (OverlayNodeCollection.OverlaySubmit<?> submit : OverlayNodeCollection.getSubmits(phase)) {
            renderSubmit(crumblingBufferSource, poseStack, submit);
        }

        /* clear submits right after we pushed to the buffer (don't wait until end frame) */
        OverlayNodeCollection.clearSubmits(phase);
    }

    private static <S> void renderSubmit(MultiBufferSource.BufferSource crumblingBufferSource, PoseStack poseStack, OverlayNodeCollection.OverlaySubmit<S> submit) {
        poseStack.pushPose();
        poseStack.last().set(submit.poseStack());

        renderCrumblingOverlay(
                crumblingBufferSource,
                submit.crumblingOverlay(),
                submit.model(),
                submit.state(),
                poseStack,
                submit.lightCoords(),
                submit.overlayCoords(),
                submit.tintedColor()
        );

        poseStack.popPose();
    }

    private static <S> void renderCrumblingOverlay(MultiBufferSource.BufferSource crumblingBufferSource, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay, Model<? super S> model, S state, PoseStack poseStack, int i, int j, int k) {
        VertexConsumer crumblingBuffer = new SheetedDecalTextureGenerator(
                crumblingBufferSource.getBuffer(ModelBakery.DESTROY_TYPES.get(crumblingOverlay.progress())),
                crumblingOverlay.cameraPose(),
                1.0F
        );

        if (state != null) model.setupAnim(state);

        model.renderToBuffer(poseStack, crumblingBuffer, i, j, k);
    }
}
