# PokeClone Project

A Pokemon-inspired tile game in Java 11, Maven and Swing. README.md describes the game and its world; TODO.md
lists planned work and how to add a monster.

## Build and test

```bash
mvn clean package
java -jar pokemon-clone/pokemon-clone-core/target/pokemon-clone-core-0.0.1-SNAPSHOT.jar --skip-title
```

- JUnit 4.13. Tests sit beside each module's sources
- `WorldReachabilityTest` walks the shipped world and fails if anything can't be reached or the player can get stuck. `WorldTest` checks that every tile style has a picture and every trainer is in place. Run both after editing rooms
- Drawing isn't tested. `GameControllerTest` covers what key presses do
- `pokemon-clone-balance` checks battle balance (see README.md). Use it after changing moves, combos or trainers

## Modules

Dependencies go one way: `pokemon-clone-core` -> `pokemon-clone-ui` -> `pokemon-clone-engine` -> `game-toolkit`.
`game-toolkit` and `balance-lab` are shared and sit at the top level; everything that is only PokeClone's is under `pokemon-clone/`.
Another game gets its own top-level module that depends on `game-toolkit`, never on a `pokemon-clone` module.

- `game-toolkit`: pieces with no knowledge of this game: menus, key bindings and held keys, sound, sprites, `Ui` drawing helpers, `SpriteScaler` for many moving sprites, and `GameCanvas` (the scaled window, with a frame per screen refresh). `FixedTimestep` is for games that need even update steps; this one doesn't use it
  - Start and pause menus: build a `Menu`, run it with a `MenuScreen`, and add a `SettingsMenu` to it. Items can override `adjust()` (left/right changes a value) and `getDescription()`; text after a tab in a label goes to the right edge
  - `Settings` holds what both games let the player set (volume, full screen), and applies and saves each change. `GameWindow` does the full-screen switch
  - `SaveFile` keeps named values in `~/.d3games/<game>.properties`. Tests use `SaveFile.inMemory()`, never the real file
- `pokemon-clone-engine`: the rules: maps, battles, items, saving, and the game's menus. No drawing
- `pokemon-clone-ui`: `GameScreen` only paints; `GameController` handles keys and owns the session (mode, menu, battle, message). Also `TileArt`, `ImageResources`, `EnemyType`, `TrainerType`, `WildArea` and the map editor
- `pokemon-clone-core`: `Main` and the room files
- `survivors`: a separate real-time game, described below
- `balance-lab`: development tool that depends on nothing. `pokemon-clone-balance` runs it on this game. The game must never depend on either

## Survivors

- Build only this game with `mvn -pl survivors -am package`. Run its jar with `--stress` to check the speed with 500 enemies
- `world` package: the rules, with no drawing, keys or sound. `World.update()` runs in even steps (`FixedTimestep`, 60 a second) and reports `WorldEvent`s
- `ui` package: `SurvivorsCanvas` turns keys into a direction, steps the world and draws it. `Art` draws the placeholder pictures in code
- `progress` package: `Profile` keeps records, coins and bought upgrades in the `SaveFile`. `SurvivorsCanvas.finishRun()` records a run once, when it ends
- To add a permanent upgrade, add an entry to `PermanentUpgrade`; the shop (`UpgradeShopMenu`) lists it by itself. It is saved by its enum name, so renaming one loses what players bought. What a run earns is in `World.getCoins()`
- `SpatialGrid` finds nearby enemies. Rebuild it after moving them, and check distances yourself
- Balancing numbers are constants in `World`, `Hero`, `Charger` and `Boss`, each enemy's in `EnemyKind`, each weapon's in its own class, and the other effects in `Upgrade`
- To add an enemy, add an entry to `EnemyKind` and a picture in `Art.enemies()`. For one that does more than walk at the hero, extend `Enemy` (see `Charger`, or `Spitter` for one that acts on the `World`) and create it in `Enemy.create()`
- Enemies act while the list of them is being gone through, so what they start (blasts, shots) is carried out later in `World.update()`. All damage to the hero goes through `World.hurtHero()`
- `EnemyKind`'s `atMost()` limits how many of a kind there can be at once. Use it for anything that shoots
- `World.bringBoss()` brings the bosses, one every `SECONDS_BETWEEN_BOSSES`; the last one beaten wins the run. What they do is in `Boss`
- `Pickup.Kind` lists what can lie on the ground; what each does is in `World.use()`, and its picture in `Art.pickup()`
- An enemy that brings others (`World.surround()`) adds them to `World.arrivals`, as the list of enemies can't change while they move
- To add an upgrade, add an entry to `Upgrade`: name, how often it can be picked, description, amounts for common/rare/epic, what it changes on the `Hero`, and the bonus only legendary ones bring. It is then offered by itself
- The world offers `Choice`s: an `Upgrade` in a `Rarity`. `Rarity` holds how often each turns up and how much damage a weapon gains. Chests skip common
- To add a weapon, extend `Weapon` (or `ProjectileWeapon`) and add an `Upgrade` entry with its legendary trick and a description for each of its 5 levels, which must match the numbers in the class. Multiply damage by `getPower()`, and do the trick when `isLegendary()`. Weapons act through `World`: `forEachEnemyWithin()`, `strike()`, `explode()`, `launch()`, and `show()` for an `Effect` to be drawn
- `World.strike()` is for attacks and can turn out critical. `Enemy.slow()` and `freeze()` handle bosses by themselves
- A `Projectile`'s `maxHits` is how it pierces: 1 stops at the first enemy, `UNLIMITED` goes through everything
- On a new level, `World.isChoosing()` is true and the world stands still until `choose()` is called

