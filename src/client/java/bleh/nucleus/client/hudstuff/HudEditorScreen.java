package bleh.nucleus.client.hudstuff;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class HudEditorScreen extends Screen {
    private HudWidget dragging = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen() {
        super(Component.literal("Edit HUD Layout"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, this.width, this.height, ARGB.color(90, 0, 0, 0));

        for (HudWidget widget : HudOverlay.ALL_WIDGETS) {
            boolean active = (widget == dragging) || widget.contains(mouseX, mouseY);
            int w = widget.getScaledWidth();
            int h = widget.getScaledHeight();

            // Outline / highlight box around the widget's real scaled hitbox
            int borderColor = active ? ARGB.color(180, 85, 255, 85) : ARGB.color(120, 255, 255, 255);
            graphics.fill(widget.x, widget.y, widget.x + w, widget.y + h, ARGB.color(60, 0, 0, 0));
            graphics.fill(widget.x, widget.y, widget.x + w, widget.y + 1, borderColor);
            graphics.fill(widget.x, widget.y + h - 1, widget.x + w, widget.y + h, borderColor);
            graphics.fill(widget.x, widget.y, widget.x + 1, widget.y + h, borderColor);
            graphics.fill(widget.x + w - 1, widget.y, widget.x + w, widget.y + h, borderColor);

            String label = String.format("%s (%.1fx)", widget.name, widget.scale);
            graphics.text(this.font, label, widget.x + 2, widget.y - 10, ARGB.opaque(0xFFFFFF), true);
        }

        graphics.text(this.font, "Drag to move | Scroll over a widget to resize | ESC to close",
                10, this.height - 20, ARGB.opaque(0xFFFFFF), true);

        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (HudWidget widget : HudOverlay.ALL_WIDGETS) {
                if (widget.contains(event.x(), event.y())) {
                    dragging = widget;
                    dragOffsetX = (int) event.x() - widget.x;
                    dragOffsetY = (int) event.y() - widget.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            int newX = (int) event.x() - dragOffsetX;
            int newY = (int) event.y() - dragOffsetY;

            dragging.x = Math.max(0, Math.min(this.width - dragging.getScaledWidth(), newX));
            dragging.y = Math.max(0, Math.min(this.height - dragging.getScaledHeight(), newY));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (HudWidget widget : HudOverlay.ALL_WIDGETS) {
            if (widget.contains(mouseX, mouseY)) {
                float next = widget.scale + (scrollY > 0 ? 0.1F : -0.1F);
                widget.scale = Math.max(0.5F, Math.min(3.0F, Math.round(next * 10.0F) / 10.0F));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        HudConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}