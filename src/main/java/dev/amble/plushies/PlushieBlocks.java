package dev.amble.plushies;

import dev.amble.lib.block.ABlockSettings;
import dev.amble.lib.container.impl.BlockContainer;
import dev.amble.lib.item.AItemSettings;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

public class PlushieBlocks extends BlockContainer {

    public static final List<String> DEVS = List.of(
            "loqor", "theo", "addie", "saturn",
            "skye", "wanzz", "ember808", "max",
            "lake", "classic", "pursephone", "ben",
            "jelly", "rhyno", "monke", "kking", "rat",
            "cosmic", "dian", "tree", "echo",
            "lucien", "maggie", "ember", "peanut", "tardis"
    );

    public static final ArrayList<Block> MARKETABLE_PLUSHIES = new ArrayList<>();

    private record PendingPlushie(Identifier id, Block block, ABlockSettings settings) {}
    private static final List<PendingPlushie> PENDING_PLUSHIES = new ArrayList<>();

    public static Block[] getAllMarketablePlushies() {
        return MARKETABLE_PLUSHIES.toArray(new Block[0]);
    }

    @Override
    public Item.Settings createBlockItemSettings(Block block) {
        return new AItemSettings().group(PlushieItemGroups.PLUSHIES);
    }

    public static void registerAll(String namespace, RegisterEvent event) {
        if (event.getRegistryKey().equals(RegistryKeys.BLOCK)) {
            MARKETABLE_PLUSHIES.clear();
            PENDING_PLUSHIES.clear();

            for (String name : DEVS) {
                ABlockSettings settings = new ABlockSettings();
                Block block = new MarketablePlushieBlock(settings, name);
                Identifier id = new Identifier(namespace, name + "_marketable_plushie");

                event.register(RegistryKeys.BLOCK, id, () -> block);
                MARKETABLE_PLUSHIES.add(block);
                PENDING_PLUSHIES.add(new PendingPlushie(id, block, settings));
            }
        } else if (event.getRegistryKey().equals(RegistryKeys.ITEM)) {
            PlushieBlocks self = new PlushieBlocks();
            self.start(PENDING_PLUSHIES.size());

            for (PendingPlushie pending : PENDING_PLUSHIES) {
                Item item = self.createBlockItem(pending.block(), pending.settings().itemSettings());
                event.register(RegistryKeys.ITEM, pending.id(), () -> item);
                self.items.add(item);
            }

            PENDING_PLUSHIES.clear();
            self.finish();
        }
    }

    public static final Block GIFT_BOX = new GiftBoxBlock(ABlockSettings.create().itemSettings(new AItemSettings().group(PlushieItemGroups.PLUSHIES).maxCount(16)).breakInstantly());
}