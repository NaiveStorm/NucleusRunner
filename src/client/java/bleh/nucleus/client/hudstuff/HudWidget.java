package bleh.nucleus.client.hudstuff;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.List;

public class HudWidget {
    public final String name;
    public int x;
    public int y;
    private boolean enabled = true;
    public boolean drawBackground = true;

    // Auto-updated every time render() runs (useful for drag-and-drop later)
    public int width = 0;
    public int height = 0;

    private final List<Line> lines = new ArrayList<>();

    private record Line(Identifier icon, String text, int color) {}

    public HudWidget(String name, int x, int y) {
        this.name = name;
        this.x = x;
        this.y = y;

    }

    public float scale = 1.0F;

    public int getScaledWidth() {
        return Math.round(width * scale);
    }

    public int getScaledHeight() {
        return Math.round(height * scale);
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + getScaledWidth()
                && mouseY >= y && mouseY <= y + getScaledHeight();
    }

    // Call this at the start of each frame before adding fresh lines
    public void clear() {
        lines.clear();
    }

    // Add a plain white line
    public void addLine(String text) {
        lines.add(new Line(null, text, ARGB.opaque(0xFFFFFF)));
    }

    // Add a colored line
    public void addLine(String text, int color) {
        lines.add(new Line(null, text, color));
    }

    // Add a line with an icon next to it
    public void addLine(Identifier icon, String text, int color) {
        lines.add(new Line(icon, text, color));
    }

    public void render(GuiGraphicsExtractor graphics, Minecraft client) {
        if (!enabled || lines.isEmpty()) {
            return;
        }

        int iconSize = 10;
        int iconGap = 4;
        int rowHeight = Math.max(client.font.lineHeight, iconSize) + 2;
        int padding = 4;

        // 1. Measure how wide and tall the widget needs to be
        int maxWidth = 0;
        for (Line line : lines) {
            int lineWidth = client.font.width(line.text());
            if (line.icon() != null) {
                lineWidth += iconSize + iconGap;
            }
            maxWidth = Math.max(maxWidth, lineWidth);
        }

        this.width = maxWidth + padding * 2;
        this.height = lines.size() * rowHeight + padding * 2;

        var matrices = graphics.pose();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(scale, scale);

        // 2. Draw the background box (optional)
        if (drawBackground) {
            graphics.fill(0, 0,width,height, ARGB.color(140, 0, 0, 0));
        }

        // 3. Draw every line automatically stacked below the previous one
        int drawY = padding;
        for (Line line : lines) {
            int drawX = padding;

            if (line.icon() != null) {
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        line.icon(),
                        drawX, drawY,
                        0.0F, 0.0F,
                        iconSize, iconSize,
                        iconSize, iconSize
                );
                drawX += rowHeight;
            }

            int textY = drawY + (iconSize - client.font.lineHeight) / 2;
            graphics.text(client.font, line.text(), drawX, textY, line.color(), true);

            drawY += rowHeight;
        }
        matrices.popMatrix();
    }

    public boolean isEnabled() {
        return enabled;
    }
    public void setEnabled(boolean state){
        enabled = state;
    }
}
