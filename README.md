# SimpleCTF

A small Capture the Flag minigame plugin built for Paper 1.21.10.

## Requirements

- Java 21+
- PaperMC 1.21+

## Build

```bash
./gradlew build
```

The compiled jar will be output to `build/libs/`.

## Installation

1. Drop the jar into your server's `plugins/` folder.
2. Start the server to generate the default config.
3. Set flag locations using `/ctf setflag <red|blue>` before starting a game.

## Quick Start

1. Have players join a team: `/ctf join <red|blue>`
2. Set both flag bases as an admin: `/ctf setflag red` and `/ctf setflag blue`
3. Start the game: `/ctf start`

## Commands

| Command | Description | Permission  |
|---|---|-------------|
| `/ctf join <red\|blue>` | Join a team | None        |
| `/ctf leave` | Leave the game | None        |
| `/ctf score` | View current score | None        |
| `/ctf setflag <red\|blue>` | Set a team's flag base at your location | `ctf.admin` |
| `/ctf start` | Start the game | `ctf.admin` |
| `/ctf stop` | Stop the game | `ctf.admin` |

## Gameplay

The plugin is a basic implementation of a classic CTF minigame. The basic gameplay is as follows:

- **Pickup** - Right-click/damage the enemy flag block to pick it up
- **Drop** - Dying or logging out drops the flag at your location
- **Return** - Walk over your own dropped flag to return it to base
- **Capture** - Carry the enemy flag to your own base to score
- **Win** - First team to reach the score limit wins, or game ends after a set timeout

## Configuration

`config.yml` is generated on first run with the following options:

```yaml
Settings:
  # The number of captures required to win a game
  Score-To-Win: 3
  # The distance in blocks a player must be from their flag base to capture an enemies flag
  Capture-Distance: 3
  # The duration of the game, in minutes
  Game-Duration: 10
  # The waiting period after a game ends, in seconds
  Ending-Duration: 5
  # The title of the score boss bar
  Score-Bar-Title: "<red><red_score> <dark_gray>| <blue><blue_score>"
```

`messages.yml` is generated on first run with the following options:

```yaml
Messages:
  Waiting: "<red>Waiting to start..."
  Flag-Picked-Up: "<green><player> <gold>has picked up <team>'s <gold>flag!"
  Flag-Dropped: "<green><player> <gold>has dropped <team>'s <gold>flag!"
  Flag-Captured: "<green><player> <gold>has captured <team>'s <gold>flag!"
  Flag-Returned: "<green><player> <gold>has returned <team>'s <gold>flag!"
  Game-Timeout: "<red>The game has ran out of time!"
  Game-Forfeit: "<red><team> <gold>has forfeited the game due to having no players!"
  Game-Won: "<red><team> <gold>has won the game!"
  Game-Stopped: "<red>The game has stopped!"
  Game-Started: "<gold>The game has started!"
  Player-Joined: "<green><player> <gold>has joined the <team><gold>."
  Player-Left: "<red><player> <gold>has left the game."
```

Flag base locations are saved automatically when set via `/ctf setflag` and persist across restarts.