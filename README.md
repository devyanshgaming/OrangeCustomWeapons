
# ⚔️ OrangeCustomWeapons

A custom weapon plugin developed for **OrangeMC**, powered by Paper 1.21.5+.

## 🔥 Crimson Riftblade

The Crimson Riftblade is a legendary weapon designed for OrangeMC's Survival SMP.

### Weapon Stats

| Feature | Details |
|---|---|
| Base weapon | Netherite Sword |
| Attack damage | 10 HP |
| Durability | Unbreakable |
| Rarity | Legendary |

### Special Abilities

**1. Rift Slash**
- Damage: 8 HP
- Range: 8 blocks
- Activation: Right-click
- Cooldown: 12 seconds

**2. Blood Nova**
- Damage: 10 HP
- Radius: 4 blocks
- Activation: Sneak + Right-click
- Knockback effect
- Cooldown: 25 seconds

**3. Crimson Hunger**
- Restores 4 HP (2 hearts) after killing a player.
- Internal cooldown: 5 seconds.

## ⚙️ Commands

| Command | Description |
|---|---|
| `/ocw give <player> riftblade` | Give the weapon |
| `/ocw info` | View weapon information |
| `/ocw reload` | Reload configuration |

Permission: `orangecustomweapons.admin`

Default permission: OP.

## 🛠️ Requirements

- Minecraft Paper 1.21.5+
- Java 21
- GitHub Actions for automatic building

## 📦 Installation

1. Download the compiled JAR from GitHub Actions.
2. Put `OrangeCustomWeapons.jar` inside your server's `plugins` folder.
3. Restart your server.
4. Use `/plugins` to verify installation.

## 🎁 Crate Integration

The weapon can be given through a crate reward command:

`ocw give <player> riftblade`

Use the correct player placeholder for your installed crate plugin.

## ⚠️ Current Limitations

- The sword currently uses the vanilla Netherite Sword appearance.
- A separate custom resource-pack model and texture are not included yet.
- Crate placeholder configuration must be adapted to the installed crate plugin.

---

**Developed for OrangeMC**
