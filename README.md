# SOL Carrot Book+ (`solcarrotbookplus`)

面向 **Minecraft 1.20.1（Forge）** 的纯客户端增强模组（服务端无需安装），用于升级 **Spice of Life: Carrot Edition (`solcarrot`)** 食物手册的浏览与查谱体验。

A lightweight **client-only** Forge 1.20.1 companion mod for **Spice of Life: Carrot Edition (`solcarrot`)** that upgrades the Food Book with uneaten-first ordering, per-mod pagination, JEI recipe lookup, and quick navigation.

---

## 核心特性 / Features

- **未食用优先排序 / Uneaten-First Ordering**
  统计与规则页之后优先展示所有尚未品尝的食物，再展示已食用的食物，查找还差哪些食物更加直观。
- **按模组分类独立分页 / Clean Per-Mod Pagination**
  每一页只展示来自同一个模组的食物（不跨模组混排），原版置顶、其余模组按食物数量降序排列；页眉自动读取本地化模组/物品栏名称并显示页码（例如 `未食用 · 农夫乐事 (1/3)`）。
- **一键跳转 JEI 查配方与用途 / Click-to-JEI Integration**
  左键点击书页中的食物（或悬停按 `R`）直接打开 JEI 配方界面，右键点击（或悬停按 `U`）查看用途；在 JEI 界面按 `ESC` 返回时自动恢复到刚才阅读的书页与页码（未安装 JEI 时自动优雅降级）。
- **书签与快捷翻页 / Bookmark Tabs & Fast Navigation**
  书页顶部增加羊皮纸风格「总览 / 未食用 / 已食用」快速跳转书签；支持鼠标滚轮、方向键 / `A` / `D` 翻页；按住 `Shift` 点击翻页键或滚动滚轮可直接跳到上一/下一个模组首页。

---

## 环境要求 / Requirements

- **Minecraft**: `1.20.1`
- **Mod Loader**: Forge `47.3+`
- **必需依赖 / Required**: [Spice of Life: Carrot Edition](https://www.curseforge.com/minecraft/mc-mods/spice-of-life-carrot-edition) `1.15.1+`
- **可选依赖 / Optional**: [Just Enough Items (JEI)](https://www.curseforge.com/minecraft/mc-mods/jei) `15+`
- **安装范围 / Side**: 仅客户端（`clientSideOnly = true`），服务端无需安装。

---

## 本地构建 / Building from Source

本项目编译期需要把 `solcarrot` 与可选的 `jei` 模组 JAR 放入本地 `references/` 目录（该目录已被 `.gitignore` 忽略，不包含在仓库中）：

```bash
# Place solcarrot-1.20.1-*.jar and jei-1.20.1-forge-*.jar into ./references/
./gradlew build
```

构建产物位于 `build/libs/solcarrot-book-plus-forge-1.20.1-<version>.jar`。

---

## 开源协议 / License

本项目采用 [MIT License](LICENSE) 开源。
