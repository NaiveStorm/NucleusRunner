package bleh.nucleus.client;


import bleh.nucleus.client.hudstuff.HudEditorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;
    public SettingsScreen(Screen parent) {
        super(Component.literal("Mod Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Button buttonWidget = Button.builder(Component.literal("Edit HUD"), (btn) -> {
            // When the button is clicked, we can display a toast to the screen.
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> client.gui.setScreen(new HudEditorScreen()));
        }).bounds(40, 40, 120, 20).build();
        // x, y, width, height
        // It's recommended to use the fixed height of 20 to prevent rendering issues with the button
        // textures.




        // Register the button widget.
        this.addRenderableWidget(buttonWidget);

    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        // Minecraft doesn't have a "label" widget, so we'll have to draw our own text.
        // We'll subtract the font height from the Y position to make the text appear above the button.
        // Subtracting an extra 10 pixels will give the text some padding.
        // font, text, x, y, color, hasShadow
        graphics.text(this.font, "Special Button", 40, 40 - this.font.lineHeight - 10, 0xFFFFFFFF, true);
    }
}