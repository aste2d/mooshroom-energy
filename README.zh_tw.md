# Mooshroom Energy

[![Download on Modrinth](https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/datapack/energy) [![Join Discord](https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/EDyrpjbCv4) [![Star on GitHub](https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/aste2d/mooshroom-energy) [![Support on Ko-fi](https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/aste2d)

![Mooshroom Energy](https://cdn.modrinth.com/data/cached_images/c4d951b7e51c55b1c0ebb1b41009a5a9c874a9e9.jpeg)

Mooshroom Energy 使用原版材料製作煎蛋、三明治、漢堡、零食與飲品。食物可以擺放於方塊表面，飲品支援混合藥水、加冰和加熱。

Read in other languages: [English](https://github.com/aste2d/mooshroom-energy/blob/main/README.md) · [简体中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_cn.md) · [日本語](https://github.com/aste2d/mooshroom-energy/blob/main/README.ja_jp.md)

## 擺放食物與飲品

右鍵點擊 **2 格以內**的表面，擺放一份食物。生存模式下打破擺放的食物，會返還原物品，並保留名稱、內餡、冰等級和混合藥水。創造模式的破壞遵循原版規則。

朝空氣或更遠處使用物品則會食用。固體食物需要飢餓值未滿；飲品在吃飽時也能喝。

## 食物

![Food collection](https://raw.githubusercontent.com/aste2d/mooshroom-energy/main/docs/assets/modrinth-kitchen-showcase.png)

- **煎蛋：**在熔爐中烹製蛋。海龜蛋、嗅探獸蛋和龍蛋的產物有不同營養與效果。烹製會消耗龍蛋。
- **三明治：**麵包加 1–3 個相同的煎蛋。蛋的類型和數量顯示於物品提示中。
- **漢堡：**兩個麵包、一個煎蛋和一種內餡，各佔一個合成欄位。稀有蛋使內餡的效果時間加倍；龍蛋漢堡還提供擊退免疫。
- **零食：**可製作洋芋片、醃菜、馬卡龍、小蛋糕和浣熊杯子蛋糕。葵花奶油與巧克力塊也可以食用。

吃下醃菜或馬卡龍後，在限定時間內繼續食用食物或飲品會獲得吸收。營養物品使實際飽和度升到 20 點時，也會獲得吸收獎勵；金蘋果漢堡提供更高等級的獎勵。

[完整配方、營養值與效果時間（英文參考表）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#food)。

## 飲品

![Drink collection](https://cdn.modrinth.com/data/cached_images/e2d66b4e62f25bd44f8b7e466c3f0cf467a49be4.jpeg)

| 飲品 | 功能 |
| --- | --- |
| Mooshroom Energy | 經典、絕對零度、粉色、無糖四種口味，各提供不同效果 |
| 雞尾酒 | 帶有一種能量飲料口味，可混合藥水效果 |
| 冰水 | 保留冰等級，混合藥水後仍稱為冰水 |
| 冰沙 | 牛奶飲品，提供莓果、葵花、巧克力和花瓣口味 |
| 熱飲 | 在熔爐、煙燻爐或營火上加熱冰沙獲得 |

一次合成最多可向雞尾酒或冰水混入 **8 瓶藥水**。普通藥水作用於飲用者；飛濺藥水在腳下飛濺；滯留藥水在腳下產生藥水雲。生存模式提示顯示混合配方的種類數，創造模式還會顯示具體效果。

冰、冰磚和藍冰分別提供 **3、9、27 秒冰凍**，並將限時效果延長 **3%、9%、27%**。冰飲會滅火；冰沙在冰凍期間還可防止再次著火，但不阻擋火焰或熔岩的直接傷害。熱飲移除加冰的時間加成，並提供 180 秒冰凍傷害防護。

雞尾酒、冰水、冰沙和熱飲喝完後返還玻璃瓶；能量飲料罐消耗後不返還瓶子。

[完整飲品配方與混合規則（英文參考表）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#drinks)。

## 收集進度

獲得任意一種本模組的食物或飲品，即可解鎖 **Mooshroom Energy** 收集頁面。游標停留於進度上可查看配方或取得方式。進度在物品進入背包時觸發，四種能量飲料口味可以分次收集。

[完整物品圖鑑](https://github.com/aste2d/mooshroom-energy/blob/main/docs/assets/cafe-display-compact.png)。

<details>
<summary>安裝與相容性</summary>

2.0.0 起使用 Fabric。舊資料包已停止維護，歷史下載仍保留。

按照 [COMPATIBILITY.md](https://github.com/aste2d/mooshroom-energy/blob/main/COMPATIBILITY.md) 安裝相符的模組、Fabric Loader、Fabric API 和 Polymer。1.21.x 使用 Java 21，26.x 使用 Java 25。相同遊戲版本的原版用戶端無須安裝模組或資源包即可加入；單人遊戲需要在本機安裝 Fabric。

升級時移除舊 Mooshroom Energy 資料包。選單、名稱、物品提示和進度支援英文、簡體中文、繁體中文和日文。

</details>

<details>
<summary>技術說明與舊物品</summary>

物品使用 `aste:` 命名空間。OP 可執行 `/aste migrate_mooshroom`，移轉線上玩家背包與終界箱中可識別的舊資料包頭顱物品。支援移轉的物品更新時會保留名稱、內餡、冰等級和混合藥水。

[英文參考文件](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md) 保留完整配方表、效果數值、移轉行為和建置資訊。各版本原始碼使用自己的 Gradle wrapper 和對應 Java 版本。

</details>

## 素材來源

- 原始飲品與零食：[Lyera](https://x.com/LyeraMC)。
- 補充頭顱參考：[Minecraft Heads](https://minecraft-heads.com/) 社群，包括 `thestexe`、`DorkOrc` 和 `haiman233`。
- 本 Minecraft 同人專案與 Monster Energy® 或 McDonald's® 沒有關聯，也未獲得其背書。Mooshroom Energy 和 Big Moosh 為遊戲內虛構名稱。

## License

**All Rights Reserved**

✅ **You are free to:**

- Add this mod to your modpacks (provided with the **[Modrinth download link](https://modrinth.com/datapack/energy)**).
- Share the official [Modrinth page](https://modrinth.com/datapack/energy) with others.
- Modify the code strictly for **personal use**.

❌ **Without explicit permission, you CANNOT:**

- Reupload this mod or its files anywhere else.
- Use the code, assets, or mechanics in other public projects.
