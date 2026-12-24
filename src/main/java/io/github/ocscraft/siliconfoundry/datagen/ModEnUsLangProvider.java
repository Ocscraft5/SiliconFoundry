package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModEnUsLangProvider extends LanguageProvider {
    public ModEnUsLangProvider(PackOutput output) {
        super(output, SiliconFoundry.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {

    }
}
