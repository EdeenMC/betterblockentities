package betterblockentities.mixin.render.immediate.blockentity.chest;

/* local */
import betterblockentities.client.gui.config.ConfigCache;

/* minecraft */
import net.minecraft.client.renderer.Sheets;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Sheets.class)
public class SheetsMixin {
    /** Applies Christmas texture override to immediate chest rendering. */
    @ModifyVariable(method = "chooseMaterial(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/level/block/state/properties/ChestType;Z)Lnet/minecraft/client/resources/model/Material;", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static boolean useChristmasTextures(boolean vanillaChristmasTextures) {
        return vanillaChristmasTextures || (ConfigCache.optimizeChests && ConfigCache.christmasChests);
    }
}
