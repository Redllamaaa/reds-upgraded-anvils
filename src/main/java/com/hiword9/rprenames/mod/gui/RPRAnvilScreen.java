package com.hiword9.rprenames.mod.gui;

import net.minecraft.world.item.ItemStack;

public interface RPRAnvilScreen {
    void rprenames$init();

    void rprenames$updatedName();

    void rprenames$updatedItem(int slotId, ItemStack stack);
}
