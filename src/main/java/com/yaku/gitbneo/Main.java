package com.yaku.gitbneo;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(Main.MOD_ID)
public class Main {
    public static final String MOD_ID = "gitbneo";

    public Main(IEventBus modBus) {
        ModItems.register(modBus);
    }
}
