package com.town.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class RokhlaEntity extends PathAwareEntity {
    public boolean hasPallet = false;

    public RokhlaEntity(EntityType<? extends RokhlaEntity> entityType, World world) {
        super((EntityType<? extends PathAwareEntity>) entityType, world);
    }

    public static DefaultAttributeContainer.Builder createRokhlaAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 10.0);
            if (nearest != null && this.distanceTo(nearest) > 2.5 && !this.isPassenger()) {
                this.getNavigation().startMovingTo(nearest, 1.2);
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient()) {
            if (player.getStackInHand(hand).isOf(com.town.TownMod.PALLET_ITEM)) {
                this.hasPallet = true;
                player.getStackInHand(hand).decrement(1);
                player.sendMessage(Text.literal("§aПаллета поставлена на рохлу."), true);
            } else {
                this.hasPallet = !this.hasPallet;
                player.sendMessage(Text.literal("§eРохла: паллета " + (hasPallet ? "есть" : "снята")), true);
            }
        }
        return ActionResult.SUCCESS;
    }
}
