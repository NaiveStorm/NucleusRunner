package bleh.nucleus.client;


import bleh.nucleus.NucleusRunner;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;


public class HudOverlay{


    public static void RenderSquareThing() {

        // Attach our rendering code to before the chat hud layer. Our layer will render right before the chat. The API will take care of z spacing.
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nucleus", "hud_text"),
                HudOverlay::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        int color = ARGB.opaque(0xFFFFFF);


        String CurrentTime = NucleusRunnerClient.TIMER.formatted();
        Minecraft client = Minecraft.getInstance();
        graphics.text(client.font,CurrentTime,10,10,color,true);
    }
}
