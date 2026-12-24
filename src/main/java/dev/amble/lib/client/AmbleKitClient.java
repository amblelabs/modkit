package dev.amble.lib.client;

import dev.amble.lib.client.bedrock.BedrockAnimationRegistry;
import dev.amble.lib.client.bedrock.BedrockModelRegistry;
import dev.amble.lib.register.AmbleRegistries;
import dev.drtheo.scheduler.client.SchedulerClientMod;
import mc.duzo.animation.client.DuzoAnimationClient;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class AmbleKitClient {

    public static void register(IEventBus modBus) {
        modBus.addListener(EventPriority.HIGHEST, AmbleKitClient::onRegisterReloadListeners);
        modBus.addListener(AmbleKitClient::onClientSetup);
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        AmbleRegistries.getInstance().registerAll(
                BedrockModelRegistry.getInstance(),
                BedrockAnimationRegistry.getInstance()
        );
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            new SchedulerClientMod().onInitializeClient();
            new DuzoAnimationClient().onInitializeClient();
        });
    }
}