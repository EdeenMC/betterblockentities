package betterblockentities.mixin.render.immediate.blockentity;

/* local */
import betterblockentities.client.gui.config.ConfigCache;
import betterblockentities.client.render.immediate.blockentity.extentions.BlockEntityExt;
import betterblockentities.client.render.immediate.blockentity.manager.InstancedBlockEntityManager;

/* minecraft */
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/* mixin */
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxBlockEntityMixin {
    @Unique private final InstancedBlockEntityManager manager = new InstancedBlockEntityManager((BlockEntity)(Object)this);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bbe$init(CallbackInfo ci) {
        BlockEntity blockEntity = (BlockEntity)(Object)this;
        BlockEntityExt ext = (BlockEntityExt)(Object)blockEntity;

        ext.bbe$setOptKind(InstancedBlockEntityManager.OptKind.SHULKER);

        ext.bbe$setSupportedBlockEntity(
                blockEntity.getType() == BlockEntityType.SHULKER_BOX
        );
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private static void bbe$onTick(Level level, BlockPos blockPos, BlockState blockState, ShulkerBoxBlockEntity shulkerBoxBlockEntity, CallbackInfo ci) {
        /*
         * shulker boxes also tick on the integrated server, so skip those. our managers are only meant for the
         * client's block entities, and ManagerTasks isn't thread safe
         */
        if (!level.isClientSide()) return;

        ShulkerBoxBlockEntityMixin self = (ShulkerBoxBlockEntityMixin)(Object)shulkerBoxBlockEntity;
        BlockEntityExt ext = (BlockEntityExt)(Object)shulkerBoxBlockEntity;

        if (ext.bbe$isSupportedBlockEntity()) {
            self.manager.tick(shulkerBoxBlockEntity.getProgress(0.5f) > 0.01f, ConfigCache.shulkerAnims);
        }
    }
}
