
package com.orangemc.customweapons;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityListener implements Listener {

    private final OrangeCustomWeapons plugin;
    private final WeaponManager weapons;

    private final Map<UUID, Long> slashCooldowns = new HashMap<>();
    private final Map<UUID, Long> novaCooldowns = new HashMap<>();
    private final Map<UUID, Long> hungerCooldowns = new HashMap<>();

    public AbilityListener(
            OrangeCustomWeapons plugin,
            WeaponManager weapons
    ) {
        this.plugin = plugin;
        this.weapons = weapons;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {

        if (event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_AIR
                && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();

        if (!weapons.isRiftblade(
                player.getInventory().getItemInMainHand())) return;

        event.setCancelled(true);

        if (player.isSneaking()) {
            if (useCooldown(player, novaCooldowns,
                    "abilities.blood-nova.cooldown-seconds")) {
                bloodNova(player);
            }
        } else {
            if (useCooldown(player, slashCooldowns,
                    "abilities.rift-slash.cooldown-seconds")) {
                riftSlash(player);
            }
        }
    }

    private boolean useCooldown(
            Player player,
            Map<UUID, Long> cooldowns,
            String configPath
    ) {
        long now = System.currentTimeMillis();

        long duration = plugin.getConfig()
                .getLong(configPath, 12) * 1000L;

        long ready = cooldowns.getOrDefault(
                player.getUniqueId(), 0L
        );

        if (ready > now) {
            long seconds = Math.max(
                    1, (ready - now + 999) / 1000
            );

            player.sendMessage(
                    OrangeCustomWeapons.color(
                            plugin.getConfig().getString(
                                    "messages.cooldown",
                                    "&cReady in %seconds%s"
                            ).replace("%seconds%", String.valueOf(seconds))
                    )
            );

            return false;
        }

        cooldowns.put(player.getUniqueId(), now + duration);
        return true;
    }

    private void riftSlash(Player player) {

        double range = plugin.getConfig().getDouble(
                "abilities.rift-slash.range", 8.0
        );

        double damage = plugin.getConfig().getDouble(
                "abilities.rift-slash.damage", 8.0
        );

        var eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        RayTraceResult hit = player.getWorld().rayTraceEntities(
                eye,
                direction,
                range,
                0.65,
                entity -> entity instanceof LivingEntity
                        && entity != player
        );

        // Red energy trail
        for (double distance = 0.4;
             distance <= range;
             distance += 0.35) {

            var point = eye.clone().add(
                    direction.clone().multiply(distance)
            );

            player.getWorld().spawnParticle(
                    Particle.DUST,
                    point,
                    2,
                    0.08, 0.08, 0.08,
                    0,
                    new Particle.DustOptions(
                            Color.fromRGB(190, 15, 35),
                            1.5f
                    )
            );
        }

        player.getWorld().playSound(
                player.getLocation(),
                Sound.ENTITY_PLAYER_ATTACK_SWEEP,
                1.0f,
                0.65f
        );

        if (hit != null
                && hit.getHitEntity() instanceof LivingEntity target) {

            target.damage(damage, player);

            target.getWorld().spawnParticle(
                    Particle.CRIT,
                    target.getLocation().add(0, 1, 0),
                    18,
                    0.35, 0.45, 0.35,
                    0.12
            );

            target.getWorld().playSound(
                    target.getLocation(),
                    Sound.ENTITY_LIGHTNING_BOLT_IMPACT,
                    0.5f,
                    1.5f
            );
        }
    }

    private void bloodNova(Player player) {

        double radius = plugin.getConfig().getDouble(
                "abilities.blood-nova.radius", 4.0
        );

        double damage = plugin.getConfig().getDouble(
                "abilities.blood-nova.damage", 10.0
        );

        double knockback = plugin.getConfig().getDouble(
                "abilities.blood-nova.knockback", 1.15
        );

        var center = player.getLocation();

        player.getWorld().spawnParticle(
                Particle.EXPLOSION,
                center.clone().add(0, 1, 0),
                1
        );

        player.getWorld().spawnParticle(
                Particle.DUST,
                center.clone().add(0, 1, 0),
                90,
                radius / 2, 0.5, radius / 2,
                0,
                new Particle.DustOptions(
                        Color.fromRGB(190, 15, 35),
                        1.8f
                )
        );

        player.getWorld().playSound(
                center,
                Sound.ENTITY_GENERIC_EXPLODE,
                1.0f,
                0.8f
        );

        for (Entity entity :
                player.getNearbyEntities(radius, radius, radius)) {

            if (!(entity instanceof LivingEntity target)) continue;
            if (target.equals(player)) continue;

            if (target.getLocation().distanceSquared(center)
                    > radius * radius) continue;

            target.damage(damage, player);

            Vector push = target.getLocation()
                    .toVector()
                    .subtract(center.toVector());

            if (push.lengthSquared() > 0.0001) {
                target.setVelocity(
                        push.normalize()
                                .multiply(knockback)
                                .setY(0.35)
                );
            }
        }
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {

        Player killer = event.getEntity().getKiller();

        if (killer == null) return;

        boolean holding =
                weapons.isRiftblade(
                        killer.getInventory().getItemInMainHand()
                )
                || weapons.isRiftblade(
                        killer.getInventory().getItemInOffHand()
                );

        if (!holding) return;

        long now = System.currentTimeMillis();

        long ready = hungerCooldowns.getOrDefault(
                killer.getUniqueId(), 0L
        );

        if (ready > now) return;

        hungerCooldowns.put(
                killer.getUniqueId(),
                now + plugin.getConfig().getLong(
                        "abilities.crimson-hunger.cooldown-seconds",
                        5
                ) * 1000L
        );

        double heal = plugin.getConfig().getDouble(
                "abilities.crimson-hunger.heal", 4.0
        );

        killer.setHealth(
                Math.min(
                        killer.getMaxHealth(),
                        killer.getHealth() + heal
                )
        );

        killer.getWorld().spawnParticle(
                Particle.HEART,
                killer.getLocation().add(0, 1, 0),
                6,
                0.4, 0.5, 0.4,
                0.0
        );

        killer.getWorld().playSound(
                killer.getLocation(),
                Sound.ENTITY_PLAYER_LEVELUP,
                0.7f,
                1.6f
        );
    }
}
