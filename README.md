# L0K4 Client — Fabric Mod

Client Fabric custom pour Minecraft 26.1 (1.21.5).

## Features

| Feature | Touche | Description |
|---|---|---|
| **HUD Coords** | — | XYZ, chunk, direction, biome affiché en haut à gauche |
| **FPS / Ping** | — | Affiché en haut à droite avec code couleur |
| **Armor Durability** | — | Durabilité de toute l'armure + item en main |
| **Zoom** | `C` | Zoom smooth comme Optifine, réduit la sensibilité souris |
| **Fullbright** | `F7` | Toggle gamma boost max, notification action bar |
| **Keystrokes** | — | Affiche WASD + SPACE + LMB/RMB en bas à droite |

## Setup

### Prérequis
- Java 21+
- Gradle 8+

### Compiler
```bash
./gradlew build
```
Le `.jar` sera dans `build/libs/l0k4client-1.0.0.jar`.

### Installer
Copie le `.jar` dans ton dossier `.minecraft/mods/` avec :
- Fabric Loader ≥ 0.16.0
- Fabric API 0.145.3+26.1 (ou compatible)

## Structure du projet

```
src/main/java/com/l0k4/client/
├── L0k4Client.java              # Entrypoint principal
├── hud/
│   └── HudRenderer.java         # HUD coords + FPS/ping + armure
├── zoom/
│   └── ZoomModule.java          # Zoom (touche C)
├── fullbright/
│   └── FullbrightModule.java    # Fullbright (touche F7)
├── keystrokes/
│   └── KeystrokesModule.java    # Affichage des touches
└── mixin/
    ├── MixinGameRenderer.java   # Intercept FOV pour le zoom
    └── MixinMouseHandler.java   # Réduit sensibilité souris en zoom
```

## Notes

- Le zoom utilise un Mixin sur `GameRenderer` pour modifier le FOV de manière propre.
- Le fullbright sauvegarde le gamma original et le restaure au toggle.
- Les keystrokes lisent directement l'état GLFW, pas besoin de keybindings séparés.
