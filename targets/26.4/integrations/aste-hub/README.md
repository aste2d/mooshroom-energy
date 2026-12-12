# aste 统一进度页

四个作品共用 `aste:root`，图标是普通金胡萝卜，背景为苔藓，署名为 aste。
每个作品只携带自己的 `aste:loaded/<project>` 节点。安装多个作品时只有一个作者页；
移除某个作品并重新加载数据后，其节点会消失。加载节点没有弹窗或聊天广播。

Mooshroom Energy 的新模组已集成，另三个目录是供对应项目打包时合入的资源文件。
这些目录不是独立的数据包，不应单独安装，否则会把接入文件误当成已加载的作品。

| 项目 | 资源目录 |
| --- | --- |
| Apple Enchant | `apple_enchant` |
| Food Balance | `food_balance` |
| Mooshroom Energy | `mooshroom_energy` |
| Miller’s Planet | `millers_planet` |

在模组中合入 `src/main/resources`；在数据包中合入包含 `pack.mcmeta` 的根目录。
已有的 `data/minecraft/tags/function/load.json` 和 `tick.json` 必须合并 `values`，不能覆盖。
可使用源码中的脚本生成新的资源副本，源目录保持不变。

```powershell
python tools/install_hub_overlay.py food_balance --source <数据包目录> --output <新目录>
python tools/install_hub_overlay.py millers_planet --source <src/main/resources> --output <新资源目录>
```

共同的根节点及 `aste:hub/*` 函数必须保持一致。`aste:project/<project>.json` 是加载识别标记，
应随项目一起启用、停用，未来作品也可使用自己的加载节点和同一个根节点。

当新版 Mooshroom Energy 在服务器运行时，也会识别旧版 Apple Enchant、Food Balance 和 Mooshroom Energy
的已加载资源，补上它们的节点。停用数据包后执行 `/reload` 会更新列表。
Miller’s Planet 和上游 Carpet Sky Additions 共用模组 ID；只有明确的 Miller 名称或本目录提供的标记
才会识别为作者作品，不会把原版上游算入。Miller 旧版需要合入此标记并重新打包。

普通玩家可输入 `/trigger aste_home`，在聊天中点击主页，进入 https://www.aste.uk。
安装新版 Mooshroom Energy 后也可直接使用 `/aste` 或 `/aste home`。
原版进度窗口不支持点击描述中的超链接，因此这里使用原版聊天链接。

这些资源使用当前 26.2 的数据格式。它们没有升级其他项目的运行代码或声明其他项目已兼容 26.2。
其他版本发布前需要按各自版本的资源格式构建并验证。

Mooshroom 收集页是另一个根进度 `aste:mooshroom/root`，所有收集条件都使用背包变化事件。
连线用于分类和阅读顺序，不禁止提前收集后面的食物。四款 Energy 按曾经获得累计，不要求同时持有。
