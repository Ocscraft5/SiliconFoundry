package io.github.ocscraft.siliconfoundry.item;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class CreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB_DEFERRED_REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB,SiliconFoundry.MOD_ID);
    public static final Supplier<CreativeModeTab> SILICONFOUDRY =
            CREATIVE_MODE_TAB_DEFERRED_REGISTER.register
                    (

                    "siliconfoudry",()->CreativeModeTab.builder()
                    .icon(()->new ItemStack(ModItems.CPU8086.get()))
                    .title(Component.translatable("itemGroup.siliconfoundry"))
                    .displayItems((parameters, output) ->{
                        //output.accept();
                                output.accept(ModItems.CPU8086);
                                output.accept(ModItems.COALFIRED_GENERATOR);
                                output.accept(ModItems.FIRST);
                                output.accept(ModItems.DIRT_CAKE);
                                output.accept(ModItems.MEMORY_DDR1);
                                output.accept(ModItems.SOLAR_THERMAL_HEAEXCHANGER);
                                output.accept(ModItems.COPPER_STICK);
                                output.accept(ModItems.IRON_PLATE);
                                output.accept(ModItems.COPPER_PLATE);
                                output.accept(ModItems.IRON_STICK);

                                output.accept(ModBlocks.TEST_BLOCK_2_ITEM);
                                output.accept(ModBlocks.ICE_ETHER_ORE);
                                output.accept(ModBlocks.TEST_BLOCK_2);
                                output.accept(ModBlocks.ROLLING_MACHINE);


                    }
//.withTabsBefore(ResourceLocation.read("minecraft",""))
                    ).build());

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TAB_DEFERRED_REGISTER.register(bus);
    }
}
