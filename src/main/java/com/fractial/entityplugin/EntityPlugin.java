package com.fractial.entityplugin;

import com.fractial.entityplugin.entity.ai.MobGoal;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.CaveSpider;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;

public final class EntityPlugin extends JavaPlugin {
    public static final String ID = "entity";

    @Override
    public void onEnable() {
        final BasicCommand entitySpawn = (commandSourceStack, strings) -> {
            if (!(commandSourceStack.getSender() instanceof Player player)) return;

            Mob mob = player.getWorld().spawn(player.getLocation(), CaveSpider.class);
            mob.setCustomName("Gustav");
            Bukkit.getMobGoals().removeAllGoals(mob);
            Bukkit.getMobGoals().addGoal(mob, 0, new MobGoal(mob, player, true, true));
        };

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register("entityspawn", entitySpawn);
        });
    }

    @Override
    public void onDisable() {
    }
}
