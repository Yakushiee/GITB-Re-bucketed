package com.yaku.gitbneo.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class BucketOf extends Item {

    public BucketOf(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        BlockHitResult trace = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        BlockPos targetPos = trace.getBlockPos();

        if (!player.mayInteract(level, targetPos)) {
            return new InteractionResultHolder<>(InteractionResult.FAIL, heldItem);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        player.playSound(SoundEvents.BUCKET_EMPTY_FISH, 1.0f, 1.0f);

        // Client check
        if (level.isClientSide) {
            return new InteractionResultHolder<>(InteractionResult.PASS, heldItem);
        }

        BlockState blockState = level.getBlockState(targetPos);
        if (!blockState.getCollisionShape(level, targetPos).isEmpty()) {
            targetPos = targetPos.offset(trace.getDirection().getNormal());
        }

        summonEntity(level, heldItem, targetPos, player);
        if (player.isCreative()) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, heldItem);
        }

        ItemStack bucket = new ItemStack(Items.BUCKET);
        heldItem.shrink(1);
        if (heldItem.isEmpty()) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, bucket);
        }

        if (!player.getInventory().add(bucket)) {
            player.drop(bucket, false);
        }

        return new InteractionResultHolder<>(InteractionResult.PASS, heldItem);
    }

    public void summonEntity(Level level, ItemStack item, BlockPos pos, Player player) {
        ServerLevel server = (ServerLevel) level;

        CustomData customData = item.get(DataComponents.CUSTOM_DATA);
        if (customData == null && customData.isEmpty()) {
            return;
        }
        CompoundTag tag = customData.copyTag();
        CompoundTag entityData = tag.getCompound("EntityData");

        EntityType.loadEntityRecursive(entityData, server, e -> {
            e.setPos(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f);
            while (!server.tryAddFreshEntityWithPassengers(e)) {
                e.setUUID(UUID.randomUUID());
            }
            return e;
        });
    }
}
