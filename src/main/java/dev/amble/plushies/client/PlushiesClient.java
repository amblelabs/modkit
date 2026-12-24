package dev.amble.plushies.client;

import dev.amble.plushies.PlushieBlockEntities;
import dev.amble.plushies.PlushieBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.block.Block;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class PlushiesClient {

    public static void register(IEventBus modBus) {
        modBus.addListener(PlushiesClient::onRegisterRenderers);
        modBus.addListener(PlushiesClient::onClientSetup);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                PlushieBlockEntities.MARKETABLE_PLUSHIE_BLOCK_ENTITY_TYPE,
                MarketablePlushieRenderer::new
        );
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Block block : PlushieBlocks.getAllMarketablePlushies()) {
                BuiltinItemRendererRegistry.INSTANCE.register(block.asItem(), new PlushieDynamicItemRenderer());
            }
        });
    }
}