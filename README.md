# GTS Rage System (gtsrage)

Giantess Toki and More（GTS）的附属模组：为近战招式加入 **怒气值 → 动态权重** 系统，并提供伤害 / 范围 / 击退倍率覆盖，以及一批 GTS 4.3.0 的玩法调整。

- 运行方式：通过 **Mixin** 在运行时修改 GTS，**不需要改动主模组 jar**，也不替换主模组任何文件。
- 当前版本：**2.0.0**
- 适配：**Minecraft 1.20.1 · Forge 47+ · GTS 4.3.0 Forge 版**

> 本项目是独立制作的附属模组，与 GTS 作者无关；不包含 GTS 的代码或资源文件，运行前需要自行安装 GTS 主模组。

---

## 功能一览

### 1. 怒气系统与动态权重

- 每只野生巨娘独立保存怒气值（0 ~ `maxRage`，默认 100，保存在实体的 Forge 持久化数据中，随存档保存）。
- 怒气获取：
  - 被玩家命中：每次 `+10`，冷却 `10 tick`；
  - 生命比例低于 `50%`：每秒自动回复，越低越快（从 `+1/秒` 线性升到 `0%` 血时的 `+5/秒`）；
  - 每秒自然衰减 `-1`。
- 动态权重：每次选招时，在当前高度档位**已满足条件**的近战招式里，按基础总伤害排名取前 4 档（并列共享排名），满怒时权重最多放大为：

  | 伤害排名 | 满怒权重倍率 | 出招后扣怒气 |
  |---|---|---|
  | 第 1 名 | ×3.0 | 20 |
  | 第 2 名 | ×2.0 | 10 |
  | 第 3 名 | ×1.5 | 0 |
  | 第 4 名 | ×1.25 | 0 |

  倍率随怒气从 1.0 线性增长到上表值。
- HUD：屏幕右下角显示附近最近巨娘的怒气条；默认每 5 tick 同步一次，检测距离 256 格。
- 指令（需要 OP / 权限等级 2）：
  - `/gtsrage get <目标>` — 查看怒气；
  - `/gtsrage set <目标> <数值>` — 设置怒气。

> **注意：** `affectTamed` 默认为 `false`，怒气系统（含 HUD、动态权重、扣怒气，以及下文“倍率覆盖”）只对**野生**巨娘生效。若希望驯服巨娘也生效，请把它改为 `true`。

### 2. 数值与判定倍率

- **伤害**：`globalDamageMultiplier` + `damageOverrides`（每招倍率）。
- **范围**：`globalRangeMultiplier` 同时影响**近战起手距离**与**碰撞箱尺寸**；`rangeOverrides` 仅按招式覆盖碰撞箱尺寸，不改变起手距离。
- **击退**：每招的水平 / 垂直基准值表（`horizontalKnockbackValues`、`verticalKnockbackValues`）+ 全局水平 / 垂直倍率；可选径向击退、多 tick 分段击退（避开原版单轴 3.9 速度截断）、冲击波额外上抛。
- 以上倍率同样受 `affectTamed` 控制（`false` 时驯服巨娘不生效）。

### 3. GTS 4.3.0 玩法调整（旧版移植项）

- **默认权重**：托基 `sweep_kick` 6 → 2、糖果兔 `shockwave` 1 → 3。只影响代码中的默认值；旧存档的 `gts-server.toml` 不会被自动改写。
- **前摇（windup）配置**：`[windup] windupValues` 可按招式配置额外前摇（`S=16` 时的 tick 数，继续按 `bigness(S)` 缩放），设为 `0` 即关闭；只对野生生效。默认值：流萤 `stepping` 4、`kicking` 6、`stomp_barrage` 12、`waist_stab` / `dive_slash` / `rising_slash` 8 等；糖果兔 `shockwave` 8；其余沿用 GTS 4.3.0 官方值。
- **`[tweaks] uncapSize16`**：默认 `true`，取消两处 S=16 上限：
  - 前摇倍率 `AttackArea.bigness(S)` 不再在 S≥16 后封顶，继续增长；
  - 水平击退按完整体型 `S` 计算（不再 `min(S, 16)`）。
  设为 `false` 恢复 GTS 4.3.0 原版。
- **`[tweaks] heavyStepStickChance`**：流萤重踏（`heavy_step`）把合格目标黏到脚底的概率，范围 `0.0 ~ 1.0`，默认 `1.0`（GTS 原版必定黏住）；对所有合格目标（玩家与生物）统一生效。判定每次出招掷一次；失败时只照常造成伤害、不黏人，动作与时长不变。
- **多段压制**：带多段伤害的压制招式每一段命中都会重新施加 / 刷新压制（流萤 `stomp_barrage`、托基 `stomp_squeeze`、糖果兔 `stepping`、驯服流萤 `stepping`）。
- **流萤**：
  - `stomp_barrage` 分段伤害 `3 / 3 / 3 / 1.5 / 1.5 / 1.5 / 1.5`（野生与驯服）；
  - 驯服 `stepping` 增加压制；
  - 驯服 `dive_slash` 伤害 4.0 → 6.0（野生保持 4.0）；
  - `tripping` 落地伤害 3.0 → 6.0，最长坐压 400 → 100 tick；
  - `heavy_step`（重踏）后续 3 段研磨伤害 0.25 → 1.5（合计 4.0 + 1.5 × 3 = 8.5，段数与时点不变）。
