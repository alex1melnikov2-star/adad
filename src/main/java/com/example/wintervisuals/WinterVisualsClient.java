package com.example.wintervisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;

public class WinterVisualsClient implements ClientModInitializer {

    private final HolidayGuiOverlay guiOverlay = new HolidayGuiOverlay();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null || client.isPaused()) return;

            Random random = client.world.random;
            for (int i = 0; i < 25; i++) {
                double x = client.player.getX() + (random.nextDouble() - 0.5) * 32.0;
                double y = client.player.getY() + random.nextDouble() * 14.0;
                double z = client.player.getZ() + (random.nextDouble() - 0.5) * 32.0;

                double vx = (random.nextDouble() - 0.5) * 0.05;
                double vy = -0.08 - random.nextDouble() * 0.05;
                double vz = (random.nextDouble() - 0.5) * 0.05;

                client.world.addParticleClient(ParticleTypes.SNOWFLAKE, x, y, z, vx, vy, vz);
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof HandledScreen<?>) {
                guiOverlay.initSnowflakes(scaledWidth, scaledHeight);

                ScreenEvents.afterRender(screen).register((scr, drawContext, mouseX, mouseY, tickDelta) -> {
                    guiOverlay.render(drawContext, scaledWidth, scaledHeight);
                });
            }
        });
    }
}
