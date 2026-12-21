# EchoClient — Modern Mace PvP Setup (MC 26.3)

Guide for players coming from 1.8.9. Modern PvP is mace/wind-charge based:
big smash attacks, elytra+windcharge flight, totem economy. This client has
dedicated modules for all of it.

## 1. Install

1. Minecraft **26.3** + **Fabric Loader 0.19.5+**
2. `mods/` folder needs exactly two jars:
   - `EchoClientSrcByLorex.jar` (from the release)
   - `fabric-api` for 26.3 (`fabric-api-0.162.0+26.3.jar` or newer)
3. Launch. Client loads with vanilla profile on first run.

Your profiles live in `<instance>/config/echo/profiles.json`. Copy that file
between instances to move your whole setup (binds, settings, HUD layout).

## 2. The basics

| Action | How |
|---|---|
| Open Click GUI | **Right Shift** (default) |
| Enable a module | Click its row in the dashboard |
| Bind a module | Open module, click the bind field, press the key you want |
| HUD editor | Dashboard → HUD tab, drag elements, edit scale/opacity |
| Profiles | Dashboard → Configs panel, save/load/export/import |

Everything is one dashboard now — there is no separate ClickGui screen like
1.8.9 clients.

## 3. Recommended mace PvP loadout

### Combat (the core)

| Module | What it does | Bind? |
|---|---|---|
| **Auto Mace** | Auto-attacks while holding a mace | ON, no bind |
| **Mace Swap** | Swaps to mace for attacks, back after | bind to your attack flow |
| **Aim Assist** | Smooth aim onto targets | ON, no bind |
| **Auto Clicker** | Clicks attack for you (off by default) | ON if you don't like AimAssist |
| **Backtrack** | Hits targets at their previous position — the modern replacement for 1.8 "reach" | ON |
| **Knockback Delay** | Delays incoming knockback packets | ON |
| **Velocity** | Modify knockback you receive (percentage-based) | ON, tune % down |
| **Shield Breaker** | Breaks enemy shields (axe usage logic) | ON |
| **Totem Hit** | Swaps to knockback sword when attacking with totem | ON |

### Movement (mace flight + reset gameplay)

| Module | What it does |
|---|---|
| **Key Charge** | Charge attack on a key — the wind-charge/mace core |
| **Sprint Reset** | Resets sprint for W-tap style KB control |
| **Jump Reset** | Jumps on hit to cut knockback |
| **No Jump Delay** | Removes the vanilla jump cooldown (1.8-style bunny hop) |
| **Keep Sprint** | Keeps you sprinting through combat |
| **No Slow** | No slowdown while eating/using items |

### Utility (staying alive)

| Module | What it does |
|---|---|
| **Auto Totem / Totem Hand / Offhand** | Totem management — pick ONE primary, learn its settings |
| **Elytra Swap** | Swaps elytra onto chest for mace flight mid-fight |
| **Smart Pot** | Auto splash/pot logic |
| **Pot Refill** | Refills pots from EC chest |
| **Key Pearl** | Pearl throw on a keybind |
| **MLG** | Auto water-bucket/save on falls |

### Render (visibility)

| Module | Why |
|---|---|
| **Target ESP** | Highlights your target |
| **Trajectories** | Wind charge / pearl / bow arcs |
| **Target HUD** | Enemy HP/armor panel |
| **Armor Status** | Your gear durability |
| **Keybinds** (HUD) | Shows active binds on screen |
| **Full Bright** | See in caves/sky bases |

### Skip for mace PvP

AutoCrystal / AutoAnchor / XBow are crystal/anchor/x-bow loadout modules —
separate metas. Piercing, SpearAssist etc. are for trident/spear fights.

## 4. Suggested binds (from 1.8.9 habits)

- **R Shift** — Click GUI (default)
- **V** — Key Charge (your new "crit key")
- **G** — Key Pearl
- **B** — Elytra Swap (flight toggle mid-fight)
- **F** — leave vanilla offhand swap; let Auto Totem handle it
- **M** — MLG toggle (panic key)

Don't bind more than ~5 modules. Everything else toggles in the GUI between
fights.

## 5. Anticheat reality check (modern vs 1.8.9)

- Modern servers watch for **packet timing** patterns, not just reach. Keep
  Knockback Delay low and Backtrack ticks small (default values are sane).
- Speed/Step/Timer are loud on modern anticheats — leave them off on servers
  you care about.
- AutoTotem + KeepSprint + NoSlow are the quiet loadout; aim modules are the
  riskiest — tune Aim Assist strength down from default.

## 6. If something feels broken

- The config is `config/echo/profiles.json` — delete it and the client resets
  to defaults (a `.bak` copy is kept next to it).
- Binds store as labels, so profiles survive client updates.
- Check `latest.log` for `[ECHOTRACE]` lines when a bind doesn't respond —
  they show the key + action the client received.
