package com.oliver.erydonthemelios;

import net.fabricmc.api.ClientModInitializer;

public final class ErydonThemeliosClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ErydonThemelios.LOGGER.info("[{}] Client ready", ErydonThemelios.MOD_ID);
    }
}
