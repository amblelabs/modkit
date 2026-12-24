package dev.amble.lib.container.impl;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.block.ABlockSettings;
import dev.amble.lib.container.AssignedName;
import dev.amble.lib.container.RegistryContainer;
import dev.amble.lib.item.AItem;
import dev.amble.lib.mixin.AbstractBlockAccessor;

public abstract class BlockContainer implements RegistryContainer<Block> {

    protected List<Item> items;

    @Override
    public void start(int fields) {
        this.items = new ArrayList<>(fields);
    }

    @Override
    public Class<Block> getTargetClass() {
        return Block.class;
    }

    @Override
    public Registry<Block> getRegistry() {
        return Registries.BLOCK;
    }

    @Override
    public void postProcessField(Identifier identifier, Block value, Field field) {
        if (field.isAnnotationPresent(NoBlockItem.class))
            return;

        Item.Settings itemSettings = null;

        if (((AbstractBlockAccessor) value).getSettings() instanceof ABlockSettings abs)
            itemSettings = abs.itemSettings();

        Item item = this.createBlockItem(value, itemSettings);
        Registry.register(Registries.ITEM, identifier, item);

        this.items.add(item);
    }

    @Override
    public void postProcessField(Identifier identifier, Block value, Field field, RegisterEvent event) {
        // Handled during the ITEM RegisterEvent pass in registerSecondary
    }

    @Override
    public void finish(RegisterEvent event) {
        // Handled at the end of registerSecondary once items are populated
    }

    @Override
    public void registerSecondary(Class<?> clazz, String namespace, RegisterEvent event) {
        if (!event.getRegistryKey().equals(RegistryKeys.ITEM))
            return;

        Field[] fields = clazz.getDeclaredFields();
        this.start(fields.length);

        for (Field field : fields) {
            if (!Modifier.isStatic(field.getModifiers()))
                continue;

            if (!this.getTargetClass().isAssignableFrom(field.getType()))
                continue;

            if (field.isAnnotationPresent(NoBlockItem.class))
                continue;

            try {
                Block value = (Block) field.get(null);
                if (value == null)
                    continue;

                String name = field.getName().toLowerCase(Locale.ROOT);

                if (field.isAnnotationPresent(AssignedName.class))
                    name = field.getAnnotation(AssignedName.class).value();

                Identifier id = new Identifier(namespace, name);
                Item.Settings itemSettings = null;

                if (((AbstractBlockAccessor) value).getSettings() instanceof ABlockSettings abs)
                    itemSettings = abs.itemSettings();

                Item item = this.createBlockItem(value, itemSettings);
                event.register(RegistryKeys.ITEM, id, () -> item);
                this.items.add(item);
            } catch (IllegalAccessException e) {
                AmbleKit.LOGGER.error("Failed to register block item for field {}", field.getName(), e);
            }
        }

        this.finish();
    }

    @Override
    public void finish() {
        ItemGroupEvents.MODIFY_ENTRIES_ALL.register((group, entries) -> {
            for (Item item : items) {
                if (((AItem) item).amble$group() == group)
                    entries.add(item);
            }
        });
    }

    public BlockItem createBlockItem(Block block, @Nullable Item.Settings settings) {
        return new BlockItem(block, settings == null ? this.createBlockItemSettings(block) : settings);
    }

    public Item.Settings createBlockItemSettings(Block block) {
        return new Item.Settings();
    }
}