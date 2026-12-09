package com.example.ognpricetooltips;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.time.Duration;

public class CustomTimerTracker implements ClientModInitializer {

    public static final int HEIGHT = 10;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            if (!ModConfig.INSTANCE.enableCustomTimers) return;
            
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            long now = System.currentTimeMillis();

            java.util.Iterator<ModConfig.CustomTimer> iterator = ModConfig.INSTANCE.customTimers.iterator();
            while (iterator.hasNext()) {
                ModConfig.CustomTimer timer = iterator.next();
                
                if (timer.visible != null && !timer.visible) continue;

                long diff = timer.endTime - now;
                
                if (diff <= 0) {
                    if (!timer.isReady) {
                        timer.isReady = true;
                        timer.readySince = now;
                    }
                    diff = 0;
                    
                    if (timer.autoRestart && now >= timer.readySince + timer.autoRestartDelay) {
                        timer.isReady = false;
                        timer.endTime = now + timer.totalDuration;
                        timer.readySince = 0;
                        diff = timer.totalDuration;
                    }
                } else {
                    timer.isReady = false;
                    timer.readySince = 0;
                }

                renderTimer(context, client, timer, timer.x, timer.y, timer.rightAligned);
            }
        });
    }

    public static void renderTimer(DrawContext context, MinecraftClient client, ModConfig.CustomTimer timer, int startX, int startY, boolean rightAligned) {
        long now = System.currentTimeMillis();
        long diff = timer.endTime - now;
        
        if (diff <= 0) {
            timer.isReady = true;
            diff = 0;
        }

        Text text = buildText(timer.name, diff, timer.isReady);
        drawText(context, client, text, startX, startY, rightAligned);
    }

    public static int getWidth(MinecraftClient client, ModConfig.CustomTimer timer) {
        long diff = timer.isReady ? 0 : Math.max(0, timer.endTime - System.currentTimeMillis());
        Text text = buildText(timer.name, diff, timer.isReady);
        return client.textRenderer.getWidth(text) + 4; 
    }

    private static Text buildText(String name, long diff, boolean isReady) {
        Text nameText = Text.literal(name + ": ").formatted(Formatting.YELLOW);
        if (isReady) {
            return Text.empty().append(nameText).append(Text.literal("Ready").formatted(Formatting.GREEN));
        }
        return Text.empty().append(nameText).append(Text.literal(formatDuration(diff)).formatted(Formatting.RED));
    }

    private static String formatDuration(long millis) {
        Duration duration = Duration.ofMillis(millis);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        
        if (hours > 0) return hours + "h " + minutes + "m " + seconds + "s";
        return minutes + "m " + seconds + "s";
    }

    private static void drawText(DrawContext context, MinecraftClient client, Text text, int boxX, int y, boolean rightAligned) {
        int textWidth = client.textRenderer.getWidth(text);
        int x = rightAligned ? boxX - textWidth : boxX;

        Text outlineText = Text.literal(text.getString()).formatted(Formatting.BLACK);

        context.drawText(client.textRenderer, outlineText, x - 1, y - 1, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, outlineText, x, y - 1, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, outlineText, x + 1, y - 1, 0xFFFFFFFF, false);

        context.drawText(client.textRenderer, outlineText, x - 1, y, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, outlineText, x + 1, y, 0xFFFFFFFF, false);

        context.drawText(client.textRenderer, outlineText, x - 1, y + 1, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, outlineText, x, y + 1, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, outlineText, x + 1, y + 1, 0xFFFFFFFF, false);

        context.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFFFF);
    }
}