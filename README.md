# PokeClone Project

This repository also holds [Survivors](#survivors), a second game built on the same toolkit.

A Pokemon-inspired adventure game written in Java. Explore a valley of forests, snow and lava, catch
and raise creatures, and beat eight trainers to become the Valley Champion. Then follow Route 5 up a
coast inspired by the American West, through six cities, to the Coast Champion at the top of the Spire.

## Features

- Themed areas, each with its own wild creatures
- Turn-based battles with Normal, Fire, Water and Ice types
- Combo battles: pick three moves and they merge into one attack, status or guard
- Creatures that level up, learn moves and evolve
- Buses and trains between the places you have been to
- Shops, a storage box, hidden items and villagers with requests
- A map editor

## Running the game

You need Java 11 or newer, and Maven to build it.

```
mvn clean package
java -jar pokemon-clone/pokemon-clone-core/target/pokemon-clone-core-0.0.1-SNAPSHOT.jar
```

That jar holds the whole game, so it can be copied and shared on its own. Saving writes `save.txt` to
the folder the game is started from, and Continue on the start menu loads it. Add `--skip-title` to go
straight into the game.

The sound volume and full screen are under Settings, on the start menu and in the game's own menu. They
are kept in `.d3games/pokeclone.properties` in your home folder.

## The world

The valley comes first. Its Champion opens the Outpost's north gate, which leads to Route 5. Each city's
gym leader opens the road north, and the last one, in Rainspire, opens the Spire.

| From south to north | Inspired by | Also there |
|---|---|---|
| Desert Junction | The desert inland of San Diego | |
| **Port Solmar** | San Diego | Solmar Beach |
| Coast Road | The coast highway | |
| **Los Astros** | Los Angeles | Star Hills |
| Grapevine Pass, Condor Gap | The Tejon Pass | |
| Golden Farms | The Central Valley | |
| **Fogbridge**, Golden Span | San Francisco | |
| Redwood Forest, Shastelle, Border Pass | The redwoods, Mount Shasta, the Siskiyous | |
| **Eugrove**, Willow Farms | Eugene and the Willamette Valley | |
| **Roseport** | Portland | River Gorge |
| Evergreen Road, Timberline | Washington's forests | Ashen Peak |
| **Rainspire** | Seattle | Sound Shore, the Spire |

The bus costs 3 Bones a stop. It calls at the valley's town, Desert Junction, and every city, mountain
town and farm along Route 5. The train costs 20 Bones to any city. Both only go to places you have
already been to.

## Controls

| Key | Action |
|---|---|
| Arrow keys | Move, and choose in menus |
| Space | Talk, interact, confirm |
| P | Open or close the menu |
| Shift (hold) | Run |
| C | Get on or off the bike, once you have it |
| Left arrow | Go back in menus |

The keys can be changed in `pokemon-clone/pokemon-clone-ui/src/main/resources/com/d3games/gameui/keybindings.properties`.

## Project layout

| Folder | Contents |
|---|---|
| `game-toolkit` | Reusable game window and loop, menus, input, sound and drawing |
| `pokemon-clone/pokemon-clone-engine` | Game rules: maps, battles, creatures, saving |
| `pokemon-clone/pokemon-clone-ui` | The game window, artwork and map editor (`MapEditorMain`) |
| `survivors` | The Survivors game |
| `balance-lab` | A development tool that finds overpowered strategies in any turn-based game |
| `pokemon-clone/pokemon-clone-core` | The game's world, and the program that starts it |

## Checking the balance

`balance-lab` plays thousands of battles to find the strongest combos and warns about anything
overpowered, too safe or never worth using. It uses the game's real battle rules, and is not part of
the game itself. After building:

```
java -jar pokemon-clone/pokemon-clone-balance/target/pokemon-clone-balance-0.0.1-SNAPSHOT.jar
```

Add `--help` for its options, such as `--monster "Shell Crab"`. To use it with another game, implement
its `Game` and `Match` interfaces; `ComboBattleGame` is the example to follow.

## Survivors

Outlast a horde that keeps growing, and beat the boss that comes at 10 minutes to win. You move; your weapons attack by themselves.
Beaten enemies drop gems. Collect enough to reach a new level, and pick one of three upgrades.
The art is a placeholder.

Each run earns coins: one for every 6 seconds, 20 for each boss beaten and 100 for winning. Spend them on
permanent upgrades from the start menu. Your best time, fastest win, coins and upgrades are kept in
`.d3games/survivors.properties` in your home folder. They are saved when a run ends, so to stop early
without losing the run's coins, pause and choose "End this run" before closing the window.

You start with bolts and can carry four weapons. Pick one again to improve it, up to level 5.

| Weapon | What it does |
|---|---|
| Bolts | Quick shots that stop at the first enemy, until they learn to pierce |
| Spear | A slow throw that goes through everything |
| Fireball | Explodes on the first enemy it hits |
| Sword | Sweeps through enemies on one side, close by |
| Blades | Circle you and cut what they pass |
| Aura | Hurts everything near you |

A boss comes every 2½ minutes, and leaves a chest with a free upgrade. An arrow points to either when it
is out of sight. The horde also drops something useful now and then:

| Pickup | What it does |
|---|---|
| Food | Heals 30. Stays on the ground while you are at full health |
| Magnet | Pulls in every gem |
| Bomb | Beats everything in sight, and takes a tenth of a boss's health |

| Enemy | Appears after | What it does |
|---|---|---|
| Grunt | Start | Walks at you |
| Runner | 0:40 | Weak, but nearly as fast as you |
| Brute | 1:10 | Slow, tough and hits hard. Drops a gem worth 8 |
| Charger | 1:40 | Stops and turns red, then dashes at where you were. Step aside |

```
mvn -pl survivors -am package
java -jar survivors/target/survivors-0.0.1-SNAPSHOT.jar
```

| Key | Action |
|---|---|
| Arrow keys or WASD | Move |
| P or Escape | Pause, or go back in a menu |
| Up and down | Look through a menu |
| Left and right | Change a setting |
| Space or Enter | Choose, or try again |

Add `--stress` for a full horde of 500, a hero who can't die, and a frame rate display. Nothing from such a
run is saved.

Planned work is in [TODO.md](TODO.md).
