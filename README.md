# Moon Client (Fabric, Minecraft 1.21.1)

Right Shift — ClickGUI. LMB toggle module, RMB open settings, MMB rebind key.
Modules: Sprint (G), Speed (V), Fly (R), Fullbright (B), HUD.

## Build the .jar
Option A (GitHub): push this folder to a new GitHub repo -> Actions tab -> "Build Moon Client" -> download artifact `moonclient-jar`.
Option B (local): JDK 21 + Gradle 8.10+, then `gradle build`. Jar: build/libs/moonclient-1.0.0.jar

## Install
Fabric Loader 0.16+, Fabric API for 1.21.1, put the jar in .minecraft/mods.
