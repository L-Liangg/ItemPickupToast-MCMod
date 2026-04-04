package com.liang.itempickuptoast.config;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen lastScreen;

    private MaxVisibleToastSlider maxVisibleToastsSlider;
    private ToastDisplayTimeSlider toastDisplayTimeSlider;
    private ToastRemoveDelaySlider toastRemoveDelaySlider;

    private static class MaxVisibleToastSlider extends AbstractSliderButton {
        public MaxVisibleToastSlider(int x, int y, int width, int height) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Component.empty(),
                    (double) (ModConfig.MAX_VISIBLE_TOASTS.get() - 1) / 9.0
            );

            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Max visible toasts: " + getValue()));
        }

        @Override
        protected void applyValue() {
            ModConfig.MAX_VISIBLE_TOASTS.set(getValue());
        }

        public int getValue() {
            return (int)(value * 9) + 1;
        }
    }

    private static class ToastDisplayTimeSlider extends AbstractSliderButton {
        public ToastDisplayTimeSlider(int x, int y, int width, int height) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Component.empty(),
                    (double) (ModConfig.TOAST_DISPLAY_TIME.get() - 1000) / 4000.0
            );

            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Toast display time: " + (double) getValue() / 1000.0 + "s"));
        }

        @Override
        protected void applyValue() {
            ModConfig.TOAST_DISPLAY_TIME.set(getValue());
        }

        public long getValue() {
            return Math.round(value * 8) * 500L + 1000; // nhảy 500ms, từ 1000 đến 5000
        }
    }

    private static class ToastRemoveDelaySlider extends AbstractSliderButton {
        public ToastRemoveDelaySlider(int x, int y, int width, int height) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Component.empty(),
                    (double) (ModConfig.TOAST_REMOVE_DELAY.get() - 100) / 2900.0
            );

            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Toast remove delay: " + (double) getValue() / 1000.0 + "s"));
        }

        @Override
        protected void applyValue() {
            ModConfig.TOAST_REMOVE_DELAY.set(getValue());
        }

        public long getValue() {
            return Math.round(value * 29) * 100L + 100; // nhảy 100ms, từ 100 đến 3000
        }
    }

    public ConfigScreen(Screen lastScreen) {
        super(Component.literal("Item Pickup Toast Config"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(
                CycleButton.<ModConfig.Position>builder(pos -> Component.literal(
                        pos.name().replace("_", " ").charAt(0) +
                        pos.name().replace("_", " ").substring(1).toLowerCase())
                        )
                        .withValues(ModConfig.Position.values())
                        .withInitialValue(ModConfig.TOAST_POSITION.get())
                        .create(width / 2 - 100,
                                50,
                                200,
                                20,
                                Component.literal("Position"),
                                (button, value) ->
                                        ModConfig.TOAST_POSITION.set(value)
                        )
        );

        maxVisibleToastsSlider = new MaxVisibleToastSlider(
                        width / 2 - 100,
                        80,
                        200,
                        20
                );
        this.addRenderableWidget(maxVisibleToastsSlider);

        toastDisplayTimeSlider = new ToastDisplayTimeSlider(
                        width / 2 - 100,
                        110,
                        200,
                        20
                );
        this.addRenderableWidget(toastDisplayTimeSlider);

        toastRemoveDelaySlider = new ToastRemoveDelaySlider(
                        width / 2 - 100,
                        140,
                        200,
                        20
                );
        this.addRenderableWidget(toastRemoveDelaySlider);

        this.addRenderableWidget(
                Button.builder(Component.literal("Done"), button -> this.onClose())
                        .bounds(width / 2 - 100, 170, 200, 20)
                        .build()
        );
    }

    @Override
    public void onClose() {
        ModConfig.MAX_VISIBLE_TOASTS.set(maxVisibleToastsSlider.getValue());
        ModConfig.TOAST_DISPLAY_TIME.set(toastDisplayTimeSlider.getValue());
        ModConfig.TOAST_REMOVE_DELAY.set(toastRemoveDelaySlider.getValue());
        ModConfig.SPEC.save();
        assert this.minecraft != null;
        this.minecraft.setScreen(lastScreen);
    }
}
