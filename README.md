# Mooshroom Energy

[![Download on Modrinth](https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/datapack/energy) [![Join Discord](https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/EDyrpjbCv4) [![Star on GitHub](https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/aste2d/mooshroom-energy) [![Support on Ko-fi](https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/aste2d)

![Mooshroom Energy](https://cdn.modrinth.com/data/cached_images/c4d951b7e51c55b1c0ebb1b41009a5a9c874a9e9.jpeg)

Mooshroom Energy adds fried eggs, sandwiches, burgers, snacks and drinks made from vanilla ingredients. Servings can be placed on surfaces, and drinks support potion mixing, ice tiers and heating.

Read in other languages: [简体中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_cn.md) · [繁體中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_tw.md) · [日本語](https://github.com/aste2d/mooshroom-energy/blob/main/README.ja_jp.md)

## Placing food and drinks

Right-click a surface within **2 blocks** to place one serving. In Survival, breaking it returns the item with its name, filling, ice tier and mixed potions preserved. Creative breaking follows vanilla Creative rules.

Aim into the air or farther away to eat or drink instead. Solid foods require missing hunger; drinks can be consumed at full hunger.

## Food

![Food collection](https://raw.githubusercontent.com/aste2d/mooshroom-energy/main/docs/assets/modrinth-kitchen-showcase.png)

- **Fried eggs:** smelt an egg in a furnace. Turtle, Sniffer and Dragon Eggs produce variants with different nutrition and effects. Smelting a Dragon Egg consumes it.
- **Sandwiches:** combine bread with 1–3 identical fried eggs. The egg type and count appear in the tooltip.
- **Burgers:** combine two bread, a fried egg and a filling, using a separate crafting slot for each ingredient. Rare eggs double the filling's effect duration. Dragon Egg Burgers also grant knockback immunity.
- **Snacks:** craft Potato Chips, Pickles, Macarons, Small Cakes and Raccoon Cupcakes. Sunflower Butter and Chocolate Blocks are also edible ingredients.

Pickles and Macarons open a timed window in which further food or drink consumption grants Absorption. A nutritious item that raises actual saturation to 20 points also grants an Absorption bonus; golden-apple burgers grant stronger bonuses.

[Complete recipes, nutrition values and effect durations](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#food).

## Drinks

![Drink collection](https://cdn.modrinth.com/data/cached_images/e2d66b4e62f25bd44f8b7e466c3f0cf467a49be4.jpeg)

| Drink | Behavior |
| --- | --- |
| Mooshroom Energy | Four flavors: Classic, Absolute Zero, Pink and Zero Sugar; each provides a different effect |
| Cocktail | Carries an Energy flavor and can mix potion effects |
| Iced Water | Carries an ice tier and can mix potion effects without changing its name |
| Frappe | Milk-based drink with berry, sunflower, chocolate or blossom flavors |
| Hot Drink | Produced by heating a Frappe in a furnace, smoker or campfire |

Mix up to **8 potions in one crafting recipe** into a Cocktail or Iced Water. Drinkable potions apply to the drinker, splash potions splash at the feet, and lingering potions create a cloud there. Survival tooltips show the number of distinct mixed recipes; Creative tooltips reveal their effects.

Ice, Packed Ice and Blue Ice apply **3, 9 or 27 seconds of Freezing** and extend timed effects by **3%, 9% or 27%**. Iced drinks extinguish fire. Frappes also prevent ignition during their Freezing window, but do not prevent direct fire or lava damage. Hot Drinks remove the ice bonus and grant 180 seconds of protection against freezing damage.

Cocktails, Iced Water, Frappes and Hot Drinks return a Glass Bottle when consumed. Energy cans are consumed without returning a bottle.

[Complete drink recipes and mixing rules](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#drinks).

## Collection advancements

Obtain any food or drink from the mod to unlock the **Mooshroom Energy** collection tab. Hover over milestones to read recipes and obtaining instructions. Collection milestones trigger on inventory pickup; the four Energy flavors can be collected separately.

[Full item catalog](https://github.com/aste2d/mooshroom-energy/blob/main/docs/assets/cafe-display-compact.png).

<details>
<summary>Installation and compatibility</summary>

Version 2.0.0 and later use Fabric. The legacy datapack is no longer maintained; older downloads remain available.

Install the matching mod, Fabric Loader, Fabric API and Polymer versions listed in [COMPATIBILITY.md](https://github.com/aste2d/mooshroom-energy/blob/main/COMPATIBILITY.md). Use Java 21 for 1.21.x and Java 25 for 26.x. Matching vanilla clients can join without a client mod or resource pack. Singleplayer requires a local Fabric installation.

Remove the old Mooshroom Energy datapack when upgrading. Menus, names, tooltips and advancements support English, Simplified Chinese, Traditional Chinese and Japanese.

</details>

<details>
<summary>Technical details and legacy items</summary>

Items use the `aste:` namespace. Operators can run `/aste migrate_mooshroom` to migrate recognized legacy datapack heads in online inventories and Ender Chests. Existing item names, fillings, ice tiers and mixed potions are preserved when supported items update.

The [reference document](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md) retains full recipe tables, effect values, migration behavior and build information. Each adapted source target uses its own Gradle wrapper and matching Java version.

</details>

## Credits

- Original drinks and snacks: [Lyera](https://x.com/LyeraMC).
- Additional player-head references: [Minecraft Heads](https://minecraft-heads.com/) contributors, including `thestexe`, `DorkOrc` and `haiman233`.
- This fan-made Minecraft project is not affiliated with or endorsed by Monster Energy® or McDonald's®. Mooshroom Energy and Big Moosh are fictional in-game names.

## License

**All Rights Reserved**

✅ **You are free to:**

- Add this mod to your modpacks (provided with the **[Modrinth download link](https://modrinth.com/datapack/energy)**).
- Share the official [Modrinth page](https://modrinth.com/datapack/energy) with others.
- Modify the code strictly for **personal use**.

❌ **Without explicit permission, you CANNOT:**

- Reupload this mod or its files anywhere else.
- Use the code, assets, or mechanics in other public projects.