- **托基**：`sweep_kick` 不再要求“附近超过 3 个目标”（低处即可），圆柱判定改为 `cylinder(2.5, 2.4)` + `margin(0.6)` + 伤害 4.0；`sitting` 不再附带击倒。
- **糖果兔**：`shockwave` 不再附带压制 / 击倒（冲击波 crawl 60 → 0）。
- **索敌**：
  - 巨娘跟随 / 索敌范围下限 160（`GiantessSize.sight` 结果至少为 160，仍随体型增长至 256）；
  - 巨娘作为索敌者时，竖直搜索窗放开为完整距离；
  - 野生巨娘新增独立玩家索敌：水平 320 格、竖直 ±320 格，不受 `FOLLOW_RANGE` 影响；
  - 无主驯服巨娘同样拥有 320 玩家索敌，并可狩猎铁傀儡、村民、怪物，忽略主人锚点；有主时行为不变。

---

## 环境要求

| 项目 | 要求 |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47+（开发与测试使用 47.4.32） |
| Giantess Toki and More | **4.3.0 Forge 版**（Mixin 注入私有方法，其他版本可能不兼容） |
| GeckoLib | 构建时 classpath 需要，运行由 GTS 自身依赖提供（测试环境 4.8.6） |
| Java | 17（编译目标 `--release 17`） |
| 安装位置 | 客户端与服务端都需要安装 |

## 安装

1. 安装 Minecraft 1.20.1 + Forge 47+ 及 GTS 4.3.0 Forge 版；
2. 将构建好的 `gtsrage-2.0.0-forge-1.20.1.jar` 放入 `mods/`；
3. 启动游戏，首次运行会生成 `config/gtsrage-common.toml`。

## 配置说明

配置文件：`config/gtsrage-common.toml`。以下列出主要段落与默认值，完整注释以生成的配置文件为准。

```toml
[general]
    maxRage = 100.0
    affectTamed = false

[gain_and_decay]
    playerHitGain = 10.0
    hitCooldownTicks = 10
    lowHpThreshold = 0.5
    lowHpGainAtThreshold = 1.0
    lowHpGainAtZero = 5.0
    decayPerSecond = 1.0

[weight_scaling]
    rank1MaxMultiplier = 3.0
    rank2MaxMultiplier = 2.0
    rank3MaxMultiplier = 1.5
    rank4MaxMultiplier = 1.25

[attack_cost]
    rank1RageCost = 20.0
    rank2RageCost = 10.0
    rank3RageCost = 0.0
    rank4RageCost = 0.0

[hud]
    enabled = true
    range = 256.0
    offsetX = 10
    offsetY = 10

[combat_overrides]
    globalDamageMultiplier = 1.0
    globalRangeMultiplier = 1.0
    globalHorizontalKnockbackMultiplier = 1.0
    globalVerticalKnockbackMultiplier = 1.5
    scaleVerticalKnockbackWithSize = false
    radialKnockback = false
    multiTickKnockback = true
    maxKnockbackPerTick = 3.5
    shockwaveKnockbackUp = 0.0
    shockwaveScaleUpWithSize = true
    damageOverrides = []
    rangeOverrides = []
    horizontalKnockbackValues = ["toki:stepping=...", ...]
    verticalKnockbackValues = ["toki:stepping=...", ...]

[damages]
    baseDamages = ["toki:stepping=3.0", ...]

[windup]
    windupValues = ["toki:stepping=9", ...]

[tweaks]
    uncapSize16 = true
    heavyStepStickChance = 1.0
```

### 列表项格式

| 配置键 | 格式 | 含义 |
|---|---|---|
| `damageOverrides` | `definitionId:attackId=倍率` | 每招伤害倍率，未列出的用 `globalDamageMultiplier` |
| `rangeOverrides` | `definitionId:attackId=倍率` | 每招**碰撞箱**倍率（不影响起手距离） |
| `horizontalKnockbackValues` / `verticalKnockbackValues` | `definitionId:attackId=基准值` | 每招水平 / 垂直击退基准；未列出的回退到 `tamed_*` 对应野生定义，再回退到招式自带值 |
| `baseDamages` | `definitionId:attackId=总伤害` | 怒气排名用的“一次完整出招总伤害”（乘体型与倍率之前） |
| `windupValues` | `definitionId:attackId=tick` | 野生形态额外前摇（S=16 时），按 `bigness(S)` 缩放；`0` 为关闭 |

