package com.liang.itempickuptoast.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfig {
    public enum Position {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, BOTTOM_CENTER
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<Position> TOAST_POSITION;
    public static final ForgeConfigSpec.IntValue MAX_VISIBLE_TOASTS;
    public static final ForgeConfigSpec.LongValue TOAST_DISPLAY_TIME;
    public static final ForgeConfigSpec.LongValue TOAST_REMOVE_DELAY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        TOAST_DISPLAY_TIME = builder.comment("Time a toast is displayed (milliseconds)")
                                    .defineInRange(
                                            "toastDisplayTime",
                                            3000L,
                                            1000L,
                                            5000L
                                    );

        TOAST_REMOVE_DELAY = builder.comment("Delay between toast removals (milliseconds)")
                                    .defineInRange(
                                            "toastRemoveDelay",
                                            500L,
                                            100L,
                                            3000L
                                    );

        MAX_VISIBLE_TOASTS = builder.comment("Maximum number of toasts visible at once")
                                    .defineInRange(
                                            "maxVisibleToasts",
                                            3,
                                            1,
                                            10
                                    );

        TOAST_POSITION = builder.comment("Position of the toasts (TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, BOTTOM_CENTER)")
                                .defineEnum(
                                        "toastPosition",
                                        Position.BOTTOM_RIGHT
                                );

        SPEC = builder.build();
    }
}
