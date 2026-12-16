package com.particlecontrol;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticlesMode;

public class ParticleControlClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PCConfig.get();

        // /particles opens the menu
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("particles").executes(context -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    // send() queues it for after the chat screen closes
                    client.send(() -> client.setScreen(new ParticleScreen(null)));
                    return Command.SINGLE_SUCCESS;
                })));

        // Vanilla's "Particles: Decreased/Minimal" setting hides particles too, so keep it on All.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options != null && PCConfig.get().allParticles
                    && client.options.getParticles().getValue() != ParticlesMode.ALL) {
                client.options.getParticles().setValue(ParticlesMode.ALL);
            }
        });
    }
}
