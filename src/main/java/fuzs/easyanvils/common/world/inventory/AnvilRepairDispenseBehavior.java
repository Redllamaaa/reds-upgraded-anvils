package fuzs.easyanvils.common.world.inventory;

import com.mojang.serialization.MapCodec;
import fuzs.easyanvils.common.EasyAnvils;
import fuzs.easyanvils.common.config.ServerConfig;
import fuzs.easyanvils.common.handler.ItemInteractionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dispensing an iron block at an anvil repairs it. Prepended to the iron block's vanilla behaviors by {@code DispenserBlockMixin}.
 */
public enum AnvilRepairDispenseBehavior implements DispenseBehavior {
    INSTANCE;

    // never serialized, only needed to satisfy the interface
    private static final MapCodec<AnvilRepairDispenseBehavior> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack itemStack) {
        if (!EasyAnvils.CONFIG.get(ServerConfig.class).miscellaneous.anvilRepairing) return DispenseResult.failure();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos blockPos = source.pos().relative(direction);
        BlockState blockState = source.level().getBlockState(blockPos);
        if (!blockState.is(BlockTags.ANVIL)) return DispenseResult.failure();
        if (!ItemInteractionHandler.tryRepairAnvil(source.level(), blockPos, blockState)) {
            return DispenseResult.stoppingFailure();
        }
        itemStack.shrink(1);
        return DispenseResult.success(itemStack);
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return CODEC;
    }
}
