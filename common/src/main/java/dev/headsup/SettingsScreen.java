package dev.headsup;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * ゲーム内の設定画面。版ごとの描画APIの違いを避けるため、描画は上書きせず標準ウィジェットだけで作る。
 * 変更はその場で反映し、画面を閉じるときに保存する。
 */
final class SettingsScreen extends Screen {
    private static final int WIDGET_WIDTH = 220;
    private static final int ROW = 24;

    private final Screen parent;
    private final Config config;

    SettingsScreen(Screen parent, Config config) {
        super(Component.translatable("headsup_alerts.settings.title"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int x = (width - WIDGET_WIDTH) / 2;
        int y = Math.max(8, height / 2 - 90);

        int titleWidth = font.width(title);
        addRenderableWidget(new StringWidget((width - titleWidth) / 2, y, titleWidth, 9, title, font));
        y += ROW;

        addToggle(x, y, "durability", () -> config.durabilityWarning, v -> config.durabilityWarning = v);
        y += ROW;
        addRenderableWidget(new ThresholdSlider(x, y));
        y += ROW;
        addToggle(x, y, "sound", () -> config.sound, v -> config.sound = v);
        y += ROW;
        addToggle(x, y, "death", () -> config.deathLocation, v -> config.deathLocation = v);
        y += ROW + 8;

        int half = (WIDGET_WIDTH - 4) / 2;
        addRenderableWidget(Button.builder(Component.translatable("headsup_alerts.settings.reset"), b -> {
            config.reset();
            rebuildWidgets();
        }).bounds(x, y, half, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x + half + 4, y, half, 20).build());
    }

    private void addToggle(int x, int y, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
        Component name = Component.translatable("headsup_alerts.settings." + key);
        Button button = Button.builder(CommonComponents.optionStatus(name, getter.getAsBoolean()), b -> {
            setter.accept(!getter.getAsBoolean());
            b.setMessage(CommonComponents.optionStatus(name, getter.getAsBoolean()));
        }).bounds(x, y, WIDGET_WIDTH, 20).build();
        button.setTooltip(Tooltip.create(Component.translatable("headsup_alerts.settings." + key + ".tooltip")));
        addRenderableWidget(button);
    }

    @Override
    public void onClose() {
        Platform.setScreen(Minecraft.getInstance(), parent);
    }

    @Override
    public void removed() {
        config.save();
    }

    private final class ThresholdSlider extends AbstractSliderButton {
        private static final int RANGE = Config.MAX_PERCENT - Config.MIN_PERCENT;

        ThresholdSlider(int x, int y) {
            super(x, y, WIDGET_WIDTH, 20, CommonComponents.EMPTY,
                    (config.thresholdPercent - Config.MIN_PERCENT) / (double) RANGE);
            setTooltip(Tooltip.create(Component.translatable("headsup_alerts.settings.threshold.tooltip")));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("headsup_alerts.settings.threshold", config.thresholdPercent));
        }

        @Override
        protected void applyValue() {
            config.thresholdPercent = Config.MIN_PERCENT + (int) Math.round(value * RANGE);
        }
    }
}
