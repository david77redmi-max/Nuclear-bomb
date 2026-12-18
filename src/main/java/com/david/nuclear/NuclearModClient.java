package com.david.nuclear;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class NuclearModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(NuclearMod.FAT_MAN_SCREEN_HANDLER, FatManScreen::new);
    }
}
