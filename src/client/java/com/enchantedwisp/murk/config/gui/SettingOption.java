package com.enchantedwisp.murk.config.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public abstract class SettingOption {
    public static final int ROW_HEIGHT = 20;

    protected final String name;
    protected final String tooltip;

    protected SettingOption(String name, String tooltip) {
        this.name = name;
        this.tooltip = tooltip;
    }

    public int controlWidth() {
        return 120;
    }

    public abstract AbstractWidget createWidget(Font font, int width);

    public abstract void reset();

    protected abstract String defaultText();

    protected Tooltip buildTooltip() {
        return Tooltip.create(tooltipText());
    }

    public Component tooltipText() {
        MutableComponent text = Component.empty();
        if (tooltip != null && !tooltip.isEmpty()) {
            text.append(Component.literal(tooltip)).append("\n\n");
        }
        text.append(Component.literal("Default: " + defaultText()).withStyle(ChatFormatting.GRAY));
        return text;
    }

    public static SettingOption header(String title) {
        return new Header(title);
    }

    public static SettingOption toggle(String name, String tooltip, BooleanSupplier getter, Consumer<Boolean> setter, boolean defaultValue) {
        return new Toggle(name, tooltip, getter, setter, defaultValue);
    }

    public static SettingOption number(String name, String tooltip, double min, double max, DoubleSupplier getter, DoubleConsumer setter, double defaultValue) {
        return new NumberSlider(name, tooltip, min, max, autoStep(max - min), getter, setter, defaultValue);
    }

    public static SettingOption integer(String name, String tooltip, int min, int max, IntSupplier getter, IntConsumer setter, int defaultValue) {
        int step = max - min > 256 ? 16 : 1;
        return new NumberSlider(name, tooltip, min, max, step, getter::getAsInt, v -> setter.accept((int) Math.round(v)), defaultValue);
    }

    public static SettingOption action(String name, String tooltip, String buttonLabel, String defaultText, Runnable onPress, Runnable onReset) {
        return new Action(name, tooltip, buttonLabel, defaultText, onPress, onReset);
    }

    public static SettingOption stringList(String name, String tooltip, Supplier<List<String>> getter, Consumer<List<String>> setter, List<String> defaultValue) {
        return new StringList(name, tooltip, getter, setter, defaultValue);
    }

    private static double autoStep(double range) {
        if (range <= 2.0) return 0.01;
        if (range <= 12.0) return 0.05;
        if (range <= 40.0) return 0.1;
        if (range <= 150.0) return 1.0;
        if (range <= 1000.0) return 5.0;
        return 10.0;
    }

    static String formatNumber(double value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public static final class Header extends SettingOption {
        private Header(String title) {
            super(title, null);
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            Component text = Component.literal(name).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
            return new StringWidget(width, ROW_HEIGHT, text, font);
        }

        @Override
        public void reset() {
        }

        @Override
        protected String defaultText() {
            return "";
        }
    }

    public static final class Toggle extends SettingOption {
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;
        private final boolean defaultValue;

        private Toggle(String name, String tooltip, BooleanSupplier getter, Consumer<Boolean> setter, boolean defaultValue) {
            super(name, tooltip);
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = defaultValue;
        }

        @Override
        public int controlWidth() {
            return 60;
        }

        private Component label() {
            return getter.getAsBoolean()
                    ? CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN)
                    : CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED);
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            return Button.builder(label(), button -> {
                        setter.accept(!getter.getAsBoolean());
                        button.setMessage(label());
                    })
                    .size(width, ROW_HEIGHT)
                    .tooltip(buildTooltip())
                    .build();
        }

        @Override
        public void reset() {
            setter.accept(defaultValue);
        }

        @Override
        protected String defaultText() {
            return defaultValue ? "ON" : "OFF";
        }
    }

    public static final class NumberSlider extends SettingOption {
        private final double min;
        private final double max;
        private final double step;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;
        private final double defaultValue;

        private NumberSlider(String name, String tooltip, double min, double max, double step,
                       DoubleSupplier getter, DoubleConsumer setter, double defaultValue) {
            super(name, tooltip);
            this.min = min;
            this.max = max;
            this.step = step;
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = defaultValue;
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            Slider slider = new Slider(width);
            slider.setTooltip(buildTooltip());
            return slider;
        }

        @Override
        public void reset() {
            setter.accept(defaultValue);
        }

        @Override
        protected String defaultText() {
            return formatNumber(defaultValue);
        }

        private double clamp(double v) {
            return Math.max(min, Math.min(max, v));
        }

        private final class Slider extends AbstractSliderButton {
            private double current;

            private Slider(int width) {
                super(0, 0, width, ROW_HEIGHT, Component.empty(), 0.0);
                this.current = clamp(getter.getAsDouble());
                this.value = max > min ? (current - min) / (max - min) : 0.0;
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal(formatNumber(current)).withStyle(ChatFormatting.AQUA));
            }

            @Override
            protected void applyValue() {
                double raw = min + value * (max - min);
                double snapped = min + Math.round((raw - min) / step) * step;
                if (value >= 1.0) snapped = max;
                current = clamp(snapped);
                setter.accept(current);
            }
        }
    }

    public static final class Action extends SettingOption {
        private final String buttonLabel;
        private final String defaultText;
        private final Runnable onPress;
        private final Runnable onReset;

        private Action(String name, String tooltip, String buttonLabel, String defaultText, Runnable onPress, Runnable onReset) {
            super(name, tooltip);
            this.buttonLabel = buttonLabel;
            this.defaultText = defaultText;
            this.onPress = onPress;
            this.onReset = onReset;
        }

        @Override
        public int controlWidth() {
            return 80;
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            return Button.builder(Component.literal(buttonLabel).withStyle(ChatFormatting.LIGHT_PURPLE), button -> onPress.run())
                    .size(width, ROW_HEIGHT)
                    .tooltip(buildTooltip())
                    .build();
        }

        @Override
        public void reset() {
            if (onReset != null) onReset.run();
        }

        @Override
        protected String defaultText() {
            return defaultText;
        }
    }

    public static final class StringList extends SettingOption {
        private final Supplier<List<String>> getter;
        private final Consumer<List<String>> setter;
        private final List<String> defaultValue;

        private StringList(String name, String tooltip, Supplier<List<String>> getter, Consumer<List<String>> setter, List<String> defaultValue) {
            super(name, tooltip);
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = new ArrayList<>(defaultValue);
        }

        @Override
        public int controlWidth() {
            return 180;
        }

        @Override
        public Component tooltipText() {
            return Component.literal("Comma separated.\n").append(super.tooltipText());
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            //? if >=1.21 {
            EditBox box = new EditBox(font, width, ROW_HEIGHT, Component.literal(name));
            //?} else {
            /*EditBox box = new EditBox(font, 0, 0, width, ROW_HEIGHT, Component.literal(name));
            *///?}
            box.setMaxLength(4096);
            box.setValue(String.join(", ", getter.get()));
            box.setResponder(text -> setter.accept(parse(text)));
            box.setTooltip(buildTooltip());
            return box;
        }

        private static List<String> parse(String text) {
            LinkedHashSet<String> values = new LinkedHashSet<>();
            for (String part : text.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) values.add(trimmed);
            }
            return new ArrayList<>(values);
        }

        @Override
        public void reset() {
            setter.accept(new ArrayList<>(defaultValue));
        }

        @Override
        protected String defaultText() {
            return defaultValue.isEmpty() ? "(none)" : String.join(", ", defaultValue);
        }
    }
}