`definitionId` 为 `toki`、`candy`、`ara`、`firefly` 或 `tamed_toki`、`tamed_candy`、`tamed_ara`、`tamed_firefly`；`attackId` 为招式英文 ID（如 `stomp_barrage`、`sweep_kick`、`shockwave`）。

### 列表默认值

- `baseDamages`：按 GTS 4.3.0 的 8 个定义（4 角色 × 野生 / 驯服）共 143 条，按**一次完整出招的总伤害**填写（多段合计、抓取各伤害时点、冲击波核心均计入）；远程、吞食、驯服、跳跃、撞碎等记 `0.0`。
- `horizontalKnockbackValues` / `verticalKnockbackValues`：各 47 条，覆盖全部有近战命中的招式。
- `windupValues`：32 条，覆盖 GTS 4.3.0 所有带 `windup` 的招式。

各列表的详细默认值见 `src/main/java/com/aimc/gtsrage/config/RageConfig.java`。

---

## 从源码构建

项目使用一个 PowerShell 脚本 + JDK `javac` / `jar` 直接编译（不依赖 Gradle）。脚本默认读取当前用户桌面实例下的 Forge / Minecraft 库与 mods：

```powershell
.\build.ps1
# 或指定输出路径 / 路径参数
.\build.ps1 -OutJar "E:\AI_MC\gtsrage-2.0.0-forge-1.20.1.jar"
.\build.ps1 -JdkDir "C:\path\to\jdk17\bin" -McDir "C:\path\to\.minecraft" -ForgeVersionDir "1.20.1-Forge_47.4.32"
```

参数：

| 参数 | 默认值 | 说明 |
|---|---|---|
| `-OutJar` | `build\gtsrage-2.0.0-forge-1.20.1.jar` | 输出 jar 路径 |
| `-JdkDir` | `$env:USERPROFILE/AppData/Roaming/.minecraft/runtime/java/zulu-openjdk-17/windows-x64/zulu-openjdk-17/bin` | JDK 17 的 `bin` 目录 |
| `-McDir` | `$env:USERPROFILE/Desktop/.minecraft` | Minecraft 目录（含 `libraries` 与 `versions`） |
| `-ForgeVersionDir` | `1.20.1-Forge_47.4.32` | 版本隔离目录名 |

构建前需要把以下文件放到 `McDir\versions\<ForgeVersionDir>\mods\`：

- `Giantess-Toki-and-More-4.3.0-forge-1.20.1.jar`
- `geckolib-forge-1.20.1-4.8.6.jar`

其余编译依赖（Forge、Minecraft SRG、Mixin 0.8.5、EventBus、Netty 等）由脚本自动从 `McDir\libraries` 解析。

## 目录结构

```
src/main/java/com/aimc/gtsrage/
├── GtsRageMod.java              # 模组入口：注册配置、事件、网络、指令
├── config/RageConfig.java       # 配置定义、默认表与读取方法
├── rage/                        # 怒气管理、击退管理
├── event/RageEvents.java        # 受击 / tick / HUD 同步事件
├── command/RageCommand.java     # /gtsrage get|set
├── network/                     # HUD 同步包、击退分段包
├── client/                      # HUD 渲染与客户端击退处理
├── tweaks/                      # 旧版移植项：招式对象改写、PlayerHuntGoal、无主索敌
└── mixin/                       # 对 GTS 与 Minecraft 的运行时注入
```

## 兼容性与注意事项

- **版本耦合**：通过 Mixin 注入 GTS 的私有 / 内部方法，仅保证与 GTS **4.3.0 Forge** 兼容。GTS 更新后可能无法启动或行为错位，需要重新适配。
- **旧世界权重**：代码中的默认权重调整（`sweep_kick` 2、`shockwave` 3）只影响新建配置；已有 `gts-server.toml` 不会自动改写。
- **旧实体索敌**：4.3 的 `FOLLOW_RANGE` 会随体型动态重算（`GiantessSize.sight`），本附属将其下限提到 160；玩家索敌的 320 格独立于 `FOLLOW_RANGE`。
- **多个附属并存**：不要与其他注入相同 GTS 方法的附属同时使用，可能冲突。
- **`gtsrage-common.toml` 的列表配置**：修改后需要重载 / 重启生效；列表中格式不合法的条目会被忽略。

## 许可与致谢

- 本附属模组以 **GNU General Public License v3.0（GPL-3.0-only）** 发布，见 [LICENSE](LICENSE)。完整源码随本仓库提供；重新分发编译产物时请同时提供本仓库（或源码包）与许可声明，衍生作品亦须以 GPLv3 发布。
- Giantess Toki and More（GTS）版权归其原作者所有（GPLv3）；本项目不包含 GTS 的代码与资源，仅在运行时通过 Mixin 修改其行为。
- 感谢 GTS 作者与社区。
