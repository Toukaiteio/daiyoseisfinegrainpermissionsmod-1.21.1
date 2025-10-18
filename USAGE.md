# 使用指南 / Usage Guide

## 快速开始 / Quick Start

### 1. 构建模组 / Build the Mod

```bash
# Windows
gradlew.bat build

# Linux/Mac
./gradlew build
```

构建成功后，在 `build/libs/` 目录下找到生成的jar文件。

### 2. 安装 / Installation

1. 将生成的jar文件放入服务端和客户端的 `mods` 文件夹
2. 启动服务器，配置文件会自动生成在 `config/daiyoseisfinegrainpermissionsmod-common.toml`

### 3. 配置示例 / Configuration Examples

#### 基础配置 - 禁用创造模式命令

编辑 `config/daiyoseisfinegrainpermissionsmod-common.toml`:

```toml
[commands]
    disabled_commands = ["gamemode", "creative", "survival", "give"]
    deep_disable_mode = false  # 浅层禁用，允许任务系统调用
```

#### 高级配置 - 命令频率限制

```toml
[commands]
    # 传送命令限制：每60秒最多3次
    # 队伍传送：每120秒最多5次
    # 回家命令：每300秒（5分钟）最多10次
    cooldown_commands = [
        "tp:3:60",
        "tpa:5:120",
        "home:10:300",
        "back:2:30"
    ]
```

#### 权限覆盖配置

允许普通玩家使用某些管理员命令：

```toml
[commands]
    permission_override_commands = ["sethome", "home", "spawn", "back"]
```

### 4. 重载配置 / Reload Configuration

在游戏中执行命令（需要管理员权限）：

```
/daiyoseipermreload
```

或简写：

```
/dpr
```

## 常见场景 / Common Scenarios

### 场景1：整合包服务器

**需求**：禁止玩家直接使用创造模式，但允许任务系统给予奖励

**配置**：
```toml
[commands]
    disabled_commands = ["gamemode", "creative", "survival"]
    deep_disable_mode = false  # 使用浅层禁用
```

### 场景2：生存服务器

**需求**：限制传送命令防止滥用

**配置**：
```toml
[commands]
    # 每分钟最多传送3次
    cooldown_commands = ["tp:3:60", "tpa:3:60", "tpaccept:3:60"]
```

### 场景3：小游戏服务器

**需求**：完全禁用某些破坏游戏平衡的命令

**配置**：
```toml
[commands]
    disabled_commands = ["gamemode", "give", "setblock", "fill"]
    deep_disable_mode = true  # 使用深度禁用
```

## 消息自定义 / Custom Messages

### 中文服务器配置

```toml
[messages]
    prefix = "[大妖精的权限控制]"
    command_disabled = "此命令已被服务器禁用。"
    cooldown_exceeded = "该命令的使用频率超限，当前频率为：{times}次 每 {seconds}秒，请等待 {remaining}秒。"
```

### 英文服务器配置

```toml
[messages]
    prefix = "[Permissions]"
    command_disabled = "This command has been disabled by the server."
    cooldown_exceeded = "Command cooldown exceeded. Limit: {times} times per {seconds} seconds. Wait {remaining} seconds."
```

## 故障排除 / Troubleshooting

### 问题1：配置不生效

**解决方案**：
1. 检查配置文件格式是否正确（TOML格式）
2. 执行 `/dpr` 重载配置
3. 查看服务器日志确认配置是否正确加载

### 问题2：客户端无法连接

**错误消息**："模组版本不匹配"

**解决方案**：
- 确保客户端和服务端安装了相同版本的模组

### 问题3：命令仍然可以执行

**检查项**：
1. 是否使用了浅层禁用模式？（浅层模式不阻止其他模组调用）
2. 命令名称是否正确？（使用小写，不包含斜杠）
3. 是否重载了配置？

## 配置参数说明 / Configuration Parameters

### 命令冷却格式

```
"命令名:最大次数:秒数"
```

示例：
- `"home:3:60"` - home命令每60秒最多执行3次
- `"tpa:5:120"` - tpa命令每120秒最多执行5次

### 占位符说明

消息中可用的占位符：

- `{command}` - 命令名称
- `{times}` - 允许的最大次数
- `{seconds}` - 时间窗口（秒）
- `{remaining}` - 剩余冷却时间（秒）
- `{server_version}` - 服务器模组版本
- `{client_version}` - 客户端模组版本

## 开发调试 / Development & Debugging

### 运行开发环境

```bash
# 运行客户端
gradlew.bat runClient

# 运行服务器
gradlew.bat runServer
```

### 查看日志

配置生效时会在日志中输出：

```
[INFO] Command permissions reloaded:
[INFO]   Disabled commands: [gamemode, give]
[INFO]   Cooldown commands: [home, tpa]
[INFO]   Permission override commands: [sethome]
[INFO]   Deep disable mode: false
```

### 调试模式

在 `run/logs/latest.log` 中查看详细的命令拦截信息。

---

## 技术支持 / Support

如有问题，请查看：
1. 服务器日志文件
2. 配置文件语法
3. NeoForge版本兼容性

For issues, check:
1. Server log files
2. Configuration file syntax
3. NeoForge version compatibility
