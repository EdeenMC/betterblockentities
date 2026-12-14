package betterblockentities.mixin.core;

/* local */
import betterblockentities.client.gui.DebugScreen;
import betterblockentities.platform.GlobalScope;

/* minecraft */
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesMixin {
    /**
     * since 26.4 debug screen entries are registered into BuiltInClientRegistries.DEBUG_SCREEN_ENTRY,
     * register ours alongside the vanilla ones before the registry is frozen
     */
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void bbe$registerDebugEntry(WritableRegistry<DebugScreenEntry> registry, CallbackInfo ci) {
        Registry.register(registry, GlobalScope.DEBUG_KEY, new DebugScreen());
    }
}
