package io.github.ocscraft.siliconfoundry.machine;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = SiliconFoundry.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModCapabilities {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // 物品槽（漏斗/管道可进出）
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.ROLLING_MACHINE.get(),
                (be, side) -> be.getInventory());

        // 能量（电缆可以往里送 FE）
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.ROLLING_MACHINE.get(),
                (be, side) -> be.getEnergyStorage());
    }
}
