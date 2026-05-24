package com.yaku.gitbneo.handler;

import com.yaku.gitbneo.Main;
import com.yaku.gitbneo.ModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Main.MOD_ID)
public class LevelInteractHandler {

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack item = event.getItemStack();
        Entity target = event.getTarget();

        if (!(item.getItem() == Items.BUCKET) || player.isCrouching() || !target.isAlive()) {
            return;
        }

        if (!(target instanceof Mob)) {
            return;
        }

        Item bucketOf = ModItems.GENERIC_BUCKET_OF.get();
        prepareEntity(target);
        ItemStack itemStack = serializeEntityToItem(bucketOf, target);

        target.playSound(SoundEvents.BUCKET_FILL_FISH, 1.0f, 1.0f);
        if (!target.level().isClientSide()) {
            CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, itemStack);
        }

        if (!player.isCreative()) {
            item.shrink(1);
            if (item.isEmpty()) {
                player.setItemInHand(hand, itemStack);
            }
            else if (!player.getInventory().add(itemStack)) {
                player.drop(itemStack, false);
            }
        }

        target.remove(Entity.RemovalReason.DISCARDED);
        event.setCancellationResult(InteractionResult.PASS);
    }

    private static void prepareEntity(Entity entity) {
        entity.ejectPassengers();
        entity.setDeltaMovement(0, 0, 0);
        entity.fallDistance = 0;
    }

    private static ItemStack serializeEntityToItem(Item item, Entity entity) {
        ItemStack itemStack = new ItemStack(item);
        CompoundTag tag = new CompoundTag();
        CompoundTag temp = new CompoundTag();

        entity.save(temp);
        tag.put("EntityData", temp);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        Component nameComponent = Component.literal("\"" + entity.getName().getString() + "\"");
        List<Component> lore = new ArrayList<>();
        lore.add(nameComponent);
        itemStack.set(DataComponents.LORE, new ItemLore(lore));

        return itemStack;
    }
}
