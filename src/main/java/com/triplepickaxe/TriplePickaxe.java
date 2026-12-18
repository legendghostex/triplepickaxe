package com.triplepickaxe;

import com.triplepickaxe.mining.AreaMiner;
import net.fabricmc.api.ModInitializer;

public class TriplePickaxe implements ModInitializer {
    public static final String MOD_ID = "triplepickaxe";

    @Override
    public void onInitialize() {
        AreaMiner.register();
    }
}
