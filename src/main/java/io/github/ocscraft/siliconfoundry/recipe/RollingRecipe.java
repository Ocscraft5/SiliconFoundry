package io.github.ocscraft.siliconfoundry.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 一条「卷板」配方：ingredient（原料）+ result（产物）。
 *
 * <p>record 会自动把 ingredient / result 变成 private final 字段，
 * 并生成构造方法 RollingRecipe(Ingredient, ItemStack) 以及访问器 ingredient() / result()。
 */
public record RollingRecipe(Ingredient ingredient, ItemStack result) implements Recipe<SingleRecipeInput> {

    /** ★ 加工时间（tick）：100 tick = 5 秒。所有卷板配方共用，写在代码里，不进 JSON。 */
    public static final int PROCESS_TIME = 100;

    /** 这份输入能不能做本配方。Ingredient.test 只看物品/标签对不对，不管数量。 */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    /** 做出来是什么东西。copy() 避免把同一个 ItemStack 对象反复发出去。 */
    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    /** 工作台 3×3 放不放得下 —— 我们的机器没有格子，返回 true 即可。 */
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    /** 展示用的产物。 */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ROLLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ROLLING_TYPE.get();
    }

    /**
     * 1.21 的 RecipeSerializer 要「两个 codec」：
     *   - codec()       → 给 JSON / 数据包用（MapCodec）
     *   - streamCodec() → 给网络传输用（StreamCodec）
     * 少写一个编译都过不了。
     */
    public static final class Serializer implements RecipeSerializer<RollingRecipe> {

        /** JSON ↔ 对象：读 "ingredient" 和 "result" 两个字段，再调 RollingRecipe 的构造方法。 */
        public static final MapCodec<RollingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RollingRecipe::ingredient),
                ItemStack.CODEC.fieldOf("result").forGetter(RollingRecipe::result)
        ).apply(inst, RollingRecipe::new));

        /** 网络：把两个字段按顺序写进 ByteBuf，再按顺序读出来。 */
        public static final StreamCodec<RegistryFriendlyByteBuf, RollingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, RollingRecipe::ingredient,
                ItemStack.STREAM_CODEC, RollingRecipe::result,
                RollingRecipe::new
        );

        @Override
        public MapCodec<RollingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RollingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
