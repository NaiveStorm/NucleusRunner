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


    public int width = 0;
    public int height = 0;
    public float scale = 1.0F;

    private record Line(
            String text,
            String rightText,
            int color,
            int rightColor,
            Identifier icon
    ) {}

    private final List<Line> lines = new ArrayList<>();

    public HudWidget(String name, int x, int y) {
        this.name = name;
        this.x = x;
        this.y = y;

    }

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
        addLine(text, 0xFFFFFFFF, null);
    }

    public void addLine(String text, int color) {
        addLine(text, color, null);
    }

    public void addLine(String text, int color, Identifier icon) {
        lines.add(new Line(text, "", color, color, icon));
    }

    public void addSplitLine(String left, String right) {
        addSplitLine(left, right, 0xFFFFFFFF, 0xFFFFFFFF, null);
    }

    public void addSplitLine(String left, String right, int rightColor) {
        addSplitLine(left, right, 0xFFFFFFFF, rightColor, null);
    }

    public void addSplitLine(String left, String right, int leftColor, int rightColor, Identifier icon) {
        lines.add(new Line(left, right, leftColor, rightColor, icon));
    }

    public void render(GuiGraphicsExtractor graphics, Minecraft client) {
        if (!enabled || lines.isEmpty()) {
            return;
        }

        int iconSize = 10;
        int iconGap = 4;
        int columnGap = 12; // minimum space between left label and right value
        int rowHeight = Math.max(client.font.lineHeight, iconSize) + 2;
        int padding = 4;

        // 1. Measure single-column lines and left/right columns separately
        int maxSingleWidth = 0;
        int maxLeftWidth = 0;
        int maxRightWidth = 0;

        for (Line line : lines) {
            int leftWidth = client.font.width(line.text());
            if (line.icon() != null) {
                leftWidth += iconSize + iconGap;
            }

            if (line.rightText().isEmpty()) {
                maxSingleWidth = Math.max(maxSingleWidth, leftWidth);
            } else {
                maxLeftWidth = Math.max(maxLeftWidth, leftWidth);
                maxRightWidth = Math.max(maxRightWidth, client.font.width(line.rightText()));
            }
        }

        int splitTotalWidth = maxLeftWidth + (maxRightWidth > 0 ? columnGap + maxRightWidth : 0);
        int contentWidth = Math.max(maxSingleWidth, splitTotalWidth);

        this.width = contentWidth + padding * 2;
        this.height = lines.size() * rowHeight + padding * 2;

        var matrices = graphics.pose();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(scale, scale);

        // 2. Draw the background box (optional)
        if (drawBackground) {
            graphics.fill(0, 0, this.width, this.height, ARGB.color(140, 0, 0, 0));
        }

        // 3. Draw every line with left text anchored to padding and right text anchored to the right edge
        int drawY = padding;
        int rightEdge = padding + contentWidth;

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
                drawX += iconSize + iconGap; // matches the width measurement above
            }

            int textY = drawY + (iconSize - client.font.lineHeight) / 2;
            graphics.text(client.font, line.text(), drawX, textY, line.color(), true);

            if (!line.rightText().isEmpty()) {
                int rightX = rightEdge - client.font.width(line.rightText());
                graphics.text(client.font, line.rightText(), rightX, textY, line.rightColor(), true);
            }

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
