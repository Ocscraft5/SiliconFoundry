package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStatesProvider extends BlockStateProvider {

    public ModBlockStatesProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, SiliconFoundry.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(ModBlocks.TEST_BLOCK_2.get(),cubeAll(ModBlocks.TEST_BLOCK_2.get()));

    }
}
