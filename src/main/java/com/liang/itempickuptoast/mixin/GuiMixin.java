package com.liang.itempickuptoast.mixin;

import com.liang.itempickuptoast.config.ModConfig;
import com.liang.itempickuptoast.data.ToastQueue;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Unique private static final int itempickuptoast$MAX_NAME_WIDTH = 60;
    @Unique private static final int itempickuptoast$COUNT_OFFSET_X = 80;

    @Inject(method = "render", at = @At("TAIL"))
    public void onRenderPost(GuiGraphics graphics, DeltaTracker dt, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        ToastQueue.Entry head = ToastQueue.queue.peek();

        if (head != null && head.isExpired()) {
            ToastQueue.queue.poll();
        }

        if (player == null || mc.screen != null || ToastQueue.queue.isEmpty()) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int x,y;

        switch(ModConfig.TOAST_POSITION.get()) {
            case TOP_LEFT -> {
                x = 2;
                y = 2;
            }
            case TOP_RIGHT -> {
                x = screenWidth - 100;
                y = 2;
            }
            case BOTTOM_LEFT -> {
                x = 2;
                y = screenHeight - (ModConfig.MAX_VISIBLE_TOASTS.get() * 20);
            }
            case BOTTOM_RIGHT -> {
                x = screenWidth - 100;
                y = screenHeight - (ModConfig.MAX_VISIBLE_TOASTS.get() * 20);
            }
            default -> {
                x = (screenWidth - 100) / 2;
                y = screenHeight - 35 - (ModConfig.MAX_VISIBLE_TOASTS.get() * 20);
            }
        }

        itempickuptoast$renderToasts(graphics, mc, x, y);
    }

    @Unique
    private void itempickuptoast$renderToasts(GuiGraphics graphics, Minecraft mc, int x, int y) {
        int offsetY = 0;
        int renderedCount = 0;
        for(ToastQueue.Entry item : ToastQueue.queue) {
            if (renderedCount >= ModConfig.MAX_VISIBLE_TOASTS.get()) break;

            graphics.renderItem(item.stack, x, y + offsetY);

            Component name = item.stack.getHoverName();

            int nameWidth = mc.font.width(name);

            if (nameWidth > itempickuptoast$MAX_NAME_WIDTH) {
                FormattedText trimmed =
                        mc.font.substrByWidth(name,itempickuptoast$MAX_NAME_WIDTH - mc.font.width("..."));
                FormattedText nameWithSuffix =
                        FormattedText.composite(trimmed, FormattedText.of("..."));
                FormattedCharSequence display =
                        Language.getInstance().getVisualOrder(nameWithSuffix);

                graphics.drawString(
                        mc.font,
                        display,
                        x + 20,
                        y + 4 + offsetY,
                        0xFFFFFF,
                        true
                );
            } else {
                graphics.drawString(
                        mc.font,
                        name,
                        x + 20,
                        y + 4 + offsetY,
                        0xFFFFFF,
                        true
                );
            }

            String stackCount = "x" + item.stack.getCount();

            graphics.drawString(
                    mc.font,
                    stackCount,
                    x + itempickuptoast$COUNT_OFFSET_X,
                    y + 4 + offsetY,
                    0xFFFFFF,
                    true
            );

            offsetY += 20;
            renderedCount ++;
        }
    }
}


