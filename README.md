# Ashen Ruins 2.8 — Soulforge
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
500 HP, 18 armor, three phases with animation rates 1.15x/1.35x/1.55x, damage multipliers 1.02x/1.16x/1.32x, and 20/12/7 tick recovery. Armored crown, gilded layered plate, red cape, shield and modeled three-prong spear; orange/red/blue phase textures. Attacks: slam, rings, directional burst, multi-hit spear combo, targeted eruption, charge, directional guard and counter, transition pulse, thrust chain, shield bash combo, meteor columns, flame tempest and phase-three cataclysm. Includes idle breathing, attack poses, cloak motion and death pose.
## Drop
Sovereign Blade (11 base attack damage including player base); right-click Infernal Dash (5-second cooldown). It propels the player forward and damages and ignites hostile mobs ahead. All rewards are inside the victory chest. No direct items or XP orbs.
## Victory chest
The boss summoned with an Ashen Seal remembers its altar across world saves. On death, with mob loot enabled, a treasure chest appears directly above that altar, even if the boss moved away. It contains 1–2 netherite ingots, 6–12 diamonds, 2–4 ancient debris, 12–24 gold ingots, 2–4 golden apples, 16–32 experience bottles, 4–8 blaze rods and 8–16 gilded blackstone, plus independent 25% enchanted golden apple and 15% four-scrap chances. The chest also includes the Sovereign Blade, Ascendant Totem, 2–4 additional scraps and 22 additional experience bottles. Each ritual boss awards one chest. If the exact center is blocked, the reward uses a clear spot in the arena; a totally obstructed arena cannot award a chest. Newly generated victory chests disappear within half a second once emptied, without dropping a chest item. Previously generated unmarked chests can be removed manually. Command/spawn egg bosses do not have a bound altar and do not generate this chest.
## Custom spear artwork
Upload a transparent square PNG named `sovereign_spear.png` into `custom_textures/` to replace the item artwork automatically at build time. Recommended 64x64, handle bottom-left, tip top-right. The boss model uses a separate texture atlas.
## Optional boss music
See `custom_music/README.md` for a local resource-pack template. No track is bundled. Music plays on clients while a living boss is within 48 blocks, loops and stops after the encounter; it uses the Music slider. Supply a recording you have permission to use.
## Build
Actions > Build Ashen Ruins JAR > Artifacts. Extract the 3.0.1 jar. Local: Java 21, Gradle 8.12.1, Python 3; run python3 tools/generate_textures.py and python3 tools/generate_arena.py, then gradle build. Concept artwork is a visual reference, not the exact in-game model. Version 2.7 has not been playtested.

## Arena generation troubleshooting
Version 2.4.1 sets jigsaw depth to 1 (the template has no child connectors), and reduces random-spread spacing from 32 to 24 chunks, with separation 8. Try in a new world with Generate Structures enabled, or explore new Nether chunks in an existing world. Use `/locate structure ashenruins:cinder_colosseum` in the Nether. In a disposable test world, `/place template ashenruins:cinder_colosseum ~ ~ ~` directly places the 47x18x47 template; this overwrites blocks in its footprint. The arena template includes the central altar but no boss.

## 2.5 changes
Arena starts at Y=5, spacing 64 chunks, separation 24. Arena-bound bosses cannot cross the arena bounds and despawn without loot after 400 game ticks without a living non-spectator player inside. Returning resets the timer. Dashes travel up to 12/16/20 blocks depending on phase; more frequent attacks and lower damage. Command-summoned bosses remain unbound test entities without rewards. New 32px seal and heart icons; custom spear artwork retained.

## Awakening animation
Newly summoned bosses start in an 180-tick (9-second) awakening sequence. They crouch with the spear tilted toward the ground, rise gradually, lift the spear and settle into combat. Smoke, flame particles and a sound cue accompany the pose. The boss cannot move horizontally, attack or take ordinary damage during awakening. The sequence is synchronized and its progress is saved; arena-bound bosses pause it while no players are inside. Existing bosses saved before 2.6 do not replay the intro.

