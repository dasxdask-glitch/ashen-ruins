# Ashen Ruins 2.1 — Cinder Colosseum
Minecraft Java 1.21.1 / NeoForge 21.1.172+ / Java 21. Original Cataclysm-inspired boss, no dependency.
## Survival
Defeat the dragon and kill the Wither yourself (checked using the player's saved Wither kill statistic). Craft an Ashen Seal:
```
Dragon Breath | Blaze Rod | Dragon Breath
Blaze Rod    | Nether Star | Blaze Rod
Netherite Scrap | Crying Obsidian | Netherite Scrap
```
Find a Cinder Colosseum in newly generated Nether chunks. The structure is 47 × 47 blocks, with blackstone and red Nether brick seating, gilded pillars and a central Sovereign Altar. Right-click that altar with the Ashen Seal; ordinary crying obsidian no longer works. No boss is generated with the structure. Use /locate structure ashenruins:cinder_colosseum to find one if cheats are enabled. The structure may be embedded in Nether terrain, so you may need to dig to an entrance. Creative spawn egg and /summon ashenruins:ashen_sovereign are testing bypasses.
## Boss
500 HP, 18 armor, three phases. Armored crown, gilded layered plate, red cape, shield and modeled three-prong spear; orange/red/blue phase textures. Attacks: slam, rings, directional burst, multi-hit spear combo, targeted eruption, charge, directional guard and counter, transition pulse.
## Drop
Sovereign Spear (12 base attack damage including player base, extended reach); right-click Flame Wave, sprint + right-click Infernal Dash, sneak + right-click Cleave, sneak + aim down + right-click Eruption. Shared cooldown. Attacks target hostile mobs. The heart and scraps still drop.
## Build
Actions > Build Ashen Ruins JAR > Artifacts. Extract the 2.1.0 jar. Local: Java 21, Gradle 8.12.1, Python 3; run python3 tools/generate_textures.py and python3 tools/generate_arena.py, then gradle build. Concept artwork is a visual reference, not the exact in-game model. Version 2.1 has not been playtested.
