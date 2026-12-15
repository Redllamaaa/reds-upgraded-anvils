package fuzs.easyanvils.common.init;

import fuzs.easyanvils.common.EasyAnvils;
import fuzs.easyanvils.common.world.inventory.ModAnvilMenu;
import fuzs.easyanvils.common.world.level.block.entity.AnvilBlockEntity;
import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collections;

public class ModRegistry {
    static final RegistryManager REGISTRIES = RegistryManager.from(EasyAnvils.MOD_ID);
    public static final Holder.Reference<BlockEntityType<AnvilBlockEntity>> ANVIL_BLOCK_ENTITY_TYPE = REGISTRIES.registerBlockEntityType(
            "anvil",
            AnvilBlockEntity::new,
            Collections::emptySet);
    public static final Holder.Reference<MenuType<ModAnvilMenu>> ANVIL_MENU_TYPE = REGISTRIES.registerMenuType("repair",
            ModAnvilMenu::new);

    public static final TagKey<Block> UNALTERED_ANVILS_BLOCK_TAG = TagKey.create(Registries.BLOCK, EasyAnvils.id("unaltered_anvils"));

    public static void bootstrap() {
        // NO-OP
    }
}
