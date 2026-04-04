package com.liang.itempickuptoast.data;

import net.minecraft.world.item.ItemStack;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ToastQueue {
    public static long lastRemoveTime;

    public static class Entry {
        public final ItemStack stack;
        public final long removeTime;

        public Entry(ItemStack stack, long removeTime) {
            this.stack = stack;
            this.removeTime = removeTime;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() >= removeTime;
        }
    }
    public static final Queue<Entry> queue = new ConcurrentLinkedQueue<>();
}
