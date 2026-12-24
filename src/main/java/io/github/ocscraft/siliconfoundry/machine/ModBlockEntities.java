package io.github.ocscraft.siliconfoundry.machine;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SiliconFoundry.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RollingMachineBlockEntity>> ROLLING_MACHINE =
            BLOCK_ENTITY_TYPES.register("rolling_machine",
                    () -> BlockEntityType.Builder.of(RollingMachineBlockEntity::new,
                            ModBlocks.ROLLING_MACHINE.get()).build(null));

    private ModBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
