# Mooshroom Energy

[![Download on Modrinth](https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/datapack/energy) [![Join Discord](https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/EDyrpjbCv4) [![Star on GitHub](https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/aste2d/mooshroom-energy) [![Support on Ko-fi](https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/aste2d)

![Mooshroom Energy](https://cdn.modrinth.com/data/cached_images/c4d951b7e51c55b1c0ebb1b41009a5a9c874a9e9.jpeg)

Mooshroom Energy は、バニラの素材から作る目玉焼き、サンドイッチ、バーガー、お菓子、飲み物を追加します。食べ物はブロックの上に置くことができ、飲み物はポーションの混合、氷の追加、加熱に対応します。

Read in other languages: [English](https://github.com/aste2d/mooshroom-energy/blob/main/README.md) · [简体中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_cn.md) · [繁體中文](https://github.com/aste2d/mooshroom-energy/blob/main/README.zh_tw.md)

## 食べ物と飲み物を置く

**2 ブロック以内**の面を右クリックすると、1 個を置きます。サバイバルで壊すと、名前、具材、氷の段階、混ぜたポーションを保持したアイテムが戻ります。クリエイティブでの破壊はバニラの規則に従います。

空中や遠くに向けて使用すると、食べたり飲んだりできます。固形の食べ物は満腹時には食べられませんが、飲み物は満腹でも飲めます。

## 食べ物

![Food collection](https://raw.githubusercontent.com/aste2d/mooshroom-energy/main/docs/assets/modrinth-kitchen-showcase.png)

- **目玉焼き：**かまどで卵を焼いて作ります。カメ、スニッファー、ドラゴンの卵では栄養と効果が異なります。ドラゴンの卵も調理時に消費されます。
- **サンドイッチ：**パンと同じ種類の目玉焼き 1–3 個を組み合わせます。卵の種類と数はツールチップに表示されます。
- **バーガー：**パン 2 個、目玉焼き、具材をそれぞれ別のクラフト枠に置きます。希少な卵は具材の効果時間を 2 倍にします。ドラゴンの卵のバーガーはノックバック無効も与えます。
- **お菓子：**ポテトチップス、ピクルス、マカロン、小さなケーキ、アライグマのカップケーキを作れます。ヒマワリバターとチョコレートブロックも食べられる材料です。

ピクルスやマカロンを食べた後、一定時間内にさらに食べ物や飲み物を消費すると衝撃吸収を得ます。栄養のあるアイテムによって実際の隠し満腹度が 20 になった場合も衝撃吸収を得ます。金のリンゴを使ったバーガーでは、より高いレベルになります。

[全レシピ・栄養値・効果時間（英語の資料）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#food)。

## 飲み物

![Drink collection](https://cdn.modrinth.com/data/cached_images/e2d66b4e62f25bd44f8b7e466c3f0cf467a49be4.jpeg)

| 飲み物 | 動作 |
| --- | --- |
| Mooshroom Energy | Classic、Absolute Zero、Pink、Zero Sugar の 4 種類。それぞれ異なる効果を与える |
| カクテル | エナジードリンクのフレーバーを持ち、ポーションを混ぜられる |
| 氷水 | 氷の段階を保持し、ポーションを混ぜても名前は氷水のまま |
| フラッペ | ベリー、ヒマワリ、チョコレート、花びらのミルク飲料 |
| ホットドリンク | フラッペをかまど、燻製器、焚き火で加熱して作る |

カクテルや氷水には、**1 回のクラフトで最大 8 本のポーション**を混ぜられます。通常のポーションは飲んだ本人に作用し、スプラッシュポーションは足元で飛散し、残留ポーションは足元に雲を作ります。サバイバルのツールチップには混ぜたレシピの種類数、クリエイティブでは具体的な効果も表示されます。

氷、氷塊、青氷はそれぞれ **3、9、27 秒の凍結**を与え、時間制の効果を **3%、9%、27%**延長します。冷たい飲み物は火を消します。フラッペは凍結中の再着火も防ぎますが、火や溶岩の直接ダメージは防ぎません。ホットドリンクは氷による時間延長を取り除き、180 秒間、凍結ダメージを防ぎます。

カクテル、氷水、フラッペ、ホットドリンクは飲むとガラス瓶が戻ります。エナジードリンクの缶は消費され、瓶は戻りません。

[全ドリンクレシピと混合規則（英語の資料）](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md#drinks)。

## 収集の進捗

この MOD の食べ物か飲み物を入手すると、**Mooshroom Energy** の収集タブが開きます。進捗にカーソルを合わせると、レシピや入手方法を読めます。アイテムがインベントリに入ると達成され、4 種類のエナジードリンクは別々に集められます。

[全アイテムの図鑑](https://github.com/aste2d/mooshroom-energy/blob/main/docs/assets/cafe-display-compact.png)。

<details>
<summary>導入と互換性</summary>

2.0.0 以降は Fabric を使用します。旧データパックの更新は終了していますが、過去のダウンロードは残っています。

[COMPATIBILITY.md](https://github.com/aste2d/mooshroom-energy/blob/main/COMPATIBILITY.md) に従い、対応する MOD、Fabric Loader、Fabric API、Polymer を導入してください。1.21.x は Java 21、26.x は Java 25 を使用します。同じゲームバージョンのバニラクライアントは、MOD やリソースパックなしで参加できます。シングルプレイではローカルに Fabric が必要です。

更新時には旧 Mooshroom Energy データパックを取り除いてください。メニュー、名前、ツールチップ、進捗は英語、簡体字中国語、繁体字中国語、日本語に対応します。

</details>

<details>
<summary>技術情報と旧アイテム</summary>

アイテムは `aste:` 名前空間を使用します。OP は `/aste migrate_mooshroom` で、オンラインプレイヤーの所持品やエンダーチェスト内にある、認識可能な旧データパックの頭アイテムを移行できます。対応アイテムの更新時には、名前、具材、氷の段階、混ぜたポーションを保持します。

[英語の参考資料](https://github.com/aste2d/mooshroom-energy/blob/main/docs/REFERENCE.md) に全レシピ表、効果の値、移行の動作、ビルド情報を残しています。各バージョンのソースは、それぞれの Gradle wrapper と対応する Java を使用します。

</details>

## クレジット

- 元の飲み物とお菓子：[Lyera](https://x.com/LyeraMC)。
- 追加の頭テクスチャの参考：[Minecraft Heads](https://minecraft-heads.com/) の投稿者。`thestexe`、`DorkOrc`、`haiman233` など。
- この非公式 Minecraft プロジェクトは、Monster Energy® や McDonald's® と関係がなく、両社の公認でもありません。Mooshroom Energy と Big Moosh はゲーム内の架空の名称です。

## License

**All Rights Reserved**

✅ **You are free to:**

- Add this mod to your modpacks (provided with the **[Modrinth download link](https://modrinth.com/datapack/energy)**).
- Share the official [Modrinth page](https://modrinth.com/datapack/energy) with others.
- Modify the code strictly for **personal use**.

❌ **Without explicit permission, you CANNOT:**

- Reupload this mod or its files anywhere else.
- Use the code, assets, or mechanics in other public projects.