## Last Stand and Soulforged rewards
At 75 HP, an altar-bound Sovereign enters a one-time 15-second Last Stand, returning to the altar and launching twelve waves of non-block-damaging particle projectiles from the combat floor edges. The boss is invulnerable to ordinary damage during the sequence. Generated arenas block normal breaking, placement, explosions, piston movement, tool modification and bucket use. Empty reward chests can be removed. Commands, other mods and some unusual world changes may bypass protection. Manually placed arenas are protected only near a bound boss. Empty arenas restore 1% maximum health each second; a player gets three seconds of grace on entry, and the encounter pauses for three seconds after awakening or return to an empty arena. Soulforged ingots upgrade netherite gear at a smithing table using a Soulforged Upgrade Template. Armor: 24 protection, 4 toughness and 0.15 knockback resistance per piece material, durability multiplier 55. Tools: 3200 durability, speed 12, attack bonus 6. The Ascendant Totem saves its holder from ordinary fatal damage once, restoring full health and granting regeneration II and absorption IV for 30 seconds, resistance II for 10 seconds, and fire resistance for 60 seconds. Old heart and spear remain registered for save compatibility but are no longer awarded or shown in the creative tabs.

## Creative inventory and chest cleanup
All current Ashen Ruins items have a dedicated creative tab. New victory chests are marked persistently and removed when empty, including after chunk reload. Other chests are unaffected.

Last Stand includes cardinal and diagonal curtains followed by rotating radial volleys, with warning particles and omitted lanes for dodging.

## Monochrome Soulforged art
Version 2.7.4 uses the uploaded original Sovereign Blade texture, matching black-and-white armor, tools, ingot and totem art, and two matching worn armor UV layers. Editable overrides live in `custom_textures/soulforged/` and are copied into every build.

## Soulforge progression
Soulforged materials and templates are no longer awarded by the victory chest. Craft the Soulforge from five crying obsidian, two soul soil, a blast furnace and one Nether Star (OIO / SFS / OOO). Craft the first Soulforged Upgrade Template shapelessly using one Netherite Upgrade Smithing Template, one Soulforged Ingot and one Echo Shard. This makes Soulforged equipment accessible after the Wither without requiring a Sovereign victory; the Sovereign Blade and Ascendant Totem remain exclusive boss rewards. Place the forge outside the protected arena. Hold one netherite ingot in the main hand and at least two ghast tears in the offhand, then right-click the Soulforge to produce one Soulforged Ingot. This is a direct crafting interaction, not a separate GUI. Duplicate the template at a crafting table with seven diamonds and one crying obsidian (DTD / DCD / DDD). Upgrade netherite gear at a vanilla smithing table with the custom template and a Soulforged Ingot. The Forge and template are in the Ashen Ruins creative tab.

## Arena safety and anti-circling
Version 2.8.2 adds Repulse, a warned knockback wave for sustained close-range orbiting, with a nine-second cooldown. New colosseums have a 57x57x22 outer shell with an access shaft reaching above the lava sea surrounding the original 47x47 combat area, with a five-block dry buffer and roof. A ladder shaft at the east side of the arena provides an entrance above the usual lava level. Its direction rotates with the structure. Protection applies to the structure footprint. Existing arenas have lava cleared on summoning and periodically during combat. Spawn overrides and server events block ordinary mobs inside natural arenas, and nonpersistent stray mobs are removed during the fight. Named/persistent existing mobs are not deleted. Frontier Bosses is unchanged by this update.

Version 2.8.3 also periodically clears lava near naturally generated arenas while players are inside, even between fights. Existing named or persistent mobs are not removed.

