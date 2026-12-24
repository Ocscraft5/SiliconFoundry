package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        super.buildRecipes(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,ModBlocks.TEST_BLOCK_2)
                .pattern("CCC")
                .pattern("CCC")
                .pattern("CCC")
                .define('C',ModItems.CPU8086)
                // 解锁条件：拿到过 CPU8086 才在配方书里显示。
                // 1.21.1 里必须有至少一个 unlockedBy，否则 save() → ensureValid() 抛
                // IllegalStateException: No way of obtaining recipe siliconfoundry:test_block_2
                .unlockedBy("has_cpu", has(ModItems.CPU8086))
                .save(recipeOutput);

        // 卷板机的 4 条加工配方（锭→板、板→棒）。RecipeProvider 的 getName() 是 final，
        // 不能另起第二个 RecipeProvider（会报 Duplicate provider: Recipes），所以合并在这里。
        ModRollingRecipeProvider.addRecipes(recipeOutput);
    }
    //多个物品熔炼为一个结果存放的列表
    //public static final List<ItemLike> INGREDIENTS = List.of(ModItems.MEMORY_DDR1,ModItems.DIRT_CAKE)


//熔炉配方
    protected static void oreSmelting(
            RecipeOutput recipeOutput, List<ItemLike> ingredients, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group
    ) {
        oreCooking(
                recipeOutput,
                RecipeSerializer.SMELTING_RECIPE,
                SmeltingRecipe::new,
                ingredients,
                category,
                result,
                experience,
                cookingTime,
                group,
                "_from_smelting"
        );
    }

    protected static void oreBlasting(
            RecipeOutput recipeOutput, List<ItemLike> ingredients, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group
    ) {
        oreCooking(
                recipeOutput,
                RecipeSerializer.BLASTING_RECIPE,
                BlastingRecipe::new,
                ingredients,
                category,
                result,
                experience,
                cookingTime,
                group,
                "_from_blasting"
        );
    }

    protected static <T extends AbstractCookingRecipe> void oreCooking(
            RecipeOutput recipeOutput,
            RecipeSerializer<T> serializer,
            AbstractCookingRecipe.Factory<T> recipeFactory,
            List<ItemLike> ingredients,
            RecipeCategory category,
            ItemLike result,
            float experience,
            int cookingTime,
            String group,
            String suffix
    ) {
        for (ItemLike itemlike : ingredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), category, result, experience, cookingTime, serializer, recipeFactory)
                    .group(group)
                    .unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(recipeOutput, SiliconFoundry.MOD_ID + ":" + getItemName(result) + suffix + "_" + getItemName(itemlike));
        }
    }

}
