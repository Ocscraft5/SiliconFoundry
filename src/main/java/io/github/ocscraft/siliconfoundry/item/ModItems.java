package io.github.ocscraft.siliconfoundry.item;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(SiliconFoundry.MOD_ID);

    public static  final DeferredItem<Item> FIRST = ITEMS.register("first", () ->new Item(new Item.Properties().fireResistant()));
    public static  final DeferredItem<Item>  CPU8086 = ITEMS.register("cpu8086", () ->new Item(new Item.Properties()));
    public static  final DeferredItem<Item> COALFIRED_GENERATOR = ITEMS.register("coalfired_generator", () ->new Item(new Item.Properties()));
    public static  final DeferredItem<Item> SOLAR_THERMAL_HEAEXCHANGER = ITEMS.register("solar_thermal_heaexchanger", () ->new Item(new Item.Properties()));
    public static  final DeferredItem<Item> MEMORY_DDR1 = ITEMS.register("memory_ddr1", () ->new Item(new Item.Properties().stacksTo(100)));
    public static final  DeferredItem<Item>  DIRT_CAKE = ITEMS.register("dirt_cake",
            () ->new Item(new Item.Properties()
            .food(new FoodProperties.Builder()
            .nutrition(6)              // 回多少饥饿值
            .saturationModifier(0.6F)  // 饱和度系数
            .alwaysEdible()            // 饱了也能吃（可选）
            .build())));
    public static final  DeferredItem<Item> RAW_TEST_ORE = ITEMS.register("raw_test_block", () ->new Item(new Item.Properties()));
    public static final  DeferredItem<Item> IRON_PLATE = ITEMS.register("iron_plate", () ->new Item(new Item.Properties()));
    public static final  DeferredItem<Item> COPPER_PLATE = ITEMS.register("copper_plate", () ->new Item(new Item.Properties()));
    public static final  DeferredItem<Item> IRON_STICK = ITEMS.register("iron_stick", () ->new Item(new Item.Properties()));
    public static final  DeferredItem<Item> COPPER_STICK = ITEMS.register("copper_stick", () ->new Item(new Item.Properties()));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