## 2.9 — Nether Empress
Redesigned Ashen Sovereign as a fully armored female Nether ruler: slim articulated silhouette, stepped crested helmet with masked glowing eyes, gold-edged segmented plate, pointed pauldrons, angular shield and long crimson cape (dark blue in phase 3). The original attack pivots, three-pronged spear, arena rules, rewards and combat stats are retained. The geometry and texture atlas are generated from matching cuboid coordinates. The new appearance requires client-side playtesting.

## Mineable access tunnels
The approach corridors allow mining naturally generated Nether rock in restricted cardinal entrance zones, above the lava sea for the new roofed arena. New arenas have a mineable chiseled-nether-brick plug at the upper ladder entrance. Structural blackstone, ladder supports, altar and combat floor remain protected. The new physical corridor only appears in newly generated arenas; previous naturally generated arenas receive the mining exception.

## 2.9.2 — Empress proportions, lava repair and cinematic awakening
The fully armored Empress has a contoured breastplate, reduced shoulder width, veil details, an 82% render scale, and a 1.85 x 3.9 collision box. On ritual summoning she faces the player who activates the altar and turns toward that player throughout the nine-second awakening and three-second grace period. She lifts her head first, rises slowly, then raises her weapon with additional sound and particle cues. Command-spawned bosses face the nearest eligible player. Arena generation is moved to the late decoration step, and lava cleanup discovers the actual altar in loaded chunks every two seconds instead of assuming the center of the structure bounds. Existing arenas are handled without replacing intact builds. New arena generation and cleanup need in-game testing.

## 2.9.3 — Greatsword and defeat sequence
The Empress now carries a long straight-edged greatsword and a tapered royal shield with an ember crest. The arms have wider pivots and a more open resting pose. Her defeat animation lasts nine seconds: stagger, kneel, bow and fade into soulfire, followed by the victory chest. Vanilla sideways death rotation is disabled. The player's Sovereign Blade deals 11 base attack damage instead of 14 and Infernal Dash deals 6 instead of 10 before defenses; its original texture, durability and five-second cooldown are unchanged. Existing custom attribute components on saved swords may retain their former values.

## 3.0 — Articulated Empress
The 18-part hierarchy gives the upper body, elbows, wrists, knees, ankles, sword and shield independent pivots. The nine-second awakening starts in an asymmetric one-knee crouch, lifts the head, slowly stands and raises the sword; the existing three-second grace period follows. A nine-second defeat sequence staggers, kneels and bows before the chest appears. The shield rests at a ninety-degree side angle and turns forward for guard, bash and dash. The dash now hits each player at most once per charge, applies directional knockback, and reduces frontal damage by 75% during the raised shield window. Revised helmet, tapered sword and full-coverage cuirass. Existing blade damage nerf retained. Animation alignment needs in-game testing.

## 3.0.1 — Animation and surface polish
Remove duplicate and overlapping front armor plates; apply small depth separation to remaining coplanar faces. The redesigned fully covering cuirass uses a single prominent raised armor plate. The greatsword uses charcoal metal, pale edges and rune highlights; emissive masks match each phase. Nine-second intros and defeats now use shorter movement beats with pauses, including sword extraction, rise, shield adjustment and salute. Visual alignment and flicker require in-game confirmation.

## 3.0.2 — Unmasked Empress
Visible ash-toned face, glowing eyes, layered dark crimson hair with four animated hair parts, wrist-mounted shield with a grip, and a redesigned tapered greatsword with matching illuminated patterns on both broad faces. Existing combat mechanics and player item texture retained. Visual alignment requires playtesting.

## 3.0.3 — Knight Empress
Restores a closed knight helmet with a rotated angular visor and animated crimson plume. Greatsword rolls 90 degrees; enlarged shield follows the forearm with mounting straps. Soulforged worn armor has increased clearance and an open-face, partially open sleeve monochrome atlas. Existing boss combat and item stats remain unchanged. Concept images are artistic references, not exact in-game renders.

