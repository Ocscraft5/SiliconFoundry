package io.github.ocscraft.siliconfoundry.recipe;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {

    /** 配方类型注册表（对应 Registries.RECIPE_TYPE） */
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, SiliconFoundry.MOD_ID);

    /** 配方序列化器注册表（对应 Registries.RECIPE_SERIALIZER） */
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SiliconFoundry.MOD_ID);

    /** 配方的 "type" 字段（JSON 里写 siliconfoundry:rolling） */
    public static final DeferredHolder<RecipeType<?>, RecipeType<RollingRecipe>> ROLLING_TYPE =
            RECIPE_TYPES.register("rolling",
                    () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(SiliconFoundry.MOD_ID, "rolling")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RollingRecipe>> ROLLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("rolling", RollingRecipe.Serializer::new);

    private ModRecipes() {}

    /** 在主类构造方法里调用一次：把两个注册表挂到 mod 事件总线上。 */
    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
