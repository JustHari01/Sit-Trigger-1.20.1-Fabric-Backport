# Sit Trigger (UNOFFICIAL)

Stand on solid ground and type `/trigger sit` to take a seat. Use your dismount key (Left Shift by default) to get up. Players do not need operator permissions.

## How it works

Each rider gets a dedicated invisible armor stand. Sitting next to a friend will not take their seat. Repeating the command while seated leaves your current seat in place. The server removes the stand after dismount or disconnect.

The command skips spectators and players who are airborne, sleeping, riding, in water or in lava.

## Installation

Install on a Fabric 1.20.1 server or in a single-player instance using Java 17, Fabric Loader 0.16.14 or newer and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api). Remote players can use the vanilla trigger command.

Reserve the scoreboard objective `sit` for this mod. Avoid combining it with the original pack or another system using that objective.

## Build

Run `gradle build` with Gradle 8.14.3 and JDK 21. Output targets Java 17.

## Credits

Independent Java backport of [LordGacie's Sit Datapack](https://modrinth.com/datapack/sit-datapack/version/LS6tlmZJ) under MIT. [Source and issues](https://github.com/JustHari01/Sit-Trigger-1.20.1-Fabric-Backport).

AI tools assisted with porting, testing, icon preparation and documentation.