## 3.1 — Royal combat
Royal Combo is a telegraphed shield bash, sweeping greatsword cut and finishing slam. Crescent is a visible travelling flame arc. Soul Crown alternates six warned ground sigils per wave, available in phases 2–3. Existing Last Stand and arena protection remain unchanged. The cape carries a single gold crown-and-diamond motif instead of repeated runes. New moves have corresponding articulated poses. Combat balance requires playtesting.

## 3.1.1 — Soulforged wearable detail
The outer armor atlas leaves the lower four rows and underside of each arm transparent so hands remain visible. The open-faced helmet has a short shaded central nose guard. Royal Combo's shield windup uses the same frontal damage reduction as other guard moves. Item icons and equipment stats are unchanged.

## 3.1.2 — Royal equipment polish
Thinner forearm shield (two-pixel main plate), revised angled full-coverage cuirass and relaxed idle posture. The boss greatsword now uses dark steel, ivory edges and gold rune markings on both broad surfaces. The reward Sovereign Blade sprite matches that design, replacing its older sprite at build time. Other Soulforged item sprites and all combat stats are retained. In-game visual testing remains necessary.

## 3.2.0 — Cinematic combat effects
All attacks emit richer moving particles and distinct vanilla sound cues. Attack particles are batched per boss, tracked client-side and cleared when their attack epoch changes, with short lifetimes and graphics-setting-based budgets. Final death smoke remains a vanilla burst. Both multiplayer client and server require this version. No damage, range, timing or AI changes intended. In-game visual/audio testing is needed.

## 3.3.0 — Molten Ascension
Three complete boss palettes: gilded charcoal/crimson, blazing red/bronze, and soul-blue/silver. Weapon, shield, helmet, plume, and cape follow the phase. Soulforged gear is now displayed as Molten gear, with new volcanic metal textures for all armor, tools, ingot, upgrade template and Molten Forge. Armor and tools retain enchantability 20, vanilla enchantment categories and repair materials, and explicit enchantable tags. Existing registry IDs and recipes are preserved for world compatibility. Sovereign Blade and Ascendant Totem rewards are unchanged. Visual and enchanting playtests are pending.

## 3.3.1 — Netherite texture base and terrain-aware charge
Molten equipment and the upgrade template now reference the game's existing Netherite textures directly; worn armor uses the vanilla Netherite layer. The Molten Forge references the smithing table model. No vanilla texture files are copied into the mod. Existing names, IDs, stats and enchantability are retained. The Sovereign has a 1.25-block step height, allowing low ledges and snow layers to be stepped over using normal Minecraft collision handling; a dash that remains blocked by an actual wall for three real ticks stops instead of pushing indefinitely. Arena containment remains in place. Custom Molten art can be restored by changing the model references and armor layer back to the mod namespace. In-game verification pending.

## 3.3.2 — Diamond texture base
Molten equipment now references the vanilla diamond armor layers and diamond tool/item sprites; Molten Ingot uses the diamond gem sprite. The smithing template and forge retain their vanilla template and smithing table appearances because diamond equivalents do not exist. Molten names, registry IDs, material stats, enchantability and the 3.3.1 step-height fix remain unchanged. Vanilla textures are referenced rather than redistributed.

## 3.3.3 — Recolor-ready vanilla bases
Molten gear still looks exactly like vanilla diamond gear by default. Equipped Molten armor can now use optional `ashenruins:textures/models/armor/molten_recolor_layer_1.png` and `molten_recolor_layer_2.png` resource-pack overrides, independently of vanilla diamond armor. Item model overrides can point to independently editable PNGs. No changes to item IDs, combat, enchantability, recipes or durability. The optional recolor pack can be generated from the player's own Minecraft 1.21.1 JAR.

## 3.3.4 — Molten custom recolors
Installs the user's finished Molten sprites and both worn armor layers. PNG colors are preserved losslessly. Equipment IDs, stats and combat are unchanged.

