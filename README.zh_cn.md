# Mooshroom Energy

[![Download on Modrinth](https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/datapack/energy) [![Join Discord](https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/EDyrpjbCv4) [![Star on GitHub](https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/aste2d/mooshroom-energy) [![Support on Ko-fi](https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/aste2d)

![Mooshroom Energy](https://cdn.modrinth.com/data/cached_images/c4d951b7e51c55b1c0ebb1b41009a5a9c874a9e9.jpeg)

Mooshroom Energy 使用原版材料制作煎蛋、三明治、汉堡、零食与饮品。食物可以摆放在方块表面，饮品支持混合药水、加冰和加热。

Read in other languages: [English](https://github.com/aste2d/mooshroom-energy/blob/main/README.md) · [繁體中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_tw.md) · [日本語](https://github.com/aste2d/mooshroom-energy/blob/main/README.ja_jp.md)

## 摆放食物与饮品

右键点击 **2 格以内**的表面，摆放一份食物。生存模式下打破摆放的食物，会返还原物品，并保留名称、夹馅、冰等级和混合药水。创造模式的破坏遵循原版规则。

朝空气或更远处使用物品则会食用。固体食物需要饥饿值未满；饮品在吃饱时也能喝。

## 食物

![Food collection](https://raw.githubusercontent.com/aste2d/mooshroom-energy/main/docs/assets/modrinth-kitchen-showcase.png)

- **煎蛋：**在熔炉中烹制蛋。海龟蛋、嗅探兽蛋和龙蛋的产物有不同营养与效果。烹制会消耗龙蛋。
- **三明治：**面包加 1–3 个相同的煎蛋。蛋的类型和数量显示在物品提示中。
- **汉堡：**两个面包、一个煎蛋和一种夹馅，各占一个合成栏位。稀有蛋使夹馅的效果时长翻倍；龙蛋汉堡还提供击退免疫。
- **零食：**可制作薯片、腌菜、马卡龙、小蛋糕和浣熊纸杯蛋糕。葵花黄油与巧克力块也可以食用。

吃下腌菜或马卡龙后，在限定时间内继续食用食物或饮品会获得伤害吸收。营养物品使实际饱和度升到 20 点时，也会获得伤害吸收奖励；金苹果汉堡提供更高等级的奖励。

[完整配方、营养值与效果时长（英文参考表）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#food)。

## 饮品

![Drink collection](https://cdn.modrinth.com/data/cached_images/e2d66b4e62f25bd44f8b7e466c3f0cf467a49be4.jpeg)

| 饮品 | 功能 |
| --- | --- |
| Mooshroom Energy | 经典、绝对零度、粉色、无糖四种口味，各提供不同效果 |
| 鸡尾酒 | 带有一种能量饮料口味，可混合药水效果 |
| 冰水 | 保留冰等级，混合药水后仍称为冰水 |
| 冰沙 | 牛奶饮品，提供浆果、葵花、巧克力和花瓣口味 |
| 热饮 | 在熔炉、烟熏炉或营火上加热冰沙获得 |

一次合成最多可向鸡尾酒或冰水混入 **8 瓶药水**。普通药水作用于饮用者；喷溅药水在脚下喷溅；滞留药水在脚下产生药水云。生存模式提示显示混合配方的种类数，创造模式还会显示具体效果。

冰、浮冰和蓝冰分别提供 **3、9、27 秒冰冻**，并将限时效果延长 **3%、9%、27%**。冰饮会灭火；冰沙在冰冻期间还可防止再次着火，但不阻挡火焰或熔岩的直接伤害。热饮移除加冰的时长加成，并提供 180 秒冰冻伤害防护。

鸡尾酒、冰水、冰沙和热饮喝完后返还玻璃瓶；能量饮料罐消耗后不返还瓶子。

[完整饮品配方与混合规则（英文参考表）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#drinks)。

## 收集进度

获得任意一种本模组的食物或饮品，即可解锁 **Mooshroom Energy** 收集页面。悬停进度可查看配方或获取方式。进度在物品进入背包时触发，四种能量饮料口味可以分次收集。

[完整物品图鉴](https://github.com/aste2d/mooshroom-energy/blob/main/docs/assets/cafe-display-compact.png)。

<details>
<summary>安装与兼容性</summary>

2.0.0 起使用 Fabric。旧数据包已停止维护，历史下载仍保留。

按照 [COMPATIBILITY.md](https://github.com/aste2d/mooshroom-energy/blob/main/COMPATIBILITY.md) 安装匹配的模组、Fabric Loader、Fabric API 和 Polymer。1.21.x 使用 Java 21，26.x 使用 Java 25。相同游戏版本的原版客户端无需安装模组或资源包即可加入；单人游戏需要在本地安装 Fabric。

升级时移除旧 Mooshroom Energy 数据包。菜单、名称、物品提示和进度支持英文、简体中文、繁体中文和日文。

</details>

<details>
<summary>技术说明与旧物品</summary>

物品使用 `aste:` 命名空间。OP 可运行 `/aste migrate_mooshroom`，迁移在线玩家背包与末影箱中可识别的旧数据包头颅物品。支持迁移的物品更新时会保留名称、夹馅、冰等级和混合药水。

[英文参考文档](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md) 保留完整配方表、效果数值、迁移行为和构建信息。各版本源码使用自己的 Gradle wrapper 和对应 Java 版本。

</details>

## 素材来源

- 原始饮品与零食：[Lyera](https://x.com/LyeraMC)。
- 补充头颅参考：[Minecraft Heads](https://minecraft-heads.com/) 社区，包括 `thestexe`、`DorkOrc` 和 `haiman233`。
- 本 Minecraft 同人项目与 Monster Energy® 或 McDonald's® 没有关联，也未获得其背书。Mooshroom Energy 和 Big Moosh 为游戏内虚构名称。

## License

**All Rights Reserved**

✅ **You are free to:**

- Add this mod to your modpacks (provided with the **[Modrinth download link](https://modrinth.com/datapack/energy)**).
- Share the official [Modrinth page](https://modrinth.com/datapack/energy) with others.
- Modify the code strictly for **personal use**.

❌ **Without explicit permission, you CANNOT:**

- Reupload this mod or its files anywhere else.
- Use the code, assets, or mechanics in other public projects.
