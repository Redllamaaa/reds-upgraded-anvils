package fuzs.easyanvils.common.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fuzs.easyanvils.common.world.inventory.AnvilRepairDispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(DispenserBlock.class)
abstract class DispenserBlockMixin {

    @ModifyReturnValue(method = "getDispenseMethods", at = @At("RETURN"))
    protected List<DispenseBehavior> getDispenseMethods(List<DispenseBehavior> behaviors, ServerLevel level, ItemStack itemStack) {
        if (!itemStack.is(Items.IRON_BLOCK)) return behaviors;
        List<DispenseBehavior> result = new ArrayList<>(behaviors.size() + 1);
        result.add(AnvilRepairDispenseBehavior.INSTANCE);
        result.addAll(behaviors);
        return result;
    }
}
