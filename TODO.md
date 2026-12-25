# TODO

## Monsters

There are 20, 5 of each type, and every one evolves. The 5 dogs have finished art. The 15 below are in
the game with **placeholder art**, and so are all 20 evolved forms.

### Placeholder art to replace

Tick a row once both its pictures are done. Draw over the PNG in
`pokemon-clone/pokemon-clone-ui/src/main/resources/com/d3games/gameui/characters/enemies/`, keeping the file name, size (50x50)
and a white or transparent background. Stats are HP / ATK / DEF at the listed level.
The area is where each is first met; most also live on the coast.

| Done | Monster | Type | Area | Level | Stats | Role | Evolves into | Pictures |
|---|---|---|---|---|---|---|---|---|
| [ ] | Pebble Mole | Normal | Pebble Path | 1 | 85 / 8 / 2 | Tank | Boulder Mole (level 5) | `pebbleMole.png`, `boulderMole.png` |
| [ ] | Field Sparrow | Normal | Crossroads | 2 | 65 / 11 / 0 | Trickster | Gale Falcon (level 5) | `fieldSparrow.png`, `galeFalcon.png` |
| [ ] | Thorn Boar | Normal | Fang Forest | 5 | 105 / 18 / 3 | Bruiser | Bramble Tusker (level 8) | `thornBoar.png`, `brambleTusker.png` |
| [ ] | Cinder Mouse | Fire | Ember Ridge | 2 | 65 / 12 / 0 | Glass cannon | Wildfire Rat (level 5) | `cinderMouse.png`, `wildfireRat.png` |
| [ ] | Ember Beetle | Fire | Ember Ridge | 3 | 85 / 10 / 5 | Tank | Furnace Beetle (level 7) | `emberBeetle.png`, `furnaceBeetle.png` |
| [ ] | Magma Toad | Fire | Blaze Canyon | 6 | 130 / 16 / 6 | Tank | Volcano Toad (level 9) | `magmaToad.png`, `volcanoToad.png` |
| [ ] | Blaze Hawk | Fire | Blaze Canyon | 7 | 95 / 25 / 2 | Glass cannon | Solar Hawk (level 9) | `blazeHawk.png`, `solarHawk.png` |
| [ ] | Puddle Frog | Water | Torrent Falls | 3 | 90 / 10 / 2 | Healer | Lagoon Frog (level 7) | `puddleFrog.png`, `lagoonFrog.png` |
| [ ] | River Otter | Water | Torrent Falls | 4 | 80 / 15 / 2 | Trickster | Rapids Otter (level 7) | `riverOtter.png`, `rapidsOtter.png` |
| [ ] | Shell Crab | Water | Torrent Falls | 5 | 95 / 13 / 8 | Tank | Fortress Crab (level 8) | `shellCrab.png`, `fortressCrab.png` |
| [ ] | Storm Eel | Water | Glacier Cave | 7 | 105 / 22 / 3 | Glass cannon | Tempest Eel (level 10) | `stormEel.png`, `tempestEel.png` |
| [ ] | Snow Hare | Ice | Frostbite Pass | 3 | 70 / 13 / 1 | Trickster | Blizzard Hare (level 6) | `snowHare.png`, `blizzardHare.png` |
| [ ] | Frost Owl | Ice | Frostbite Pass | 4 | 80 / 13 / 3 | Status | Aurora Owl (level 7) | `frostOwl.png`, `auroraOwl.png` |
| [ ] | Ice Golem | Ice | Glacier Cave | 8 | 140 / 17 / 9 | Tank | Glacier Golem (level 10) | `iceGolem.png`, `glacierGolem.png` |
| [ ] | Glacier Bear | Ice | Glacier Cave | 8 | 130 / 24 / 5 | Bruiser | Polar Titan (level 10) | `glacierBear.png`, `polarTitan.png` |

### Adding another monster

- A 50x50 PNG in `pokemon-clone/pokemon-clone-ui/src/main/resources/com/d3games/gameui/characters/enemies/`,
  with a white or transparent background. The game fails to start if the file is missing.
- An entry in `EnemyType.java`: name, HP, ATK, DEF, level, image path, type.
- A place in `WildArea.java`, which lists the species and levels for each room with tall grass.
- A learnset in `Learnset.java`, under exactly the same name. Without one it only knows Tackle.
  Start with 2 moves at level 1, then add 5-6 more by about level 9, including
  at least one status move and one strong move.
- A test battle, and a test catch, save and load.
- An evolution, if it has one: an entry in `Evolution.java` (level, new name, stat gains), a second
  PNG, and an evolved entry in `EnemyType.java`. It keeps its learnset. Pick a level above the ones it
  is met at in the valley. On the coast, wild monsters are past that level but still not evolved; a caught one
  evolves the next time it levels up.

### Variety to aim for

- **Shape:** no more dogs for now. Mix birds, bugs, reptiles, fish and heavy beasts. Each one should
  be recognizable from its outline alone, not just a recolor.
- **Type:** 5 of each. Areas should lean toward their own type but include one that doesn't match,
  so a single counter doesn't win every fight.
- **Role:** mix the roles within each type. Two monsters of the same type should need different tactics.
  - Tank: high HP or DEF, low ATK
  - Glass cannon: high ATK, low HP and DEF
  - Bruiser: good HP and ATK, relies on strong moves with recoil
  - Trickster: dodges and weakens you
  - Healer / Status: wins slowly with healing, poison, burn or paralysis
- **Strength:** early monsters should stay useful after leveling, and later ones should be stronger
  without beating them at everything.
- **Moves:** give each monster at least one move the others of its type don't have. Fire, Water and Ice
  have only 6 moves each, so plan on 1-2 new moves per type in `Moves.java`.

### Evolved dog art

The evolved dogs use placeholder sprites (recolored, with horns). Replace each PNG in
`characters/enemies/`, keeping the file name:

- [ ] `hellhound.png` (from Angry Dog)
- [ ] `frostWolf.png` (from Ice Dog)
- [ ] `direWolf.png` (from Wild Dog)
- [ ] `tideHound.png` (from Water Dog)
- [ ] `thunderHound.png` (from Static Dog)

### Coast ideas

The coast uses the 20 existing monsters at levels 9 to 29.

- [ ] New monsters for the coast: condors, sea lions, salmon, banana slugs, something big and hairy in the woods
- [ ] New moves past level 10. Learnsets stop there, but the coast goes on to about level 30
- [ ] Better items for later shops, such as a stronger Potion
- [ ] Sprites for the trainers and city leaders. They all look like a monster for now, and the valley's eight are all dogs
- [ ] A ferry at Sound Shore
- [ ] Let the map editor place signs and bus or train stops. It keeps the ones in the room files, but can't create them.

### Later ideas

- [ ] Remove the B key battle. It is only there for testing.
- [ ] Let the map editor add hidden items and quest villagers. It keeps the ones in the room files, but can't create them.
- [ ] One rare monster with a low encounter chance
- [ ] An Electric type. Static Dog's shock moves count as Normal today.
