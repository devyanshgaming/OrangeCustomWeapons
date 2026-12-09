
package com.orangemc.customweapons;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class WeaponManager {

    private final OrangeCustomWeapons plugin;
    private final NamespacedKey weaponKey;

    public WeaponManager(
            OrangeCustomWeapons plugin,
            NamespacedKey weaponKey
    ) {
        this.plugin = plugin;
        this.weaponKey = weaponKey;
    }

    public ItemStack createRiftblade() {

        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();

        meta.setDisplayName(
                OrangeCustomWeapons.color("&c&lCrimson Riftblade")
        );

        List<String> lore = new ArrayList<>();
        lore.add(OrangeCustomWeapons.color("&7A blade forged in the Crimson Rift."));
        lore.add("");
        lore.add(OrangeCustomWeapons.color("&cRight-click: Rift Slash"));
        lore.add(OrangeCustomWeapons.color("&4Sneak + Right-click: Blood Nova"));
        lore.add(OrangeCustomWeapons.color("&cPassive: Crimson Hunger"));

        meta.setLore(lore);
        meta.setUnbreakable(true);

        meta.getPersistentDataContainer().set(
                weaponKey,
                PersistentDataType.BYTE,
                (byte) 1
        );

        // Netherite sword total is 8 HP.
        // Add 2 HP to reach 10 HP total attack damage.
        meta.addAttributeModifier(
                Attribute.ATTACK_DAMAGE,
                new AttributeModifier(
                        new NamespacedKey(plugin, "riftblade_damage"),
                        12.0,
                        AttributeModifier.Operation.ADD_NUMBER,
                        EquipmentSlotGroup.MAINHAND
                )
        );

        sword.setItemMeta(meta);
        return sword;
    }

    public boolean isRiftblade(ItemStack item) {

        if (item == null
                || item.getType() != Material.NETHERITE_SWORD
                || !item.hasItemMeta()) {
            return false;
        }

        Byte marker = item.getItemMeta()
                .getPersistentDataContainer()
                .get(weaponKey, PersistentDataType.BYTE);

        return marker != null && marker == (byte) 1;
    }
}
