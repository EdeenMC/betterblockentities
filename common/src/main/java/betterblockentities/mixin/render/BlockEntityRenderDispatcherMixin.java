package betterblockentities.mixin.render;

import betterblockentities.platform.GlobalScope;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    /**
     * runs at HEAD so the alt renderers (and with them AltRenderers' override set) are recreated before vanilla
     * calls BlockEntityRenderers.createEntityRenderers further down in this method, which reads that override set
     * to decide whether to swap in the dummy renderer. at TAIL that read saw the previous reload's overrides.
     */
    @Inject(method = "onResourceManagerReload", at = @At("HEAD"))
    private void bbe$reloadAltDispatcher(ResourceManager resourceManager, CallbackInfo ci) {
        GlobalScope.altRenderDispatcher.onResourceManagerReload(resourceManager);
    }
}
