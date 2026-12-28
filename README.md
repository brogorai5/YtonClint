# YTON Client (Fabric, Minecraft 1.21.11)

## Build
Needs JDK 21 and internet access.

    Windows:     gradlew.bat build
    Mac/Linux:   chmod +x gradlew && ./gradlew build

The jar is build/libs/YTON-Client-1.2.0.jar. Put it in .minecraft/mods together with
Fabric Loader and Fabric API. Add Sodium, Lithium, EntityCulling and ViaFabricPlus
(1.21.11 builds) to the same folder for FPS and older servers.

## Controls
Right Shift: mod menu. C: zoom. Left click a card: toggle. Right click: settings.
On a color: click cycles presets, right click toggles chroma.
HUD editor: drag, scroll to scale, right click for background.
