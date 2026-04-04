package com.liang.itempickuptoast.data;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModState {
    public static final List<ItemStack> pendingOffhandSwaps = new CopyOnWriteArrayList<>();
}
