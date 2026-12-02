<p align="center">
  <img src="docs/logo.png" width="180" alt="SOL Carrot Book+">
</p>

<h1 align="center">SOL Carrot Book+ · 美食书+</h1>

<p align="center">
  面向 <strong>Minecraft 1.20.1（Forge）</strong> 的纯客户端食物手册增强模组——未吃食物置顶、按模组清爽分页、点一下直跳 JEI 查做法。
</p>

<p align="center">
  <strong>简体中文</strong> ·
  <a href="README.en.md">English</a> ·
  <a href="https://github.com/PixelMC-Projects/SOLCarrotBookPlus/issues">反馈问题</a> ·
  <a href="LICENSE">MIT</a>
</p>

---

在食物模组丰富的整合包里，原版 **生活调味料：胡萝卜版（SOL: Carrot）** 的食物手册常常有几十上百页，已吃和没吃的食物跨模组混排在一起，想找“还差哪几道菜没吃、怎么合成”翻到手酸。

**SOL Carrot Book+（美食书+）** 把这本手册彻底改造得顺手好用——**纯客户端生效，服务端无需安装，进服即用**。

## 核心特性

| 特性 | 说明 |
| --- | --- |
| **未吃食物优先展示** | 紧接总览页之后优先列出所有还没尝过的食物，已吃过的排在后面，查漏补缺一目了然。 |
| **按模组独立分页** | 每一页只放同一个模组的食物（原版置顶，其余按食物数量排序），页眉直接显示中文模组名与页码，例如 `未食用 · 农夫乐事 (1/3)`。 |
| **一键跳 JEI 查配方并自动回原页** | 左键点击食物（或悬停按 `R`）直跳 JEI 查合成，右键（或按 `U`）查用途；在 JEI 里按 **`ESC`** 返回时自动回到刚才翻到的那一页（未装 JEI 自动静默跳过）。 |
| **顶部书签与顺滑翻页** | 书页顶部新增羊皮纸风格「总览 / 未食用 / 已食用」快速跳转书签；支持鼠标滚轮、方向键或 `A` / `D` 翻页，按住 **`Shift`** 翻页可直接跳到上/下一个模组首页。 |

## 安装与使用

仅需安装到**客户端** `mods/` 目录（Minecraft `1.20.1` · Forge `47+` · 服务端无需安装）。

- **前置模组**：[Spice of Life: Carrot Edition (`solcarrot`)](https://www.curseforge.com/minecraft/mc-mods/spice-of-life-carrot-edition)
- **可选联动**：[Just Enough Items (`jei`)](https://www.curseforge.com/minecraft/mc-mods/jei)（安装后解锁点食物查配方与自动回原页）
- **本地构建**：根目录执行 `gradlew build`，产物位于 `build/libs/`。

---

<p align="center">
  原作者：<a href="https://github.com/PixelMC-Projects">zcpu · PixelMC</a> · 基于 <a href="LICENSE">MIT</a> 协议开源
</p>
