package com.example.wintervisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HolidayGuiOverlay {

    private static class Snowflake {
        float x, y, speed, swayOffset, swaySpeed;
        int size;
    }

    private final List<Snowflake> snowflakes = new ArrayList<>();
    private final Random random = new Random();
    private final int[] bulbColors = {
            0xFFFF3333,
            0xFF33FF55,
            0xFFFFD700,
            0xFF3399FF,
            0xFFFF66FF
    };

    public void initSnowflakes(int width, int height) {
        snowflakes.clear();
        int safeWidth = Math.max(width, 100);
        int safeHeight = Math.max(height, 100);
        for (int i = 0; i < 65; i++) {
            Snowflake flake = new Snowflake();
            flake.x = random.nextFloat() * safeWidth;
            flake.y = random.nextFloat() * safeHeight;
            flake.speed = 0.6f + random.nextFloat() * 1.4f;
            flake.swayOffset = random.nextFloat() * 6.28f;
            flake.swaySpeed = 0.02f + random.nextFloat() * 0.03f;
            flake.size = random.nextBoolean() ? 2 : 3;
            snowflakes.add(flake);
        }
    }

    public void render(DrawContext context, int width, int height) {
        if (context == null || width <= 0 || height <= 0) return;
        if (snowflakes.isEmpty()) {
            initSnowflakes(width, height);
        }

        long time = System.currentTimeMillis();

        for (Snowflake flake : snowflakes) {
            flake.y += flake.speed;
            flake.swayOffset += flake.swaySpeed;
            float renderX = flake.x + MathHelper.sin(flake.swayOffset) * 1.5f;

            if (flake.y > height) {
                flake.y = -5;
                flake.x = random.nextFloat() * width;
            }

            context.fill((int) renderX, (int) flake.y, (int) renderX + flake.size, (int) flake.y + flake.size, 0xCCFFFFFF);
        }

        int spacing = 22;
        int phase = (int) (time / 450);

        context.fill(0, 3, width, 5, 0xFF1E1E1E);

        for (int x = 10; x < width; x += spacing) {
            int colorIndex = ((x / spacing) + phase) % bulbColors.length;
            int color = bulbColors[colorIndex];

            int yOffset = (int) (Math.sin(x * 0.05) * 2) + 5;

            context.fill(x - 1, yOffset, x + 3, yOffset + 2, 0xFF333333);
            context.fill(x - 2, yOffset + 2, x + 4, yOffset + 7, color);
            int glowColor = (color & 0x00FFFFFF) | 0x44000000;
            context.fill(x - 4, yOffset, x + 6, yOffset + 9, glowColor);
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.textRenderer != null) {
            Text greeting = Text.literal("❄ С Новым Годом! ❄");
            int textWidth = client.textRenderer.getWidth(greeting);
            context.drawText(client.textRenderer, greeting, (width - textWidth) / 2, 18, 0xFF88E5FF, true);
        }
    }
}
