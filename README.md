# Holloway Engine

Runs Age of History 2 mods based on USGW 0.7.2 natively on Apple chips, and prepares the same code for Windows, Android and iOS. Made by Ilúvatar for [The Holloway](https://github.com/eruiluvadar/The-Holloway).

- A normal Mac window that resizes, closes and goes full screen
- libGDX 1.14.2 and LWJGL 3 in place of the old libraries
- Shorter turns and less memory
- Event, war and economy rules for the 1914 scenarios
- Interface sizes that fit phones, tablets and large screens
- `control.py`, an MCP server that lets an agent play without the screen

**No game code is included.** `setup.sh` reads `USGW-072.jar` from your own game folder and adds the engine's changes to a copy.

## Use

You need a Mac with an Apple chip and Java 25 or newer.

```
./setup.sh "/path/to/the game folder"
./run.sh
```

| Script | What it does |
|---|---|
| `setup.sh` | Downloads the libraries, checks them, and prepares the game classes |
| `run.sh` | Plays. `./run.sh test` also opens the local link for `control.py` |
| `build_app.sh` | Makes `The Holloway.app` |
| `phone.sh` | Prepares the code for the Android and iOS builds in The Holloway |

Shortcuts: `N` or Enter ends the turn, Enter confirms an open window, `C` shows your capital, `F` is full screen.

The `rust` folder holds a 3D globe. It builds, but the game uses the flat map and the globe is switched off.

## Licence

GNU General Public License v3, see [LICENSE](LICENSE). The files in `shims` come from libGDX and stay under the Apache License 2.0.
