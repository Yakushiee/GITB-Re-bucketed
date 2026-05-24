package com.yaku.gitbneo;

import com.yaku.gitbneo.item.BucketOf;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEM_REG = DeferredRegister.createItems(Main.MOD_ID);

    public static final DeferredItem<Item> GENERIC_BUCKET_OF = ITEM_REG.register("bucket_of",
                    () -> new BucketOf(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus modBus) {
        ITEM_REG.register(modBus);
        modBus.addListener(ModItems::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.GENERIC_BUCKET_OF);
        }
    }
}
