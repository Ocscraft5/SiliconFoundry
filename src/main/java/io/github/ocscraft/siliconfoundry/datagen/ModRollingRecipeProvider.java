package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import io.github.ocscraft.siliconfoundry.recipe.RollingRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * 卷板机配方的 datagen。
 *
 * <p>注意：这里<b>不是</b>一个独立的 DataProvider —— 1.21.1 的 {@code RecipeProvider#getName()} 是 final，
 * 固定返回 "Recipes"，同时注册两个 RecipeProvider 会被 DataGenerator 拒绝（Duplicate provider: Recipes）。
 * 所以它只是一个「放配方的工具类」，由 {@link ModRecipesProvider#buildRecipes} 调用。
 */
public final class ModRollingRecipeProvider {

    private ModRollingRecipeProvider() {}

    /** 4 条卷板配方：锭 → 板，板 → 棒。 */
    public static void addRecipes(RecipeOutput output) {
        rolling(output, Items.IRON_INGOT,             ModItems.IRON_PLATE.get(),   "iron_ingot_to_iron_plate");
        rolling(output, ModItems.IRON_PLATE.get(),     ModItems.IRON_STICK.get(),   "iron_plate_to_iron_stick");
        rolling(output, Items.COPPER_INGOT,           ModItems.COPPER_PLATE.get(), "copper_ingot_to_copper_plate");
        rolling(output, ModItems.COPPER_PLATE.get(),   ModItems.COPPER_STICK.get(), "copper_plate_to_copper_stick");
    }

    /** 输出一条卷板配方。id → data/siliconfoundry/recipe/rolling/&lt;name&gt;.json */
    private static void rolling(RecipeOutput output, ItemLike input, ItemLike result, String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SiliconFoundry.MOD_ID, "rolling/" + name);
        output.accept(id, new RollingRecipe(Ingredient.of(input), new ItemStack(result)), null);
    }
}
