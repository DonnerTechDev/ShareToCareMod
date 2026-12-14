# Share to Care

Hold **G** to offer the stack in your main hand. Another player can right-click you to take it. An empty main hand receives the stack directly. Otherwise, items go into the inventory and you keep anything that doesn't fit.

Install the matching JAR on the server and each client.

| Minecraft | Minimum NeoForge |
| --- | --- |
| 1.21.1 | 21.1.268 |
| 1.21.11 | 21.11.48 |
| 26.1.2 | 26.1.2.130 |
| 26.3 | 26.3.0.119 |
| 26.4 | 26.4.0.25-beta |

## Toggle mode

Open **Mods → Share to Care → Config** and enable **Toggle Sharing**. Press **G** once to offer and again to cancel. You can also set `toggleSharing = true` in `config/share_to_care-client.toml`.

## Build and test

Use JDK 25 for Gradle and JDK 21 for Minecraft 1.21.x.

**Linux and macOS** — Run `./gradlew build` to test and build all versions. JARs go to `build/libs/`.

**Windows**

Set `STC_JAVA25_HOME` and `STC_JAVA21_HOME` to the JDK directories. If both JDKs share a parent directory, you can instead set `javaRoot` to that directory in `.build.local.properties` at the project root. Git ignores this file.

```powershell
.\build.ps1 -Check
.\build.ps1 -Version 1.21.1
.\build.ps1 -Clean
```

Run `.\build.ps1` without arguments to build all versions. Find the verified JARs in `dist/`.

Inspired by Care to Share by boyonk. Licensed under [GPL-3.0-only](LICENSE).
