# The Murk

_(name subject to change)_

![Murk](https://cdn.modrinth.com/data/cached_images/949f4fcc72b1e9b776c12ad4cf4959da2aeae58d.png)


[![X (formerly Twitter) Follow](https://img.shields.io/twitter/follow/tiigerbones?style=for-the-badge&logo=X&color=grey)](https://twitter.com/tiigerbones)  [![CurseForge Downloads](https://img.shields.io/curseforge/dt/1344335?style=for-the-badge&logo=curseforge&labelColor=grey&color=grey)](https://www.curseforge.com/minecraft/mc-mods/the-murk-darkness-consumes)
[![Modrinth Downloads](https://img.shields.io/modrinth/dt/murk?style=for-the-badge&logo=modrinth&logoColor=white&color=limegreen)](https://modrinth.com/mod/murk)

**The Murk** is a horror-themed Fabric mod that turns darkness into something that hunts you. Stay in the dark and your **Dread** climbs. Whispers start, something walks just out of sight, your lights start failing, and when Dread peaks, *Murk's Grasp* takes hold and the thing in the dark comes for you.

The Murk is built around fear, not just damage. Most of what it does is a warning: sounds, screen edges, text. If you listen, you get out before it reaches you.

## Features

### Dread

- Every player has a **Dread** meter from 0 to 100. It is saved with the player and survives relogs.
- Dread rises in darkness (light below 3 by default) and drains in light.
- Dread moves through phases:
  - **Safe**: lit, or Dread is low.
  - **Low**: you're in the dark and Dread is building.
  - **Warning** (Dread 50): a line of text warns you that something is near. Dread now arrives in random surges, and the warning lasts at least 15 seconds before anything worse can happen.
  - **Grasped** (Dread 70): *Murk's Grasp* takes hold. You are slowed, blinded and hunted.
  - **Recovery**: you reached light. The grasp lingers for a few seconds, then lets go.
- Sleeping in a bed clears all Dread.

### Presence and footsteps

- As Dread rises you start hearing things
- Sounds come from a direction, so you can tell where "it" is.
- Sometimes it walks. Sometimes it darts around you quickly.
- Even when you're lit underground, you may hear distant footsteps now and then.

### The Murk and its swipes

- Once you're grasped, the Murk itself appears at the edge of the dark, behind or beside you, and runs at you to strike.
- Before each strike you get a cue: a growl and quick steps closing in. Then it hits, the screen flashes red, and it vanishes.
- Strikes come at uneven intervals.
- Grasp damage goes through armor, enchantments and resistance. Light is the only defense.
- In multiplayer, grasped players close together share one Murk. It hunts one of them, and the others are struck unseen.

### Cave Dread and combat Dread

- Caves are never fully safe. Deep underground, Dread slowly settles at a **cave floor** (30 by default) even when lit. Light alone won't lower it until you leave.
- Fighting hostile mobs underground pushes Dread higher, up to a **combat cap** (60 by default), and holds it there for a while after the last hit.

### Light disruption

- At high Dread underground, the Murk fights your light. It can snuff out the torch in your hand, blow out nearby candles, and put out campfires.
- Optional (off by default): it can knock torches off walls or out of your hand. Knocked torches usually drop, and sometimes break.

### Cave Comfort

- **Where you look matters.** Staring into the open dark in a cave adds Dread. Staring into a lit campfire calms you, easing Dread down, and buys you a grace period after you look away.
- **Safe rooms.** A well-lit, enclosed room underground with a door (a proper base) doesn't count as a cave.
- **Beds underground** only work with a lit campfire nearby, unless you're in a safe room. Otherwise: *"You don't feel safe enough to rest."*

### Penalties

- High Dread slows you down. From Dread 50, walking, mining, attacking and jumping all get weaker, up to the maximum at 100 Dread.

### Flower charms

Four craftable charms help you keep your nerve.

- **Flower Crown** (5 small flowers): Dread rises at half speed, and cave Dread takes about 5 minutes to reach the cave floor.
- **Sunflower Crown** (5 sunflowers): keeps cave Dread and combat Dread away completely underground.
- **Flower Pendant** and **Sunflower Pendant**: a crown with gold nuggets. They work the same as the crown.
  - With **Trinkets** installed, pendants go in the necklace slot and show on your character.
  - Without Trinkets, a pendant works from anywhere in your main inventory (not from backpacks).
- Charms are flowers, so they don't last. A worn flower charm wilts in about a Minecraft day, and a sunflower charm in about two. Taking damage wears them out faster.
- Charms ease the fear, but they don't replace a light. In true darkness the Murk still comes for you.

### Calming items

- Some foods steady your nerves:
  - **Golden Apple**: clears all Dread and keeps it from rising for 2 minutes.
  - **Honey Bottle**: removes 50 Dread and keeps it from rising for 1 minute.
  - **Milk Bucket**: removes 35 Dread.
- Calming items are data-driven. Add your own in a datapack at `data/<namespace>/calming_items/`, for example:

```json
{
  "item": "minecraft:golden_apple",
  "dread": 100,
  "calm_seconds": 120
}
```

### Light detection

- Light counts from blocks, from items you hold, from your Trinkets slots, from dropped items nearby, and from other players' items nearby.
- Held and nearby item lights need line of sight, so a torch behind a wall doesn't save you.
- Light sources are data-driven in `data/<namespace>/valid_lights/`, each with its own brightness and whether water puts it out:

```json
{
  "item": "minecraft:torch",
  "luminance": 14,
  "water_sensitive": true
}
```

- Pair it with **LambDynamicLights** so the light you carry actually lights up the world around you.

### HUD

- By default there is no meter. Dread is shown through the world: the screen edges darken, thin purple veins creep in, the camera shakes, and the screen flashes when the Murk grabs or strikes you.
- Prefer a less obstructing indicator? Turn on the **Dread eye** in the client settings. It's a small eye next to the hotbar that opens as Dread rises.

### Configuration

- Open the settings from **Mod Menu**. The settings screen has a sidebar of pages: General, Dread, Effect, Swipes, Entity, Penalties, Cave Comfort, Light Disruption, Flower Charms, Light Source, and client-only Visuals and Sounds.
- Gameplay settings are saved in `config/murk.json5`. Your own visual and sound settings are saved in `config/murk-client.json5`.
- You can choose which dimensions the Murk reaches, use a biome blacklist or whitelist, turn on underwater light checks, and decide whether Creative players are affected.
- Accessibility: screen shake, flashes, vignette, veins and presence sounds can each be turned down or off.

- **NOTES**:
  - Inspired by mods like *OminousDarkness* and *Grue* but built for Fabric.

Hoping to expand more on this mod with more mechanics

## Dependencies

- **Required**: [Fabric API](https://modrinth.com/mod/fabric-api), [Cloth Config](https://modrinth.com/mod/cloth-config)
- **Recommended**: [Mod Menu](https://modrinth.com/mod/modmenu) (opens the settings screen in game)
- **Optional**:
  - [Trinkets](https://modrinth.com/mod/trinkets-updated): necklace slot for pendants, and light from trinket slots
  - [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights): held and dropped lights visibly light up the world