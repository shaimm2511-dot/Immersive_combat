# PHOENIX COMBAT 2.0.0

Standalone Minecraft Forge 1.16.5 martial-arts combat prototype.
No Epic Fight dependency.

## Build
- Minecraft: 1.16.5
- Forge: 36.2.39
- Java: 8
- Gradle: 7.3.3 (GitHub Actions workflow)

Push the project to GitHub and run the included Actions workflow.
The JAR is uploaded as the `phoenix-combat-1.16.5` artifact.

## Default controls
- J: Light combo
- K: Heavy strike
- L: Dodge
- B: Toggle guard

Controls can be changed in Minecraft Options > Controls > Key Binds.

## Animation scope
This version uses eased, procedural third-person player-model poses on the local client.
It does not require Epic Fight. It is not a full skeletal animation engine, does not
yet synchronize custom animation poses to other clients, and does not add custom mob
animations, cinematic finishers, or first-person arm animations.

Build and test in a disposable world first. The project has not been verified by a
successful Forge compile in this environment; use the GitHub Actions result as the
build check.
