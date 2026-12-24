package dev.amble.plushies;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.container.RegistryContainer;
import net.minecraft.registry.RegistryKeys;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

public class Plushies {

    public static void register(IEventBus modBus) {
        modBus.addListener(Plushies::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(RegistryKeys.BLOCK)
                || event.getRegistryKey().equals(RegistryKeys.ITEM)) {
            PlushieBlocks.registerAll(AmbleKit.MOD_ID, event);
            RegistryContainer.register(PlushieBlocks.class, AmbleKit.MOD_ID, event);
        } else if (event.getRegistryKey().equals(RegistryKeys.BLOCK_ENTITY_TYPE)) {
            RegistryContainer.register(PlushieBlockEntities.class, AmbleKit.MOD_ID, event);
        } else if (event.getRegistryKey().equals(RegistryKeys.ITEM_GROUP)) {
            RegistryContainer.register(PlushieItemGroups.class, AmbleKit.MOD_ID, event);
        } else if (event.getRegistryKey().equals(RegistryKeys.SOUND_EVENT)) {
            RegistryContainer.register(PlushieSounds.class, AmbleKit.MOD_ID, event);
        }
    }
}