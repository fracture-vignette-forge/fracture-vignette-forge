package com.example.fracturevignette;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(FractureVignetteMod.MOD_ID)
public class FractureVignetteMod {
    public static final String MOD_ID = "fracture_vignette";

    public FractureVignetteMod() {
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.VIGNETTE.id(), "fracture_vignette", ClientEvents::renderVignette);
        }

        private static void renderVignette(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !mc.player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                return;
            }

            double time = (mc.level != null ? mc.level.getGameTime() + partialTick : 0.0);
            double wave = (Math.sin(time * 0.15) + 1.0) * 0.5;
            int maxAlpha = (int) (35 + wave * 155);

            int edge = Math.max(24, Math.min(width, height) / 5);
            int transparent = 0x008B0000;
            int edgeColor = (maxAlpha << 24) | 0x008B0000;

            graphics.fillGradient(0, 0, width, edge, edgeColor, transparent);
            graphics.fillGradient(0, height - edge, width, height, transparent, edgeColor);

            for (int i = 0; i < edge; i++) {
                float ratio = 1.0f - ((float) i / edge);
                int alpha = (int) (maxAlpha * ratio * ratio * 0.65f);
                int col = (alpha << 24) | 0x008B0000;
                graphics.fill(i, 0, i + 1, height, col);
                graphics.fill(width - i - 1, 0, width - i, height, col);
            }
        }
    }
}
