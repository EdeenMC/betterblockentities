package betterblockentities.mixin.render.immediate.blockentity;

/* local */
import betterblockentities.client.gui.config.ConfigCache;

/* minecraft */
import net.minecraft.client.renderer.blockentity.ChestRenderer;

/* mixin */
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChestRenderer.class)
public class ChestRendererMixin {
    /** Makes vanilla's Christmas check follow our Christmas chest option. */
    @ModifyReturnValue(method = "xmasTextures", at = @At("RETURN"))
    private static boolean bbe$useChristmasTextures(boolean vanillaChristmasTextures) {
        return ConfigCache.optimizeChests ? ConfigCache.christmasChests : vanillaChristmasTextures;
    }
}
