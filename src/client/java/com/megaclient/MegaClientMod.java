package com.megaclient;

import net.fabricmc.api.ClientModInitializer;

public class MegaClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();
    }
}
