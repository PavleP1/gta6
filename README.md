# RallyCity / GTA-style Java ME open-world project

A Java ME game targeting MIDP 2.1, CLDC 1.1 and M3G-capable phones such as the Nokia E72.

## Bluetooth multiplayer

The local multiplayer menu now has **Host Game** and **Join Game**:

1. On the first phone, open **Local Multiplayer → Host Game**.
2. On the second phone, open **Local Multiplayer → Join Game**.
3. Keep Bluetooth enabled and accept the device discovery / pairing prompts.
4. The visitor searches for the RallyCity service and connects to the host.

The session uses JSR-82 Bluetooth RFCOMM and is local only; no internet server is used. The host accepts one visitor. Both devices continue simulating their own world and exchange player / vehicle snapshots at approximately 20 updates per second. Remote movement is interpolated and lightly extrapolated for smoother presentation. Actual latency depends on the phones and their Bluetooth stacks.

Both players can switch between driving and on-foot play. The other device's car or character is rendered in the local scene.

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

The numeric keys 2, 4, 6 and 8 are action keys, not movement keys.

## Camera and world performance

Four camera modes are available: close chase, wide chase, first-person and distant chase. The world keeps a 3×3 nearby cell cache, builds at most one missing cell per update, and hides cells behind the camera without deleting the cached geometry. This lets a turn reveal nearby cached cells rather than forcing a complete rebuild. Police pursuit distance has been increased while police acceleration, turning and top speed have been reduced.

## Build

GitHub Actions builds RallyCity.jar and RallyCity.jad using the repository's compile-only Java ME and JSR-82 API stubs. The stubs are for CI compilation only; the target phone must provide the real MIDP, M3G and JSR-82 APIs.
