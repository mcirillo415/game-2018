# PokeClone Project

A Pokemon-inspired adventure game written in Java. Explore a valley of forests, snow and lava, catch
and raise creatures, and beat eight trainers to become the Champion.

## Features

- Themed areas, each with its own wild creatures
- Turn-based battles with Normal, Fire, Water and Ice types
- Combo battles: pick three moves and they merge into one attack, status or guard
- Creatures that level up, learn moves and evolve
- A shop, a storage box, hidden items and villagers with requests
- A map editor

## Running the game

You need Java 11 or newer, and Maven to build it.

```
mvn clean package
java -jar pokemon-clone/pokemon-clone-core/target/pokemon-clone-core-0.0.1-SNAPSHOT.jar
```

That jar holds the whole game, so it can be copied and shared on its own. Saving writes `save.txt` to
the folder the game is started from. Add `--skip-title` to go straight into the game.

## Controls

| Key | Action |
|---|---|
| Arrow keys | Move, and choose in menus |
| Space | Talk, interact, confirm |
| P | Open or close the menu |
| Shift (hold) | Run |
| C | Get on or off the bike, once you have it |
| Left arrow | Go back in menus |

The keys can be changed in `game-ui/src/main/resources/com/d3games/gameui/keybindings.properties`.

## Project layout

| Folder | Contents |
|---|---|
| `game-toolkit` | Reusable menus, input, sound and drawing |
| `game-engine` | Game rules: maps, battles, creatures, saving |
| `game-ui` | The game window, artwork and map editor (`MapEditorMain`) |
| `pokemon-clone` | The game's world, and the program that starts it |

Planned work is in [TODO.md](TODO.md).
