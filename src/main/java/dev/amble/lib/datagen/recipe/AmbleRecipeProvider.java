package dev.amble.lib.datagen.recipe;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.block.Block;
import net.minecraft.data.server.recipe.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AmbleRecipeProvider extends FabricRecipeProvider {

    private final List<ShapelessRecipeJsonBuilder> shapelessRecipes = new ArrayList<>();
    private final List<ShapedRecipeJsonBuilder> shapedRecipes = new ArrayList<>();
    private final HashMap<SmithingTransformRecipeJsonBuilder, Identifier> smithingTransformRecipes = new HashMap<>();
    private final HashMap<ShapelessRecipeJsonBuilder, Identifier> shapelessRecipesWithNameHashMap = new HashMap<>();
    private final HashMap<ShapedRecipeJsonBuilder, Identifier> shapedRecipesWithNameHashMap = new HashMap<>();
    private final HashMap<StonecuttingRecipeJsonBuilder, Identifier> stonecutting = new HashMap<>();
    private final List<CookingRecipeJsonBuilder> blasting = new ArrayList<>();

    public AmbleRecipeProvider(FabricDataOutput output,
                               CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generate(RecipeExporter exporter) {
        shapelessRecipes.forEach(builder -> builder.offerTo(exporter));
        shapedRecipes.forEach(builder -> builder.offerTo(exporter));

        shapelessRecipesWithNameHashMap.forEach((builder, id) -> builder.offerTo(exporter, id));
        smithingTransformRecipes.forEach((builder, id) -> builder.offerTo(exporter, id));
        shapedRecipesWithNameHashMap.forEach((builder, id) -> builder.offerTo(exporter, id));
        stonecutting.forEach((builder, id) -> builder.offerTo(exporter, id));

        blasting.forEach(builder -> builder.offerTo(exporter));
    }

    public void addShapelessRecipe(ShapelessRecipeJsonBuilder builder) {
        if (!shapelessRecipes.contains(builder)) {
            shapelessRecipes.add(builder);
        }
    }

    public void addShapelessRecipe(ShapelessRecipeJsonBuilder builder, Identifier id) {
        shapelessRecipesWithNameHashMap.put(builder, id);
    }

    public void addSmithingTransformRecipe(SmithingTransformRecipeJsonBuilder builder, Identifier id) {
        smithingTransformRecipes.put(builder, id);
    }

    public void addShapedRecipe(ShapedRecipeJsonBuilder builder, Identifier id) {
        shapedRecipesWithNameHashMap.put(builder, id);
    }

    public void addShapedRecipe(ShapedRecipeJsonBuilder builder) {
        if (!shapedRecipes.contains(builder)) {
            shapedRecipes.add(builder);
        }
    }

    public void addStonecutting(Block in, Block out, int count) {
        Identifier id = getStonecuttingIdentifier(in, out);

        stonecutting.put(StonecuttingRecipeJsonBuilder
                .createStonecutting(Ingredient.ofItems(in), RecipeCategory.BUILDING_BLOCKS, out, count)
                .criterion("has_block", RecipeProvider.conditionsFromItem(in)), id);
    }

    public void addStonecutting(Block in, Block out) {
        addStonecutting(in, out, 1);
    }

    private Identifier getStonecuttingIdentifier(Block in, Block out) {
        return Identifier.of(this.output.getModId(),
                fixupBlockKey(in.getTranslationKey()) + "_to_" + fixupBlockKey(out.getTranslationKey()) + "_stonecutting");
    }

    private String fixupBlockKey(String key) {
        return key.substring(key.lastIndexOf(".") + 1);
    }

    public void addBlastFurnaceRecipe(CookingRecipeJsonBuilder cookingBuilder) {
        if (!blasting.contains(cookingBuilder)) {
            blasting.add(cookingBuilder);
        }
    }
}