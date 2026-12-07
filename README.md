# Ashen Ruins — NeoForge 1.21.1
Original boss mod inspired by Cataclysm's multi-stage battles. No Cataclysm assets or dependency. Java 21, NeoForge 21.1.172 or newer 21.1.x.

## Download
Open Actions > Build Ashen Ruins JAR. Select a successful run and download the artifact ZIP, extract the JAR, and put the JAR in your NeoForge profile's mods folder. Install on both server and clients for multiplayer.

## Local build
Install Java 21, Python 3 and Gradle 8.12.1. Run `python3 tools/generate_textures.py` (Windows: `py -3 tools/generate_textures.py`), then `gradle build`. The output is build/libs/ashen-ruins-neoforge-1.21.1-1.0.0.jar.

## Play
- Summon with `/summon ashenruins:ashen_sovereign` or the spawn egg.
- Craft the Ashen Seal with magma cream in the corners, blaze rods on the edges, and crying obsidian in the center. Use it on crying obsidian in a clear area, not on Peaceful.
- 500 HP, 18 armor, fire immunity, three phases at 65% and 30% health. Slam, expanding flame rings, directional burst, phase transition pulse. Original model, phase textures, animation and glow layer.
- Defeat the boss for a Sovereign Heart, netherite scraps, experience and an advancement. Right-click the heart for 12 seconds of fire resistance and Resistance II, with a 60-second cooldown.
- No automatically generated dungeon is included. This initial build is not gameplay tested. Use a new world first.

Textures are generated from the model's UV layout by the included deterministic script; they are a revised version of the initial source ZIP's artwork.
