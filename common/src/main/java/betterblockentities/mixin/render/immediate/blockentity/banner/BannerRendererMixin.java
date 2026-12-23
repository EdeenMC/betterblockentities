package betterblockentities.mixin.render.immediate.blockentity.banner;

/* local */
import betterblockentities.client.render.immediate.blockentity.misc.CrumblingOverlayConsumer;
import betterblockentities.platform.GlobalScope;

/* minecraft */
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.util.Mth;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(BannerRenderer.class)
public abstract class BannerRendererMixin {
    @ModifyArg(
            method = "render(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Mth;cos(F)F"
            )
    )
    private float useBannerPhase(float angle, @Local(argsOnly = true) MultiBufferSource bufferSource) {
        return bufferSource instanceof CrumblingOverlayConsumer.CrumblingOnlyBufferSource
                ? Mth.TWO_PI * GlobalScope.bannerPhase
                : angle;
    }
}
