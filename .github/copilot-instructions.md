# Game-2018 Copilot Instructions

This is a Pokemon-inspired tile-based game engine built with Java/Maven and Swing. The codebase is organized into distinct modules with clear separation of concerns.

## Architecture Overview

**Module Structure:**
- `game-toolkit`: Game-agnostic pieces reusable in other projects (`com.d3games.toolkit`): `menu` (menu core), `input` (key bindings), `sound` (synthesized effects), `sprite` (animations, white-background removal), `ui` (`Ui` panels, bars, text, menu lists); depends on no other module
- `game-engine`: Core game logic (maps, entities, movement, battles) - no UI dependencies
- `game-ui`: Swing-based rendering (`GameScreen`) and keyboard input handling (`GameController`)
- `pokemon-clone-core`: Application entry point that wires game-engine + game-ui
- `balance-lab`: Development tool, depends on nothing. `BalanceLab` searches for the best `Strategy` in a `Game` and reports `Finding`s. The game must never depend on it
- `pokemon-clone-balance`: Runs balance-lab on this game (`ComboBattleGame` adapts battles, `BalanceMain` is the command line)

**Data Flow:** Main.java → GameGUI (initializes MapCreator/MenuCreator, then adds a GameScreen) → GameManager singleton holds shared state

## Module Responsibilities

### game-engine (Core Logic)
- **Map System**: `GameMap` holds a 2D grid of `Unit` objects (coordinate-based, bounds-checked)
- **Entity Hierarchy**: `Unit` base class; `Player`, `Space`, `Obstacle`, `Door`, `WildGrass`, `NPC` are subclasses
- **Player Movement**: `Player.move(Direction)` validates moves, throws `InvalidMoveException` on collisions
- **Battle System**: `Battle` runs a turn-based exchange between two `Combatant`s (name, HP, attack power, defense); `AttackMenu` offers the active member's 4 assigned moves (`AttackMoveItem`: damage multiplier, recoil, lifesteal, evade chance, or a status move's effect)
- **Battle Triggers**: `GameManager.triggerBattle()`/`isBattlePending()`/`clearPendingBattle()` is a generic pending-battle flag set by `WildGrass.approach()` (chance-based) and `NPC.prompt()` (when `initiatesBattle` is true, the default); `GameController` picks it up after any world-map action
- **Configuration**: `MapCreator` parses world files (see map format below)
- **Menu System**: `MenuCreator` builds hierarchical menus; `Menu`/`MenuItem`/`MenuResult` live in `game-toolkit` (`com.d3games.toolkit.menu`), and the game's own menus and items in `engine.menu`. `MenuItem.trigger()` returns a `MenuResult` (open a menu, show a message, or nothing), which `GameController.handleMenuResult()` acts on

### game-ui (Rendering & Input)
- **GameScreen**: Swing `JPanel` that only paints — the world map, menus, battle screen, and game-over screen. Holds no game state itself; reads everything from `GameController` via getters each `paint()` call
- **GameController**: `KeyAdapter` that owns all game session state (`gameMode`, `activeMenu`, `battle`, `player`, `message`) and processes key presses. Runs an `onChange` callback (`GameScreen::repaint`) after each key press
- **KeyBindings / GameAction**: `KeyBindings` (in `game-toolkit`; the instance is owned by `GameController`) loads `keybindings.properties` from the classpath and resolves a raw key code to a `GameAction` enum value (`MOVE_UP/DOWN/LEFT/RIGHT`, `CONFIRM`, `MENU`, `RUN`, `BIKE`, `BATTLE`); `GameController` branches on the resolved action, never on raw `KeyEvent` codes
- **Camera System**: Player-fixed viewport shows 5x5 tile area around player (not full map)
- **TileArt**: draws each map tile as the room theme's ground plus the tile's style, and fills the area beyond a room's edge
- **Image Resources**: `ImageResources` maps characters to sprites, and `EnemyType` values to battle sprites (`getBattleEnemyImage(EnemyType)`)
- **Rendering**: `paintMapPlayerFixed()`, `paintMenu()`, `paintBattleGraphics()`, `paintBattleMenu()`, `paintGameOver()` handle visual output; layout uses fixed pixel constants (not `getHeight()`-relative math) so content can't overlap or clip, and the frame is `pack()`ed around `GameScreen.getPreferredSize()` rather than a hardcoded outer size

## Critical Patterns

### Singleton Pattern
`GameManager`, `MapCreator`, `MenuCreator` all use static getInstance() with lazy initialization. This means:
- State persists across the app lifetime
- No dependency injection - access via static calls
- **Thread-unsafe** if ever multi-threaded

### Map File Format (world3/)
`manifest.txt` lists the room files. A room's id must be its position in that list, counting from 0, and saves
use the ids, so only ever add rooms at the end. Each line of a room file is comma-separated:

