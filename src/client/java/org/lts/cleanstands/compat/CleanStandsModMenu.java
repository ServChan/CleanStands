package org.lts.cleanstands.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.lts.cleanstands.gui.CleanStandsConfigScreen;

public class CleanStandsModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CleanStandsConfigScreen::new;
    }
}
