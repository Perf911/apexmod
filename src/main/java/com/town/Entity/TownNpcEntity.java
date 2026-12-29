package com.town.entity;

import com.town.TownMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class TownNpcEntity extends VillagerEntity {
    public TownNpcEntity(EntityType<? extends TownNpcEntity> entityType, World world) {
        super((EntityType<? extends VillagerEntity>) entityType, world);
        this.setInvulnerable(true);
        this.setPersistent();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && player instanceof ServerPlayerEntity sp) {
            String name = this.getCustomName() != null ? this.getCustomName().getString() : "НПС";
            TownMod.npcInteract(sp, name);
        }
        return ActionResult.SUCCESS;
    }
}
