# RallyCity 0.2.0 — Bluetooth & gameplay update

## Highlights

- Added local Bluetooth host and visitor gameplay using JSR-82 RFCOMM.
- Added remote player / vehicle state exchange and smoothed remote movement.
- Added Nokia keypad actions: 2 refuel/service, 4 reload, 6 shoot, 8 sound, 5 map, 7 camera and 9 enter/exit vehicle.
- Added four camera modes.
- Added nearby world-cell streaming and behind-camera rendering culling.
- Extended police pursuit range and reduced police vehicle speed and turning response.

## Important testing status

The GitHub Actions build completed successfully and produced the RallyCity JAR/JAD artifact. Bluetooth multiplayer has not yet been verified on two physical phones. Connection reliability, device discovery, latency and frame pacing need real-device testing.

## Build artifact

Download the latest successful RallyCity artifact from the GitHub Actions workflow. The artifact ZIP contains the JAR and JAD.
