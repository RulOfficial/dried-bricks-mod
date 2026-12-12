# Dried Bricks Mod

A Fabric mod that adds placeable wet bricks that dry gradually in bright light, lose progress in rain, and drop vanilla bricks when broken fully dry.

Vanilla furnace crafting uses bricks, and the furnace, blast furnace, and smoker use BrickFurnace textures and localized names.

## Requirements

- Minecraft 1.21.4
- Fabric Loader
- Fabric API
- Java 21 or later

## Building

On Linux or macOS:

```sh
bash ./gradlew.sh build
```

On Windows:

```bat
gradlew.bat build
```

The built mod is output to `build/libs/`.

## Credits

Furnace textures and localized names are adapted from [BrickFurnace by cech12](https://github.com/cech12/BrickFurnace/tree/1.21.1), branch `1.21.1`.

The original assets are licensed under MIT, and the full license notice is included in `LICENSE-BrickFurnace.txt`.

## License

The mod's original content is licensed under CC BY-NC-SA 4.0.

BrickFurnace textures and localized names remain under MIT, with the full notice in `LICENSE-BrickFurnace.txt`.