## 3.3.6 — Sovereign endurance and terrain combat
1000 max HP, empty-arena healing 5% per second, Last Stand at 15% for both ritual and command-spawned Sovereigns, saveable Last Stand center, wider vertical hit detection (up to five blocks) and close vertical slam selection. Existing 500-HP saved bosses migrate proportionally. Molten Forge has a custom burgundy/gold block texture. No change to Molten gear textures or stats. Gameplay testing pending.

## 3.3.7 — Movement and axe update
Sovereign base movement speed increased from 0.26 to 0.29 (+11.5%); dash movement speed increased by 8%, with the same travel limits and warning/recovery animation timing. Existing saved bosses with the old base speed migrate to the new value. The Molten Axe sprite is replaced with the user's exact uploaded PNG. Other textures, 1000 HP, 5% empty-arena healing and Last Stand changes are retained.

## 3.3.8 — Sigil and Totem artwork
Preserves the user's sigil pixels and adds the selected crimson-and-gold Ascendant Totem at 32x32. No gameplay changes from 3.3.7.

## 3.3.9 — Local arena protection
Restricts block protection and lava repair to the 47-block-wide octagonal combat room, 18 blocks tall, rather than the full 57x57x40 structure bounding box. No lava cleanup in access shafts or surrounding terrain; repairs a flooded room edge with blackstone before clearing interior lava. Automatic lava repair requires a real generated structure altar. Existing external terrain damage is not restored automatically. Existing arena size, encounters and custom art remain unchanged.

## 3.4.0 — Molten Forge interface
Right-click the Forge to open its three-input crafting menu. One Netherite Ingot, one Blaze Rod and one Gold Block produce one Molten Scrap. Four scrap craft into one Molten Ingot in a crafting grid. Inputs return to the player when the menu closes. Old hand-based forge recipe removed. Sovereign victory chests have a 35% chance of containing 1–3 Molten Ingots. Existing equipment recipes, textures and boss behavior are retained.

## 3.4.1 — Sovereign containment
Raises the original perimeter walls to the sealed roof in newly generated arenas, retaining lower arched entrances. The boss's maximum foot height is now 6.5 blocks above the altar instead of 11. Final collision-resolved movement is checked as well as requested movement, so automatic stepping cannot bypass the boundary. Existing arenas receive the movement restriction immediately; wall geometry requires newly generated structures. Player movement, forge, rewards and combat stats are unchanged.

## 3.4.2 — Empress's court and mobile combat
Adds up to six passive robed attendants on the terraces of ritual-summoned encounters. They face and cheer for the Empress, do not fight, heal, buff, block movement or drop loot, and vanish when she is gone. Base boss movement 0.27 (previously 0.29), charge speed multiplier 1.04 (previously 1.08). More frequent pursuit, lateral recovery movement and longer reposition windows; attack telegraphs unchanged. Player Sovereign Blade dash reach is 9 blocks (was 6), propulsion 1.55 (was 1.25); damage and cooldown unchanged. Gameplay testing pending.

## 3.4.3 — Health rebalance
Reduces Sovereign maximum health to 750. Existing bosses with 500 or 1000 base HP migrate to 750, preserving the percentage remaining. Phase thresholds, 15% Last Stand threshold and 5% empty-arena healing remain proportional. No other changes.

## 3.4.4 — Imperial audience and trial
Ritual summons begin with the Empress seated on a throne. Accept by using an empty hand on the altar; the four entrances close, three waves emerge, and the Empress leaps to the center for the normal boss fight. Gate blocks are removed after victory or abandonment. Attendants retry missing seats, including on command-spawned bosses. Raised spectator terraces and stricter combat-floor movement bounds. Last Stand orbs are 20% slower with 13 base damage (previously 11); lifetime extended. Original scripted dialogue with British-English Kokoro bf_emma voice generation in CI, eSpeak NG fallback. 750 HP and other previous features retained. Gameplay testing pending.