## How PokeClone fits together

- `GameManager` is a singleton holding all session state. Tests call `reset()` before and after
- Game code asks the UI for things through `GameManager.triggerBattle()`, `triggerMenu()` and `triggerMessage()`. `GameController` picks them up after a step or an interaction
- `MenuItem.trigger()` returns a `MenuResult`: open a menu, show a message, go back, close, or nothing
- The start menu is made in `GameController.createStartMenu()`. `GameGUI` adds Settings to the main menu, as the engine doesn't know the settings
- `GameScreen` is a `GameCanvas`, which each frame calls `GameController.tick()`, which finishes slides and keeps the player walking while a key is held
- Everything is drawn on a fixed logical canvas that is scaled to the window. The map view is 9x7 tiles, centered on the player
- Blocked moves throw `InvalidMoveException`. A message other than "Invalid Move" is shown to the player
- Branch on `GameAction`, never on raw key codes. Defaults are in `GameAction`, overridden by `keybindings.properties`
- `MoveSpeed` sets walking, running and bike speeds. The bike is a `KeyRing` entry, so it is saved with the keys, and is put away indoors
- Saves refer to rooms by id and creatures by name, so changing either breaks old saves

## Room files (`world3/`)
`manifest.txt` lists the room files. A room's id must be its position in that list, counting from 0, and saves
use the ids, so only ever add rooms at the end. Each line of a room file is comma-separated:

```
m,<mapId>,<width>,<height>[,<theme>]  # Create map; theme sets the ground: grass, forest, snow, ash, sand, beach, hills, city, ice, stone, wood (the last two are indoors)
s,<mapId>,<x>,<y>                     # Add Space (walkable)
o,<mapId>,<x>,<y>                     # Add Obstacle
w,<mapId>,<x>,<y>[,<chance>]          # Add WildGrass; battle chance per step, 1.0 if omitted
t,<mapId>,<x>,<y>,<style>             # Style the tile already placed there: names a PNG in pokemon-clone-ui's tiles/ folder
                                      # ("gate" doors draw themselves open or locked)
d,<mapId>,<x>,<y>,<targetMapId>,<targetX>,<targetY>   # Door to another map. Rooms can be named or numbered.
                                      # Lock it by adding ,KEY,<name> or ,NPC,<room>,<x>,<y>
x,<mapId>,<x>,<y>,<targetMapId>,<targetX>,<targetY>   # Teleporter pad; point two at each other for a two-way link
l,<mapId>,<x>,<y>,<direction>         # Ledge, hopped over only when moving UP/DOWN/LEFT/RIGHT; lands one tile beyond
z,<mapId>,<x>,<y>,<damage>            # Damage tile: HP each member loses per step (never below 1). Styles: thorns, hot_coals
b,<mapId>,<x>,<y>                     # Boulder on the tile already placed there; rolls only onto plain Space, never beside a door
p,<mapId>,<x>,<y>                     # Player starting position
f,<mapId>,<x>,<y>,<kind>,<amount>     # Hide an item on the tile already placed there, found by interacting with it
q,<mapId>,<x>,<y>,<wanted>,<amount>,<rewardKind>,<rewardAmount>,<text>
                                      # Quest villager: wants items (POTION) or to see a creature (Ice Dog)
r,<mapId>,<x>,<y>,<line>,<arriveX>,<arriveY>  # Bus driver or conductor (BUS or TRAIN), and where passengers get off in this room
a,<mapId>,<x>,<y>,<text>              # Writing on the tile already placed there, read out on CONFIRM (signs)
n,<mapId>,<x>,<y>[,<initiatesBattle>] # NPC; trailing bool is optional, defaults to true
i,<mapId>,<x>,<y>,<kind>,<amount>     # Pickup lying on the ground: POTION, POKEBALL, REVIVE, CURRENCY or KEY:<name>
v,<mapId>,<x>,<y>,<text>              # Villager who says something
k,<mapId>,<x>,<y>                     # Shopkeeper
h,<mapId>,<x>,<y>                     # Healer
```

