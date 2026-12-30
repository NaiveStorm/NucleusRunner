package bleh.nucleus.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

public class SettingsPanel {
    private final Consumer<AbstractWidget> addWidget;
    private final Font font;

    private final int x;
    private final int startY;
    private final int labelWidth;
    private final int controlWidth;
    private final int rowHeight = 20;
    private final int gap = 6;

    private int cursorY;
    private final List<Label> labels = new ArrayList<>();

    private record Label(String text, int x, int y) {}

    public SettingsPanel(Consumer<AbstractWidget> addWidget, Font font, int x, int startY, int labelWidth, int controlWidth) {
        this.addWidget = addWidget;
        this.font = font;
        this.x = x;
        this.startY = startY;
        this.labelWidth = labelWidth;
        this.controlWidth = controlWidth;
        this.cursorY = startY;
    }

    public void reset() {
        cursorY = startY;
        labels.clear();
    }

    private int controlX() {
        return x + labelWidth + 8;
    }

    private void addLabel(String text) {
        // Vertically center the text next to the 20px-tall widget
        int textY = cursorY + (rowHeight - font.lineHeight) / 2;
        labels.add(new Label(text, x, textY));
    }

    public void addButton(String label, String buttonText, Runnable onClick) {
        addLabel(label);
        Button button = Button.builder(Component.literal(buttonText), btn -> onClick.run())
                .bounds(controlX(), cursorY, controlWidth, rowHeight)
                .build();
        addWidget.accept(button);
        cursorY += rowHeight + gap;
    }

    public void addToggle(String label, boolean initialValue, Consumer<Boolean> onChange) {
        addLabel(label);
        final boolean[] state = {initialValue};

        Button toggle = Button.builder(Component.literal(state[0] ? "ON" : "OFF"), btn -> {
            state[0] = !state[0];
            btn.setMessage(Component.literal(state[0] ? "ON" : "OFF"));
            onChange.accept(state[0]);
        }).bounds(controlX(), cursorY, controlWidth, rowHeight).build();

        addWidget.accept(toggle);
        cursorY += rowHeight + gap;
    }

    public void addSlider(String label, double min, double max, double initialValue, DoubleConsumer onChange) {
        addLabel(label);
        double normalized = Math.max(0.0, Math.min(1.0, (initialValue - min) / (max - min)));

        AbstractSliderButton slider = new AbstractSliderButton(
                controlX(), cursorY, controlWidth, rowHeight, Component.empty(), normalized
        ) {
            {
                updateMessage();
            }

            private double currentValue() {
                return min + this.value * (max - min);
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal(String.format("%.2f", currentValue())));
            }

            @Override
            protected void applyValue() {
                onChange.accept(currentValue());
            }
        };

        addWidget.accept(slider);
        cursorY += rowHeight + gap;
    }

    public void addNumberBox(String label, int initialValue, IntConsumer onChange) {
        addLabel(label);
        EditBox box = new EditBox(font, controlX(), cursorY, controlWidth, rowHeight, Component.literal(label));
        String startValue = String.valueOf(initialValue);
        box.setValue(startValue);

        final String[] lastValid = {startValue};
        box.setResponder(text -> {
            if (text.isEmpty() || text.equals("-") || text.matches("-?\\d+")) {
                lastValid[0] = text;
                try {
                    onChange.accept(Integer.parseInt(text));
                } catch (NumberFormatException ignored) {
                }
            } else {
                box.setValue(lastValid[0]);
            }
        });

        addWidget.accept(box);
        cursorY += rowHeight + gap;
    }

    public void renderLabels(GuiGraphicsExtractor graphics) {
        for (Label label : labels) {
            graphics.text(font, label.text(), label.x(), label.y(), 0xFFFFFFFF, true);
        }
    }
}