## 3.4.5 — Armored trial and two-stage soundtrack
Wave 1 and 2 mobs wear full diamond armor; wave 3 wears full netherite armor. Armor does not drop. The client loops optional imperial_trial.ogg during waves and switches to sovereign_theme.ogg when the Empress begins her leap. Neither copyrighted track is bundled in the public build. Trial track reference: https://www.youtube.com/watch?v=7qDgZtiPHNA. Provide authorized local audio files at assets/ashenruins/sounds/music/imperial_trial.ogg and sovereign_theme.ogg via a resource pack or personal build. Missing tracks are skipped. Existing voice lines and 750 HP retained.

## 3.4.6 — Trial armor rebalance
Wave 1 wears iron armor, wave 2 wears diamond chestplate and leggings with iron helmet and boots, and wave 3 wears full diamond armor instead of netherite. Armor drop chances remain zero. No other changes.

## 3.4.7 — Molten Axe artwork fix
Restores the original burgundy and gold 16x16 Molten Axe artwork from the user's custom equipment pack rather than the turquoise axe in the later template ZIP. Item model and stats unchanged.

## 3.4.8 — Imperial court overhaul
Three distinct custom troops (melee guard, ranged pyromancer, healing cleric), waves 5/7/9, up to 32 court attendants with staggered audible praise. Elevated diagonal throne above the floor, animated descending gate rows. Neural Kokoro voice generation pinned to Python 3.11, no robotic fallback. Louder normalized dialogue, music ducks during speeches. All previous boss balance retained. In-game testing pending.

## 3.4.9 — Expanded Imperial Trial
Five waves totaling 55 custom troops (7, 9, 11, 13, 15). Guard/ranged/cleric rosters are 4/2/1, 5/3/1, 6/3/2, 7/4/2, 8/5/2. Armor scaling is capped at the previous third-wave values. Spawn retries preserve partial roster progress rather than skipping missing mobs. New neural voice lines for waves four and five; gates and wave music persist until the last wave is cleared. Old saved leap/combat stages migrate to the new stage indices. 32 court attendants and 750 HP retained. Gameplay testing pending.

## 3.5.0 — Royal guard trial
Three larger waves of 12, 16, 20 troops (48 total), including 34 melee troops. Two new custom entities: Imperial Sentinel with shield shockwave and Imperial Ember Knight with fire burst. Standard guards gain a sweep. Each special has a visible windup, attack pose, sound and recovery. West upper throne faces the entrance ladder; gate passage underneath stays clear. Older five-wave saves migrate safely. Optional wave track remains https://www.youtube.com/watch?v=7qDgZtiPHNA at assets/ashenruins/sounds/music/imperial_trial.ogg; the file itself must be supplied separately. Boss theme continues to use sovereign_theme.ogg. Gameplay testing pending.

## 3.5.1 — Natural Empress voice revision
Switches the Empress dialogue from British Kokoro bf_emma to American Kokoro af_heart, at normal speed, with only loudness normalization and no metallic echo, pitch shifting, or robotic fallback. Court praise retains bm_george. Per-line voice IDs are logged during generation for verification. Dialogue, gameplay, 750 HP, and music ducking remain unchanged. Voice quality still requires listening in game.

## 3.5.2 — Court placement and audio fixes
Detects the actual ladder direction in rotated generated arenas and places the royal balcony directly opposite it. Seats are individually anchored, restricted to four quadrant terraces, and cannot occupy cardinal throne/gate lanes. Legacy unanchored attendants are replaced automatically. Uses af_bella voice with direct per-player dialogue playback, no pitch/echo effects and stronger music ducking. A separate entrance voice preview is included in CI artifacts. If custom music files are absent, wave and boss stages use distinct vanilla Nether and dragon music events; the specific requested YouTube wave song still requires an authorized audio file. 750 HP and three-wave roster unchanged. Gameplay testing pending.
