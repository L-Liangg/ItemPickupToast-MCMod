package com.liang.itempickuptoast.mixin;

import com.liang.itempickuptoast.config.ModConfig;
import com.liang.itempickuptoast.data.ModState;
import com.liang.itempickuptoast.data.ToastQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Unique private ItemStack itempickuptoast$prevStack = ItemStack.EMPTY;

    @Inject(method = "handleContainerSetSlot", at = @At("HEAD"))
    public void onSetSlotHead(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (packet.getContainerId() != 0 && packet.getContainerId() != -2) return;
        int packetSlot = packet.getSlot();

        // 0-4 là bàn chế tạo 2x2 nên không lấy
        // Bỏ luôn hiển thị các vật phẩm được đưa vào slot 45 (tay trái) do có nhiều xung đột
        if (packetSlot < 5 || packetSlot >= 45) {
            return;
        }

        // Packet slot index khác với Inventory slot index ở vùng hotbar:
        // Packet:    inventory chính = 9-35, hotbar = 36-44, giáp = 5-8
        // Inventory: inventory chính = 9-35, hotbar = 0-8  , giáp = 41-44
        // Nên cần đồng bộ lại cho đúng
        int inventorySlot = packetSlot >= 36 ? packetSlot - 36 :
                            packetSlot < 9 ? packetSlot + 36 : packetSlot;

        itempickuptoast$prevStack = mc.player.getInventory().getItem(inventorySlot).copy();
    }

    @Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
    public void onSetSlot(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (packet.getContainerId() != 0 && packet.getContainerId() != -2) return;

        int slot = packet.getSlot();

        if (slot < 5 || slot >= 45) return;

        ItemStack newStack = packet.getItem();

        if (!ModState.pendingOffhandSwaps.isEmpty()) {
            ItemStack foundPending = ModState.pendingOffhandSwaps.stream()
                    .filter(stack -> ItemStack.isSameItemSameComponents(stack, newStack))
                    .findFirst()
                    .orElse(null);

            if (foundPending != null && foundPending.getCount() == newStack.getCount()) {
                ModState.pendingOffhandSwaps.remove(foundPending);
                return;
            }
        }

        if (!newStack.isEmpty()) {
            ItemStack toAdd = newStack.copy();

            if (ItemStack.isSameItemSameComponents(toAdd, itempickuptoast$prevStack)) {

                int addedCount = newStack.getCount() - itempickuptoast$prevStack.getCount();

                if (addedCount <= 0) {
                    itempickuptoast$prevStack = ItemStack.EMPTY;
                    return;
                } else {
                    toAdd.setCount(addedCount);
                }
            }

            long now = System.currentTimeMillis();
            long removeTime = ToastQueue.queue.isEmpty() ?
                    now + ModConfig.TOAST_DISPLAY_TIME.get() :
                    Math.max(
                            ToastQueue.lastRemoveTime + ModConfig.TOAST_REMOVE_DELAY.get(),
                            now + ModConfig.TOAST_DISPLAY_TIME.get()
                    );
            ToastQueue.lastRemoveTime = removeTime;
            ToastQueue.queue.add(new ToastQueue.Entry(toAdd, removeTime));
        }

        itempickuptoast$prevStack = ItemStack.EMPTY;
    }
}
