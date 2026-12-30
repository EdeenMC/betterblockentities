package betterblockentities.mixin.render.immediate.blockentity;

/* local */
import betterblockentities.client.render.immediate.blockentity.extentions.BlockEntityExt;
import betterblockentities.client.render.immediate.blockentity.manager.InstancedBlockEntityManager;

/* minecraft */
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignBlockEntity.class)
public class SignBlockEntityMixin {
    @Shadow private SignText frontText;
    @Shadow private SignText backText;

    @Inject(method = "<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("TAIL"))
    private void bbe$init(CallbackInfo ci) {
        BlockEntity blockEntity = (BlockEntity)(Object)this;
        BlockEntityExt ext = (BlockEntityExt)(Object)this;

        ext.bbe$setTerrainMeshReady(true);
        ext.bbe$setOptKind(InstancedBlockEntityManager.OptKind.SIGN);

        ext.bbe$setSupportedBlockEntity(
                blockEntity.getType() == BlockEntityTypes.SIGN ||
                blockEntity.getType() == BlockEntityTypes.HANGING_SIGN
        );
    }

    /**
     * Runs whenever the text changes. Blank signs have nothing extra to render,
     * so we turn their special manager off to skip checks they don't need.
     */
    @Inject(method = {"setText", "loadAdditional", "applyImplicitComponents"}, at = @At("TAIL"))
    private void bbe$updateSpecialManager(CallbackInfo ci) {
        boolean hasText = this.frontText.hasMessage(false) || this.backText.hasMessage(false);
        ((BlockEntityExt)(Object)this).bbe$setSpecialManager(hasText);
    }
}
