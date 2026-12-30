package com.example.fracturevignette;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod(FractureVignetteMod.MOD_ID)
public class FractureVignetteMod {
    public static final String MOD_ID = "fracture_vignette";

    public FractureVignetteMod() {
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {
        private static float fade = 0.0f;
        private static long lastNanos = -1L;

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.VIGNETTE.id(), "fracture_vignette", ClientEvents::renderVignette);
        }

        private static void renderVignette(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
            Minecraft mc = Minecraft.getInstance();
            long now = System.nanoTime();
            float dt = (lastNanos < 0L) ? 0.0f : Math.min(0.1f, (now - lastNanos) / 1_000_000_000.0f);
            lastNanos = now;

            if (mc.player == null) {
                fade = 0.0f;
                return;
            }

            boolean hasSlowness = mc.player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
            float target = hasSlowness ? 1.0f : 0.0f;
            float speed = hasSlowness ? 2.5f : 1.0f;

            if (fade < target) {
                fade = Math.min(target, fade + dt * speed);
            } else if (fade > target) {
                fade = Math.max(target, fade - dt * speed);
            }

            if (fade <= 0.001f) {
                return;
            }

            float smooth = fade * fade * (3.0f - 2.0f * fade);
            int alpha = (int) (245.0f * smooth);

            int r = 46;
            int g = 88;
            int b = 14;

            float cx = width * 0.5f;
            float cy = height * 0.5f;
            float rx = cx * 0.68f;
            float ry = cy * 0.68f;
            float orx = width * 0.72f;
            float ory = height * 0.72f;
            int segments = 32;

            Matrix4f matrix = graphics.pose().last().pose();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buf = tesselator.getBuilder();
            buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

            for (int i = 0; i < segments; i++) {
                double a0 = (Math.PI * 2.0 * i) / segments;
                double a1 = (Math.PI * 2.0 * (i + 1)) / segments;

                float cos0 = (float) Math.cos(a0);
                float sin0 = (float) Math.sin(a0);
                float cos1 = (float) Math.cos(a1);
                float sin1 = (float) Math.sin(a1);

                float ix0 = cx + cos0 * rx;
                float iy0 = cy + sin0 * ry;
                float ix1 = cx + cos1 * rx;
                float iy1 = cy + sin1 * ry;

                float ox0 = cx + cos0 * orx;
                float oy0 = cy + sin0 * ory;
                float ox1 = cx + cos1 * orx;
                float oy1 = cy + sin1 * ory;

                buf.vertex(matrix, ix0, iy0, 0).color(r, g, b, 0).endVertex();
                buf.vertex(matrix, ix1, iy1, 0).color(r, g, b, 0).endVertex();
                buf.vertex(matrix, ox1, oy1, 0).color(r, g, b, alpha).endVertex();

                buf.vertex(matrix, ix0, iy0, 0).color(r, g, b, 0).endVertex();
                buf.vertex(matrix, ox1, oy1, 0).color(r, g, b, alpha).endVertex();
                buf.vertex(matrix, ox0, oy0, 0).color(r, g, b, alpha).endVertex();
            }

            tesselator.end();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }
}
