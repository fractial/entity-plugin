package com.fractial.entityplugin.entity.ai;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import com.fractial.entityplugin.EntityPlugin;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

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

    public MobGoal(Mob mob, LivingEntity owner) {
        this.mob = mob;
        this.owner = owner;
    }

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
        if (!target.isValid() || target.equals(owner)) return false;

        if (target instanceof Player player) return player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR;
        else if (target instanceof Mob mob) {
           Goal<Mob> goal = Bukkit.getMobGoals().getGoal(mob, key);
           if (goal instanceof MobGoal mobGoal) {
               return !mobGoal.getOwner().equals(owner);
           }
        }
        return true;
    }

    public void setTarget(LivingEntity newTarget) {
        if (isValidTarget(newTarget)) target = newTarget;
    }

    @Override
    public boolean shouldActivate() {
        return true;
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

    @Override
    public void tick() {
        if (target == null) {
            if (!owner.getWorld().equals(mob.getWorld())) {
                mob.teleport(owner);
                return;
            }
            mob.setTarget(null);
            double distance = owner.getLocation().distance(mob.getLocation());
            if (distance > maxDistance) {
                mob.teleport(owner);
                return;
            }
            if (distance > moveDistance) mob.getPathfinder().moveTo(owner);
            return;
        }
        if (!isValidTarget(target)) {
            target = null;
            return;
        }

        double distance = owner.getLocation().distance(mob.getLocation());
        if (distance > maxForgetTargetDistance) {
            target = null;
            return;
        }

        mob.setTarget(target);
    }

    @EventHandler
    private void onEntityRemoveFromWorld(EntityRemoveFromWorldEvent event) {
        if (event.getEntity().equals(mob)) HandlerList.unregisterAll(this);
    }

    @EventHandler
    private void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager().equals(owner)) {
            if (event.getEntity().equals(mob)) {
                event.setCancelled(true);
                return;
            }

            if (!(event.getEntity() instanceof LivingEntity victim) || target != null) return;

            if (victim instanceof Player && attackPlayers) setTarget(victim);
            else if (victim instanceof Mob && attackMobs) setTarget(victim);
            return;
        }

        if (event.getEntity().equals(owner) || event.getEntity().equals(mob)) {
            if (!(event.getDamager() instanceof LivingEntity damager) || target != null) return;

            if (damager instanceof Player && attackPlayers) setTarget(damager);
            else if (damager instanceof Mob && attackMobs) setTarget(damager);
        }
    }
}
