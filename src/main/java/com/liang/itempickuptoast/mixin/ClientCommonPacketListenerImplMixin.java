package com.liang.itempickuptoast.mixin;

import com.liang.itempickuptoast.data.ModState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerImplMixin {
    @Inject(method = "send", at = @At("HEAD"))
    public void onSend(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ServerboundPlayerActionPacket p) {
            if (p.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
                Minecraft mc = Minecraft.getInstance();

                if (mc.player == null) return;

                ItemStack offhandItem = mc.player.getOffhandItem();

                if (!offhandItem.isEmpty()) {
                    ModState.pendingOffhandSwaps.removeIf(s -> ItemStack.isSameItemSameComponents(s, offhandItem));
                    ModState.pendingOffhandSwaps.add(offhandItem.copy());
                }
            }
        }
    }
}
