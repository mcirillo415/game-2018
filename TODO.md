# TODO

## More monsters

**Goal: 15 new monsters, for 20 in total, 5 of each type.** That gives each of the 8 areas with tall
grass about 2-3 monsters of its own. There are 5 today, all dogs: 2 Normal, 1 Fire, 1 Water, 1 Ice.

If 15 is too many to start with, make the ones marked **first**: 6 monsters, with something new in 6 areas.

### Do this before adding many

- [ ] Choose wild monsters by area. `EnemyType.random()` picks from every species everywhere, so a
      level 8 bear could appear in the first patch of grass.
- [ ] Give each area a level range. Every species currently appears at one fixed level.
      Raising the level must also raise the stats (+10 HP, +3 ATK, +1 DEF per level).

### Monsters to make

Names, levels and stats are starting suggestions. Stats are HP / ATK / DEF at the listed level.

| Done | Monster | Type | Area | Level | Stats | Role | Moves to build around |
|---|---|---|---|---|---|---|---|
| [ ] | Pebble Mole (**first**) | Normal | Pebble Path | 1 | 85 / 8 / 2 | Tank | Tackle, Shake Off |
| [ ] | Field Sparrow | Normal | Crossroads | 2 | 65 / 11 / 0 | Trickster | Quick Nip, Snarl |
| [ ] | Thorn Boar (**first**) | Normal | Fang Forest | 5 | 105 / 18 / 3 | Bruiser | Savage Bite, Power Bite |
| [ ] | Cinder Mouse (**first**) | Fire | Ember Ridge | 2 | 65 / 12 / 0 | Glass cannon | Ember Nip, Flame Snap |
| [ ] | Ember Beetle | Fire | Ember Ridge | 3 | 85 / 10 / 5 | Tank | Smolder, Flame Snap |
| [ ] | Magma Toad | Fire | Blaze Canyon | 6 | 130 / 16 / 6 | Tank | Smolder, Flame Bite |
| [ ] | Blaze Hawk | Fire | Blaze Canyon | 7 | 95 / 25 / 2 | Glass cannon | Kindle, Inferno |
| [ ] | Puddle Frog (**first**) | Water | Torrent Falls | 3 | 90 / 10 / 2 | Healer | Soothe, Water Snap |
| [ ] | River Otter | Water | Torrent Falls | 4 | 80 / 15 / 2 | Trickster | Splash Nip, Soak |
| [ ] | Shell Crab | Water | Torrent Falls | 5 | 95 / 13 / 8 | Tank | Water Snap, Riptide |
| [ ] | Storm Eel | Water | Glacier Cave | 7 | 105 / 22 / 3 | Glass cannon | Static Howl, Tidal Crash |
| [ ] | Snow Hare (**first**) | Ice | Frostbite Pass | 3 | 70 / 13 / 1 | Trickster | Quick Nip, Frost Nip |
| [ ] | Frost Owl | Ice | Frostbite Pass | 4 | 80 / 13 / 3 | Status | Deep Chill, Frost Bite |
| [ ] | Ice Golem | Ice | Glacier Cave | 8 | 140 / 17 / 9 | Tank | Ice Armor, Ice Fang |
| [ ] | Glacier Bear (**first**) | Ice | Glacier Cave | 8 | 130 / 24 / 5 | Bruiser | Howl, Avalanche |

### What each monster needs

- [ ] A 50x50 PNG in `game-ui/src/main/resources/com/d3games/gameui/characters/enemies/`,
      with a white or transparent background. The game fails to start if the file is missing.
- [ ] An entry in `EnemyType.java`: name, HP, ATK, DEF, level, image path, type.
- [ ] A learnset in `Learnset.java`, under exactly the same name. Without one it only knows Tackle.
      Start with 2 moves at level 1, then add 5-6 more by about level 9, including
      at least one status move and one strong move.
- [ ] A test battle, and a test catch, save and load.

- [ ] An evolution, if it has one: an entry in `Evolution.java` (level, new name, stat gains), a second
      PNG, and an evolved entry in `EnemyType.java`. It keeps its learnset. Aim for about half of the new
      monsters to evolve, somewhere in levels 5-8. Ones that don't should start out stronger.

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

### Evolution art

The evolved dogs use placeholder sprites (recolored, with horns). Replace each PNG in
`characters/enemies/`, keeping the file name:

- [ ] `hellhound.png` (from Angry Dog)
- [ ] `frostWolf.png` (from Ice Dog)
- [ ] `direWolf.png` (from Wild Dog)
- [ ] `tideHound.png` (from Water Dog)
- [ ] `thunderHound.png` (from Static Dog)
- [ ] `staticDog.png` also needs a fix: its background is solid yellow, so it shows as a box in battle

### Later ideas

- [ ] An evolution scene showing the old and new form. For now it is only a message after the battle.
- [ ] One rare monster with a low encounter chance
- [ ] Give the trainers some of the new monsters' looks (they all use the dog sprites now)
- [ ] An Electric type. Static Dog's shock moves count as Normal today.
