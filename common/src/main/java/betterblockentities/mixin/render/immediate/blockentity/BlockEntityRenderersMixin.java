package betterblockentities.mixin.render.immediate.blockentity;

/* local */
import betterblockentities.render.AltRenderers;
import betterblockentities.client.render.immediate.blockentity.renderers.*;

/* minecraft */
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

/* mixin */
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/* java/misc */
import java.util.Set;

@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {
    /**
     * block entity types whose vanilla renderer bbe swaps out for a dummy renderer when another
     * renderer overrides them via the api
     */
    @Unique
    private static final Set<BlockEntityType<?>> bbe$MANAGED_TYPES = Set.of(
            BlockEntityTypes.SIGN,
            BlockEntityTypes.HANGING_SIGN,
            BlockEntityTypes.CHEST,
            BlockEntityTypes.ENDER_CHEST,
            BlockEntityTypes.TRAPPED_CHEST,
            BlockEntityTypes.BANNER,
            BlockEntityTypes.SHULKER_BOX,
            BlockEntityTypes.BELL,
            BlockEntityTypes.DECORATED_POT,
            BlockEntityTypes.COPPER_GOLEM_STATUE
    );

    @Unique
    private static final BlockEntityRendererProvider<?, ?> bbe$DUMMY_PROVIDER = ctx -> new BBEDummyRenderer();

    /**
     * since 26.4 renderer providers live in a frozen registry (BuiltInClientRegistries.BLOCK_ENTITY_RENDERER),
     * so instead of re-registering providers on every reload we swap the looked up provider here.
     * createEntityRenderers runs on every resource reload, so changes to renderer overrides are still picked up.
     * 
     * we can't just skip the renderer (return null) as the renderer seems to be tied to whether the block-entity
     * itself gets added to a render section, the dummy renderer basically does nothing.
     */
    @WrapOperation(
            method = "createEntityRenderers",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/Registry;getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"
            )
    )
    private static Object bbe$swapOverriddenRenderers(Registry<?> registry, ResourceKey<?> key, Operation<Object> original, @Local BlockEntityType<?> blockEntityType) {
        Object provider = original.call(registry, key);

        if (provider != null && bbe$MANAGED_TYPES.contains(blockEntityType) && AltRenderers.hasRendererOverride(blockEntityType)) {
            return bbe$DUMMY_PROVIDER;
        }
        return provider;
    }
}
