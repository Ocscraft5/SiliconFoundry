package io.github.ocscraft.siliconfoundry.machine;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, SiliconFoundry.MOD_ID);

    /** IMenuTypeExtension.create(工厂)：工厂签名是 (int syncId, Inventory inv, RegistryFriendlyByteBuf buf) */
    public static final DeferredHolder<MenuType<?>, MenuType<RollingMachineMenu>> ROLLING_MACHINE =
            MENU_TYPES.register("rolling_machine",
                    () -> IMenuTypeExtension.create(RollingMachineMenu::new));

    private ModMenus() {}

    public static void register(IEventBus modEventBus) {
        MENU_TYPES.register(modEventBus);
    }
}