```
m,<mapId>,<width>,<height>[,<theme>]  # Create map; theme sets the ground: grass, forest, snow, ash, sand, beach, hills, city, ice, stone, wood (the last two are indoors)
s,<mapId>,<x>,<y>                     # Add Space (walkable)
o,<mapId>,<x>,<y>                     # Add Obstacle
w,<mapId>,<x>,<y>[,<chance>]          # Add WildGrass; battle chance per step, 1.0 if omitted
t,<mapId>,<x>,<y>,<style>             # Style the tile already placed there: names a PNG in game-ui's tiles/ folder
                                      # ("gate" doors draw themselves open or locked)
d,<mapId>,<x>,<y>,<targetMapId>,<targetX>,<targetY>   # Door to another map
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
```

### Exception Strategy
- `InvalidMoveException`: Thrown by `Player.move()` on collision; `GameController` catches it and just logs (`ex.getError()`), no state change
- `InvalidMapSetupException`: Thrown by `GameMap.add()` when position already occupied

### Testing Conventions
- Use JUnit 4 (@Before, @Test, @Test(expected=...))
- Tests in `game-engine/src/test/` parallel source structure
- `WorldReachabilityTest` walks the shipped world (`world3/`) and fails if a room, pickup, door or character can't be reached
- MapTest/DoorTest verify movement rules and boundary conditions
- Don't test rendering (GameScreen) - complex Swing initialization

## Build & Run

```bash
# Build all modules
mvn clean package

# Run from pokemon-clone-core
java -jar pokemon-clone/pokemon-clone-core/target/pokemon-clone-core-0.0.1-SNAPSHOT.jar
# (Or directly: Main.java loads world3.txt from resources)
```

**Maven Versions:** Java 11 compiler, JUnit 4.13

## Integration Points

1. **GameGUI Constructor**: Calls `MapCreator.getInstance().generateWorld(world)`, `MenuCreator.getInstance().generateMenu()`, `MenuCreator.getInstance().generateBattleMenu()` - these populate the GameManager singleton - then adds a `GameScreen` and `pack()`s the frame
2. **Input Processing**: `GameScreen` constructs a `GameController` and registers it directly as its `KeyListener`; `GameController.keyPressed(KeyEvent)` resolves the key via `KeyBindings`, updates state, and triggers a repaint - there is no separate `handleInput()`/`InputHandler` indirection
3. **GameController State**: Owns `gameMode`, `activeMenu`, `battle`, `player`, `message`; `GameScreen.paint()` reads all of it through getters
4. **Cross-Module References**: pokemon-clone-core → game-ui → game-engine → game-toolkit (unidirectional dependency)

## Common Tasks

**Adding a new entity type**:
- Create class extending `Unit` in game-engine/map/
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

**Fixing movement bugs**:
- Check `Player.move()` logic and `Unit.getMap()` state
- Verify `GameMap.get(x, y)` bounds checking (returns null outside bounds, not exception)
- Test with MapTest/DoorTest patterns

## Game Mode System

**Main modes (managed by GameController):**
- **WORLD_MAP**: Explore the world with arrow keys, CONFIRM to engage NPCs/doors, MENU to open the main menu, BATTLE to start a battle. Also checks for a pending battle (from `WildGrass`/`NPC`) after every action
- **MENU**: Navigate main menu with arrow keys, MOVE_RIGHT to open submenus, CONFIRM to select, MOVE_LEFT to go back, MENU key to return to world
- **BATTLE**: Same navigation as MENU, rendered inline in the battle screen's menu box (header reads "BATTLE" or "SELECT ATTACK" depending on the active submenu). The MENU key returns to the world map; the BATTLE key just reopens the top-level battle menu, it does not exit
- **EVOLUTION**: The evolution scene, shown after a battle; CONFIRM leaves it once the new form is revealed
- **GAME_OVER**: Entered when the player's HP hits 0; CONFIRM heals the player and returns to WORLD_MAP

**Key bindings are configurable**, not hardcoded: `game-ui/src/main/resources/com/d3games/gameui/keybindings.properties` maps `move.up`/`move.down`/`move.left`/`move.right`/`confirm`/`menu`/`run`/`bike`/`battle` to `KeyEvent.VK_*` names. Defaults are UP/DOWN/LEFT/RIGHT/SPACE/P/SHIFT/C/B.

**Move speeds**: `MoveSpeed` (in `game-ui`) sets the milliseconds per tile for walking, running (RUN held) and the bike (BIKE toggles it). The bike is a `KeyRing` entry, `KeyRing.BIKE`, so it is saved with the keys. It is put away where `GameMap.isIndoors()`, and pushing a boulder is always at walking speed

## Known Quirks

- No game loop; repainting triggered by keyboard input only (AWT event-driven)
- Pressing MOVE_LEFT at the root menu (no parent) does nothing (`Menu.back()` returns null) - it does **not** auto-return to WORLD_MAP
- `TextGame2/` is an earlier iteration; it is now an empty directory with nothing left in it
