package com.oliver.erydonthemelios;

import com.oliver.erydonthemelios.client.CollectionResourcePackNotice;
import net.fabricmc.api.ClientModInitializer;

public final class ErydonThemeliosClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CollectionResourcePackNotice.register();
        ErydonThemelios.LOGGER.info("[{}] Client ready", ErydonThemelios.MOD_ID);
    }
}
