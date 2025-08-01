package com.fractial.entityplugin.entity.ai;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.fractial.entityplugin.EntityPlugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import java.util.EnumSet;

public class MobGoal implements Goal<Mob>, Listener {
    private final GoalKey<Mob> key = GoalKey.of(Mob.class, new NamespacedKey(EntityPlugin.ID, "mob"));
    private final Mob mob;
    private final LivingEntity owner;

    private LivingEntity target;
    private boolean attackPlayers = true;
    private boolean attackMobs = true;

    private double moveDistance = 3.5d;
    private double maxDistance = 16d;
    private double maxForgetTargetDistance = 40d;

    public MobGoal(Mob mob, LivingEntity owner, boolean attackPlayers, boolean attackMobs) {
        this.mob = mob;
        this.owner = owner;
        this.attackPlayers = attackPlayers;
        this.attackMobs = attackMobs;
    }

    public LivingEntity getOwner() {
        return owner;
    }

    public boolean isValidTarget(LivingEntity target) {
        if (!target.isValid() )
    }

    @Override
    public boolean shouldActivate() {
        return false;
    }

    @Override
    public boolean shouldStayActive() {
        return shouldActivate();
    }

    @Override
    public void start() {
        Bukkit.getPluginManager().registerEvents(this, EntityPlugin.getPlugin(EntityPlugin.class));
    }

    @Override
    public void stop() {
        HandlerList.unregisterAll(this);
    }

    @Override
    public GoalKey<Mob> getKey() {
        return key;
    }

    @Override
    public EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.TARGET);
    }
}
