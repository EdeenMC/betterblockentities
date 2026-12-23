package betterblockentities.mixin.render;

/* local */
import betterblockentities.client.render.immediate.overlay.OverlayDrawPhase;
import betterblockentities.client.render.immediate.overlay.OverlayRenderer;

/* minecraft */
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

/* mojang */
import com.mojang.blaze3d.vertex.PoseStack;

/* mixin */
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FeatureRenderDispatcher.class)
public class FeatureRenderDispatcherMixin {
    @Shadow @Final private MultiBufferSource.BufferSource crumblingBufferSource;

    /* called right after translucent terrain */
    @Inject(method = "renderTranslucentParticles", at = @At("HEAD"))
    private void bbe$renderAfterTranslucentTerrain(CallbackInfo ci) {
        OverlayRenderer.renderCrumblingOverlays(this.crumblingBufferSource, new PoseStack(), OverlayDrawPhase.AFTER_TRANSLUCENT_TERRAIN);
        this.crumblingBufferSource.endBatch();
    }
}
