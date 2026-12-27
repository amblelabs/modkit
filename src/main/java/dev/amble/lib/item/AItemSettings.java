package dev.amble.lib.item;

import net.fabricmc.fabric.api.item.v1.CustomDamageHandler;
import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;

import net.minecraft.component.ComponentType;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.resource.featuretoggle.FeatureFlag;
import net.minecraft.util.Rarity;

public class AItemSettings extends Item.Settings {

    private ItemGroup group;

    public AItemSettings group(ItemGroup group) {
        this.group = group;
        return this;
    }

    public AItemSettings group(RegistryKey<ItemGroup> group) {
        this.group = Registries.ITEM_GROUP.get(group);
        return this;
    }

    @Override
    public AItemSettings equipmentSlot(EquipmentSlotProvider equipmentSlotProvider) {
        return (AItemSettings) super.equipmentSlot(equipmentSlotProvider);
    }

    @Override
    public AItemSettings customDamage(CustomDamageHandler handler) {
        return (AItemSettings) super.customDamage(handler);
    }

    @Override
    public AItemSettings food(FoodComponent foodComponent) {
        return (AItemSettings) super.food(foodComponent);
    }

    @Override
    public AItemSettings maxCount(int maxCount) {
        return (AItemSettings) super.maxCount(maxCount);
    }

    @Override
    public AItemSettings maxDamage(int maxDamage) {
        return (AItemSettings) super.maxDamage(maxDamage);
    }

    @Override
    public AItemSettings recipeRemainder(Item recipeRemainder) {
        return (AItemSettings) super.recipeRemainder(recipeRemainder);
    }

    @Override
    public AItemSettings rarity(Rarity rarity) {
        return (AItemSettings) super.rarity(rarity);
    }

    @Override
    public AItemSettings fireproof() {
        return (AItemSettings) super.fireproof();
    }

    @Override
    public AItemSettings requires(FeatureFlag... features) {
        return (AItemSettings) super.requires(features);
    }

    @Override
    public <T> AItemSettings component(ComponentType<T> type, T value) {
        return (AItemSettings) super.component(type, value);
    }

    @Override
    public AItemSettings attributeModifiers(AttributeModifiersComponent modifiers) {
        return (AItemSettings) super.attributeModifiers(modifiers);
    }

    public ItemGroup group() {
        return group;
    }
}