package betterblockentities.mixin.render;

/* minecraft */
import betterblockentities.client.render.immediate.overlay.OverlayRenderer;
import betterblockentities.platform.GlobalScope;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;

/* java/misc */
import org.joml.Matrix4f;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(at = @At("HEAD"), method = "setupRender")
    private void captureFrustum(Camera camera, Frustum frustum, boolean hasForcedFrustum, boolean spectator, CallbackInfo ci) {
        GlobalScope.frustum = frustum;
    }

    @Inject(at = @At("TAIL"), method = "renderSectionLayer")
    private void renderOverlaysAfterTranslucentTerrain(RenderType renderType, double x, double y, double z, Matrix4f modelView, Matrix4f projection, CallbackInfo ci) {
        if (renderType == RenderType.translucent()) {
            OverlayRenderer.afterTranslucentTerrain().endBatch();
        }
    }
}
