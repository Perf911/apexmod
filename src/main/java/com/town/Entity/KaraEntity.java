package com.town.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class KaraEntity extends PathAwareEntity {
    public int forkHeight = 0;

    public KaraEntity(EntityType<? extends KaraEntity> entityType, World world) {
        super((EntityType<? extends PathAwareEntity>) entityType, world);
    }

    public static DefaultAttributeContainer.Builder createKaraAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new WanderAroundFarGoal(this, 1.0));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(net.minecraft.entity.Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public net.minecraft.entity.Entity getControllingPassenger() {
        return this.getFirstPassenger();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient()) {
            if (this.getFirstPassenger() == null) {
                player.startRiding(this);
                player.sendMessage(Text.literal("§aСели на кару. WASD — ехать, Shift — тормоз, ПКМ — вилы."), true);
            } else {
                this.forkHeight = (this.forkHeight + 1) % 4;
                player.sendMessage(Text.literal("§eВилы подняты на ярус: " + this.forkHeight), true);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.getControllingPassenger() instanceof PlayerEntity player) {
            Vec3d look = player.getRotationVec(1.0f);
            double speed = player.isSneaking() ? 0.0 : 0.35;
            this.setYaw(player.getYaw());
            this.setVelocity(look.x * speed, this.getVelocity().y, look.z * speed);
            super.travel(Vec3d.ZERO);
            return;
        }
        super.travel(movementInput);
    }
}
