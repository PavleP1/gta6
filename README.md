# RallyCity — GTA-style Java ME open-world game

RallyCity is a lightweight open-world driving and action game for Java ME phones. The current build targets MIDP 2.1 / CLDC 1.1 and is intended for M3G-capable devices such as the Nokia E72.

## Features

- Open-world city with vehicles, pedestrians, traffic, police and missions.
- Driving and on-foot gameplay.
- Local Bluetooth multiplayer with a Host Game / Join Game flow.
- Remote player and vehicle snapshots with interpolation for smoother movement.
- Four camera modes: close chase, wide chase, first-person and distant chase.
- Nokia T9 keypad actions.
- Nearby world-cell streaming and behind-camera rendering culling.
- Police pursuit range increased, with slower police vehicle handling.

## Bluetooth multiplayer

This is a local device-to-device session; it does not use online servers. The host accepts one visitor.

1. Enable Bluetooth on both phones.
2. On the first phone, choose Local Multiplayer → Host Game.
3. On the second phone, choose Local Multiplayer → Join Game.
4. Accept Bluetooth discovery, pairing and connection prompts if the phones show them.
5. Once connected, drive or walk around. Each device should display the other player's car or character.

The phones simulate their own local worlds and exchange player / vehicle state snapshots. Remote movement is interpolated to reduce visible jumps. Actual latency and compatibility depend on each phone's Bluetooth implementation. Bluetooth multiplayer has been compiled in CI but still needs real-device testing; it is not yet claimed to be delay-free.

## Nokia keypad controls

| Key | Action |
| --- | --- |
| Joystick / WASD | Move, steer, accelerate and brake |
| 2 | Refuel / service vehicle at a station |
| 4 | Reload (on foot) |
| 6 | Shoot (on foot) |
| 8 | Toggle music / sound |
| 5 | Open / close map |
| 7 or C | Cycle camera |
| 9 or E | Enter / exit vehicle |
| FIRE / Space | Handbrake |
| P | Pause |

The numeric keys 2, 4, 6 and 8 are action keys, not movement controls.

## World and police optimisation

The world maintains a 3×3 nearby cell cache and builds at most one missing cell per update. Cells behind the camera are hidden from rendering rather than discarded, so nearby cached geometry can be shown again when the player turns. This is intended to reduce frame spikes without causing a full reload on every turn.

Police pursuit range is increased. Police vehicles have reduced speed and slower turning / acceleration so they can pursue over a wider area without being excessively fast.

## Build and installation

GitHub Actions compiles and packages RallyCity.jar and RallyCity.jad. Open the repository's Actions tab, select the latest successful Build RallyCity run, and download the RallyCity artifact. Extract the ZIP and install the JAD or JAR on a compatible phone.

The Java ME and JSR-82 stubs in tools/ are compile-only CI stubs. They do not provide Bluetooth or M3G functionality on a phone. The target device must supply compatible MIDP, M3G and JSR-82 APIs and grant the requested Bluetooth permissions.

## Compatibility and testing notes

- Nokia E72 is the primary target.
- Bluetooth host/visitor operation must be tested on two physical devices.
- Bluetooth discovery, pairing prompts and available JSR-82 support vary by phone firmware.
- Performance and frame pacing vary by device; the streamed world cache is not a guarantee of constant frame rate.
- Report reproducible issues with the phone model, firmware, game mode and steps to reproduce.
