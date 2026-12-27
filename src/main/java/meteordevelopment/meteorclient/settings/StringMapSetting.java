/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.settings;

import kotlin.Pair;
import kotlin.collections.MapsKt;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.utils.CharFilter;
import meteordevelopment.meteorclient.gui.utils.StarscriptTextBoxRenderer;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import net.minecraft.nbt.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class StringMapSetting extends Setting<Map<String, String>> {
    public final Class<? extends WTextBox.Renderer> keyRenderer;
    public final Class<? extends WTextBox.Renderer> valueRenderer;
    public final String keyPlaceholder;
    public final String valuePlaceholder;
    public final CharFilter keyFilter;
    public final CharFilter valueFilter;
    public final boolean wide;

    protected StringMapSetting(String name, String description, Map<String, String> defaultValue, Consumer<Map<String, String>> onChanged, Consumer<Setting<Map<String, String>>> onModuleActivated, IVisible visible, Class<? extends WTextBox.Renderer> keyRenderer, Class<? extends WTextBox.Renderer> valueRenderer, String keyPlaceholder, String valuePlaceholder, CharFilter keyFilter, CharFilter valueFilter, boolean wide) {
        super(name, description, defaultValue, onChanged, onModuleActivated, visible);

        this.keyRenderer = keyRenderer;
        this.valueRenderer = valueRenderer;
        this.keyPlaceholder = keyPlaceholder;
        this.valuePlaceholder = valuePlaceholder;
        this.keyFilter = keyFilter;
        this.valueFilter = valueFilter;
        this.wide = wide;
    }

    @Override
    protected Map<String, String> parseImpl(String str) {
        String[] values = str.split(",");

        Map<String, String> map = new LinkedHashMap<>(values.length / 2);

        try {
            String left = null;
            for (int i = 0; i < values.length; i++) {
                if (i % 2 == 0) {
                    left = values[i];
                } else {
                    map.put(left, values[i]);
                }
            }
        } catch (Exception ignored) {
        }

        return map;
    }

    @Override
    protected boolean isValueValid(Map<String, String> value) {
        return true;
    }

    @Override
    protected void resetImpl() {
        value = new LinkedHashMap<>(getDefaultValue());
    }


    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag valueTag = new CompoundTag();
        for (Map.Entry<String, String> entry : this.value.entrySet()) {
            valueTag.put(entry.getKey(), StringTag.valueOf(entry.getValue()));
        }
        tag.put("map", valueTag);

        return tag;
    }

    @Override
    public Map<String, String> load(CompoundTag tag) {
        this.value.clear();

        Optional<CompoundTag> valueTag = tag.getCompound("map");
        if (valueTag.isEmpty())
            return this.value;

        for (Map.Entry<String, Tag> entry : valueTag.get().entrySet()) {
            this.value.put(entry.getKey(), entry.getValue().toString());
        }

        return this.value;
    }

    public static void fillTable(GuiTheme theme, WTable table, StringMapSetting setting) {
        table.clear();

        Map<String, String> map = setting.get();

        for (String key : map.keySet()) {
            AtomicReference<String> key2 = new AtomicReference<>(key);

            WTextBox textBoxK = table.add(theme.textBox(key2.get(), setting.keyPlaceholder, setting.keyFilter, setting.keyRenderer)).minWidth(150).expandX().widget();
            textBoxK.actionOnUnfocused = () -> {
                String text = textBoxK.get();
                if (map.containsKey(text)) {
                    textBoxK.set(key2.get());
                    return;
                }
                String value = map.remove(key2.get());
                key2.set(text);
                map.put(text, value);
            };

            WTextBox textBoxV = table.add(theme.textBox(map.get(key2.get()), setting.valuePlaceholder, setting.valueFilter, setting.valueRenderer))
                .minWidth(150)
                .expandX()
                .widget();
            textBoxV.actionOnUnfocused = () -> map.replace(key2.get(), textBoxV.get());

            table.add(theme.minus()).widget().action = () -> {
                map.remove(key2.get());
                fillTable(theme, table, setting);
            };

            table.row();
        }

        if (!map.isEmpty()) {
            table.add(theme.horizontalSeparator()).expandX();
            table.row();
        }

        table.add(theme.plus()).widget().action = () -> {
            map.put("", "");
            fillTable(theme, table, setting);
        };

        WButton reset = table.add(theme.button(GuiRenderer.RESET)).widget();
        reset.action = () -> {
            setting.reset();

            fillTable(theme, table, setting);
        };
        reset.tooltip = "Reset";

        table.row();
    }

    public static class Builder extends SettingBuilder<Builder, Map<String, String>, StringMapSetting> {
        private static final CharFilter ANY_CHAR = (_, _) -> true;

        private Class<? extends WTextBox.Renderer> keyRenderer;
        private Class<? extends WTextBox.Renderer> valueRenderer;
        private String keyPlaceholder = "";
        private String valuePlaceholder = "";
        private CharFilter keyFilter = ANY_CHAR;
        private CharFilter valueFilter = ANY_CHAR;

        private boolean wide = false;

        public Builder() {
            super(new LinkedHashMap<>(0));
        }

        @SafeVarargs
        public final Builder defaultValue(Pair<String, String>... pairs) {
            this.defaultValue = MapsKt.mapOf(pairs);
            return this;
        }

        public Builder wide() {
            wide = !wide;
            return this;
        }

        public Builder renderer(Class<? extends WTextBox.Renderer> renderer) {
            this.keyRenderer = renderer;
            this.valueRenderer = renderer;
            return this;
        }

        public Builder rendererForKey(Class<? extends WTextBox.Renderer> renderer) {
            this.keyRenderer = renderer;
            return this;
        }

        public Builder rendererForValue(Class<? extends WTextBox.Renderer> renderer) {
            this.valueRenderer = renderer;
            return this;
        }

        public Builder filterForKey(CharFilter filter) {
            if (filter == null)
                filter = ANY_CHAR;

            this.keyFilter = filter;
            return this;
        }

        public Builder filterForValue(CharFilter filter) {
            if (filter == null)
                filter = ANY_CHAR;

            this.valueFilter = filter;
            return this;
        }

        public Builder placeholderForKey(String placeholder) {
            if (placeholder == null)
                placeholder = "";

            this.keyPlaceholder = placeholder;
            return this;
        }

        public Builder placeholderForValue(String placeholder) {
            if (placeholder == null)
                placeholder = "";

            this.valuePlaceholder = placeholder;
            return this;
        }

        public Builder renderStarscript() {
            return renderStarscriptKey().renderStarscriptValue();
        }

        public Builder renderStarscriptKey() {
            return rendererForKey(StarscriptTextBoxRenderer.class);
        }

        public Builder renderStarscriptValue() {
            return rendererForValue(StarscriptTextBoxRenderer.class);
        }

        @Override
        public StringMapSetting build() {
            return new StringMapSetting(name, description, defaultValue, onChanged, onModuleActivated, visible, keyRenderer, valueRenderer, keyPlaceholder, valuePlaceholder, keyFilter, valueFilter, wide);
        }
    }
}