The map editor (`MapEditorMain`) must save every room file unchanged, which `RoomFileRoundTripTest` checks.

## Common Tasks

**Adding a new entity type**:
- Create class extending `Unit` in pokemon-clone-engine's `map` package
- Add a case to `MapCreator.parseLine()`, and to `RoomFileReader`/`RoomFileWriter` so the editor keeps it (e.g., `type == 'x'`)
- Give it a default picture in `TileArt.styleOf()`

**Describing a map object, or giving it an action**:
- Add its tile style (the `t` line's style in the map file) to the table in `WorldObject`; every tile with that style then responds to CONFIRM
- For an action, also pass a `WorldObject.Action`: it receives the tile, does its work, and returns text to show after the description (see `sleep`, used by beds)

**Adding menu items**:
- Edit `MenuCreator.generateMenu()` to call `mainMenu.add("Label", item)`, where `item` is a `MenuItem` (a lambda returning a `MenuResult` works)
- Menu hierarchy is built recursively (Menu.add can take another Menu)

**Adding a new attack move**:
- Any menu item that uses up the player's turn ends with `EnemyTurn.take(battle)`, which plays the enemy's turn and describes it
- Moves live in the `Moves` catalog: weak (<100% power, strong side effect), medium, strong (150%+, recoil) and status (0% power, built with `Move.inflicting()`/`healing()`/`changingStat()`). `Move.getTier()` derives the tier from the power
- Add the move to one or more characters' entries in `Learnset`, with the level it is learned at. Learnsets are keyed by character name, which must match `EnemyType`'s display name (or "Player")
- A `Combatant` keeps every learned move (`getKnownMoves()`) but battles with at most 4 (`getMoves()`); `assignMove(slot, move)` changes them. The player does this from Party > member > Change Moves (`MoveSlotsMenu`, `KnownMovesMenu`)
- Creatures evolve inside `Combatant.levelUp()`, following the `Evolution` table (level, new name, stat gains). Evolved forms share the earlier form's learnset and need their own `EnemyType` entry for a sprite
- Trainers (`TrainerType`) have fixed movesets instead of a learnset
- Stat raises and drops are held by `Battle`, so they end with it
- `ComboAttack` applies `TypeChart` to each hit automatically. Only the player uses combos; enemies still use single moves

**Changing combos**:
- The player's attack is always three picks. `Combo` turns them into hits, effects and a block according to how many are strikes, status moves or `Moves.GUARD` (`Move.getKind()`), and holds all the balancing numbers
- `Battle.combine(moves)` gives the combo at its current strength: using the same three moves again in a row weakens it, and each heal in a battle weakens the next (`getHealingStrength`, enemies too)
- `ComboMenu` collects the picks and `ComboConfirmMenu` shows the result; both are a `ComboPreview`, which `GameScreen` draws

**Changing wild encounters**:
- `WildArea` lists the species and level range for each room, by room name. `Combatant.atLevel()` scales stats without evolving
- Trainers choose moves with `SmartMoveSelector`; wild creatures use `RandomMoveSelector`

**Adding a bus or train stop**:
- Place an `r` line in the room. `TransitNPC.stopsOf()` finds every stop itself, in room order, and `TravelMenu` offers the ones in rooms the player has visited (`GameManager.isVisited()`). Fares are in `TransitLine`

**Adding a trainer**:
- One battling `n` per room, and an entry in `TrainerType` with that room's id. `getVictoryText()` announces a gate the win opened; the gate itself is a door locked with `NPC,<room>,<x>,<y>`. Beating the last trainer (`isFinalTrainerRoom`) ends the game

**After a battle**:
- `Battle.getGrowths()` lists who leveled up (benched members get half experience). `GameController` queues their messages and evolution scenes as follow-ups, shown one per CONFIRM

**Opening a menu from the world map**:
- Call `GameManager.triggerMenu(menu)` from a character's `prompt()` or a `WorldObject` action (see the shop and the storage box)

**Tiles that react to movement**:
- `Player.move()` calls `Unit.approach(direction)`, which returns the tile to end up on or throws `InvalidMoveException`. Override `approach()`, or `approach(Direction)` when the direction matters (see `Ledge`)
- A `Boulder` is a character, not a tile. Boulders go home when the player enters the room, and their positions are saved
