# Version compatibility

Release **2.0.0**. Choose exactly one JAR matching the Minecraft version. Do not load several version builds together.

Install Fabric Loader **0.20.1 or later**, the matching Fabric API and Polymer listed below. Server Translations API is bundled in each JAR; do not install a second copy. Multiplayer players can join with a vanilla client; single-player needs these mods in its local Fabric instance. No resource pack is required.

| Minecraft | Java | Fabric API tested | Polymer tested | Unit / server tests |
| --- | --- | --- | --- | --- |
| 1.21.4 | 21 | [0.119.4+1.21.4](https://modrinth.com/mod/fabric-api/version/p96k10UR) | [0.11.8+1.21.4](https://modrinth.com/mod/polymer/version/71wYlThU) | 28 / 12 |
| 1.21.5 | 21 | [0.128.2+1.21.5](https://modrinth.com/mod/fabric-api/version/kKEGlsne) | [0.12.6+1.21.5](https://modrinth.com/mod/polymer/version/dqiMdAQo) | 28 / 13 |
| 1.21.6 | 21 | [0.128.2+1.21.6](https://modrinth.com/mod/fabric-api/version/F5TVHWcE) | [0.13.3+1.21.6](https://modrinth.com/mod/polymer/version/hOQKjcpq) | 28 / 13 |
| 1.21.7 | 21 | [0.129.0+1.21.7](https://modrinth.com/mod/fabric-api/version/JntuF9Ul) | [0.13.7+1.21.8](https://modrinth.com/mod/polymer/version/ccfozNX2) | 28 / 13 |
| 1.21.8 | 21 | [0.136.1+1.21.8](https://modrinth.com/mod/fabric-api/version/g58ofrov) | [0.13.13+1.21.8](https://modrinth.com/mod/polymer/version/Low85MxT) | 28 / 13 |
| 1.21.9 | 21 | [0.134.1+1.21.9](https://modrinth.com/mod/fabric-api/version/vczmWJBj) | [0.14.2+1.21.9](https://modrinth.com/mod/polymer/version/tSaACbbf) | 28 / 13 |
| 1.21.10 | 21 | [0.138.4+1.21.10](https://modrinth.com/mod/fabric-api/version/tV4Gc0Zo) | [0.14.4+1.21.10](https://modrinth.com/mod/polymer/version/1ok02iew) | 28 / 13 |
| 1.21.11 | 21 | [0.141.6+1.21.11](https://modrinth.com/mod/fabric-api/version/6qAuTtLR) | [0.15.2+1.21.11](https://modrinth.com/mod/polymer/version/wugBT1fU) | 28 / 13 |
| 26.1 | 25 | [0.155.3+26.1.2](https://modrinth.com/mod/fabric-api/version/3dM0X6ou) | [0.16.5+26.1.2](https://modrinth.com/mod/polymer/version/tqJUyql2) | 28 / 13 |
| 26.1.1 | 25 | [0.155.3+26.1.2](https://modrinth.com/mod/fabric-api/version/3dM0X6ou) | [0.16.5+26.1.2](https://modrinth.com/mod/polymer/version/tqJUyql2) | 28 / 13 |
| 26.1.2 | 25 | [0.155.3+26.1.2](https://modrinth.com/mod/fabric-api/version/3dM0X6ou) | [0.16.5+26.1.2](https://modrinth.com/mod/polymer/version/tqJUyql2) | 28 / 13 |
| 26.2 | 25 | [0.161.0+26.2](https://modrinth.com/mod/fabric-api/version/ewUK83HI) | [0.17.5+26.2](https://modrinth.com/mod/polymer/version/561YnR5f) | 28 / 13 |
| 26.3 | 25 | [0.166.2+26.3](https://modrinth.com/mod/fabric-api/version/Zns5SSRA) | [0.18.7+26.3](https://modrinth.com/mod/polymer/version/pA7tHJZE) | 28 / 13 |

All 13 exact targets built and passed automated tests on 2026-12-01. The server tests include 12 mod scenarios; 1.21.5 and later also include the vanilla baseline test. Tests cover recipes, nutrition, language resolution and language switching, advancement history, potion delivery, freezing, ignition, effect clearing and placed-food persistence. Automated tests do not replace a manual visual pass on every client version.

Simplified Chinese (`zh_cn`), Traditional Chinese (`zh_tw`), Japanese (`ja_jp`) and English (`en_us`) are selected using each player’s Minecraft language setting. Translated server components cover names, lore, advancements and commands; vanilla ingredient and potion names follow vanilla translation keys. Other languages fall back to English.

Minecraft 1.21.4 has four egg types and 12 Sandwich variants. Blue and brown eggs and their food variants are absent, with no dye substitutes. Minecraft 1.21.5 and later have six egg types and 18 Sandwich variants.

Existing placed food and inventory items upgrade their default text and textures while preserving custom names and recipe data. Downgrading a world from a version containing blue/brown egg items to 1.21.4 is not supported.

Source targets are separate, version-adapted projects. The 1.21.8 target uses Gradle 8.14.3 / Loom 1.11.8; the other targets use Gradle 9.8.2 / Loom 1.17.21. Build each target with its Java version using `gradlew build`. The target preparation helper only creates a baseline and must not overwrite adapted sources.

These are local releases. GitHub and Modrinth publication has not been performed.
