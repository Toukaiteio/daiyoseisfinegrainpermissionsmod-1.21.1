# 大妖精的细粒度权限控制模组 / Daiyosei's Fine-Grain Permissions Mod

一个用于Minecraft NeoForge 1.21.1的服务端权限控制模组，提供细粒度的命令权限管理功能。

A server-side permission control mod for Minecraft NeoForge 1.21.1, providing fine-grained command permission management.

## 主要功能 / Main Features

### 1. 命令禁用 / Command Disabling
- **浅层禁用**（默认）：仅禁止玩家通过聊天栏输入的命令
- **深度禁用**：完全禁用命令执行

- **Shallow Disable** (default): Only prevent chat input commands
- **Deep Disable**: Completely disable command execution

### 2. 命令频率限制 / Command Cooldown
- 限制命令在指定时间窗口内的使用次数
- 可配置每个命令的限制规则
- 自动追踪并清理玩家的使用记录

- Limit command usage within specified time window
- Configurable limits per command
- Automatic tracking and cleanup of player usage

### 3. 权限覆盖 / Permission Override
- 允许非管理员执行特定命令
- 灵活的权限控制

- Allow non-admin to execute specific commands
- Flexible permission control

### 4. 配置热重载 / Hot Reload
- 使用命令即时重载配置，无需重启服务器
- 支持的命令：`/daiyoseipermreload` 或 `/dpr`

- Reload configuration instantly without server restart
- Commands: `/daiyoseipermreload` or `/dpr`

### 5. 客户端同步 / Client-Server Sync
- 验证客户端模组版本
- 自动同步配置到客户端

- Verify client mod version
- Auto-sync configuration to clients

## 配置文件 / Configuration

配置文件位置 / Config location: `config/daiyoseisfinegrainpermissionsmod-common.toml`

### 消息配置 / Message Configuration

```toml
[messages]
    # 消息前缀
    prefix = "[大妖精的权限控制]"

    # 命令被禁用时的提示
    command_disabled = "此命令已被服务器禁用。"

    # 频率超限提示
    cooldown_exceeded = "该命令的使用频率超限，当前频率为：{times}次 每 {seconds}秒，请等待 {remaining}秒。"

    # 重载成功/失败消息
    reload_success = "配置已成功重载！"
    reload_failed = "配置重载失败，请检查配置文件！"
```

### 命令权限配置 / Command Permission Configuration

```toml
[commands]
    # 禁用的命令列表
    # List of disabled commands
    disabled_commands = ["gamemode", "give"]

    # 冷却限制的命令列表
    # Format: "command_name:max_times:seconds"
    # Example: "home:3:60" means home command can be used 3 times per 60 seconds
    cooldown_commands = ["home:3:60", "tpa:5:120"]

    # 允许非管理员执行的命令
    # Commands that non-admins can execute
    permission_override_commands = ["sethome", "home"]

    # 深度禁用模式
    # true = 完全禁用命令
    # false = 仅禁止聊天栏输入（默认）
    deep_disable_mode = false
```

## 配置示例 / Configuration Examples

### 示例 1: 禁用创造模式命令
```toml
[commands]
disabled_commands = ["gamemode", "creative", "survival"]
deep_disable_mode = true
```

### 示例 2: 限制传送命令频率
```toml
[commands]
# 传送命令每60秒最多使用3次
cooldown_commands = ["tp:3:60", "tpa:5:120", "home:10:300"]
```

### 示例 3: 允许玩家使用特定命令
```toml
[commands]
# 允许所有玩家使用这些命令（即使需要管理员权限）
permission_override_commands = ["sethome", "home", "spawn"]
```

## 命令 / Commands

### `/daiyoseipermreload` 或 `/dpr`
- 权限等级：2（管理员）
- 功能：热重载配置文件
- 说明：重载配置后会清空所有玩家的冷却记录

- Permission level: 2 (Operator)
- Function: Hot reload configuration
- Note: Clears all player cooldown records after reload

## 技术细节 / Technical Details

### 浅层禁用 vs 深度禁用 / Shallow vs Deep Disable

**浅层禁用**适用于以下场景：
- 整合包中有任务需要玩家执行某些命令
- 通过其他模组或插件间接执行命令
- 需要保留命令的底层功能

**深度禁用**适用于以下场景：
- 完全移除某个命令的功能
- 防止所有方式的命令执行
- 严格的服务器管理需求

**Shallow Disable** is suitable for:
- Quest systems that require command execution
- Indirect command execution through other mods
- Preserving underlying command functionality

**Deep Disable** is suitable for:
- Completely removing command functionality
- Preventing all forms of command execution
- Strict server management requirements

## 开发信息 / Development Info

- **Minecraft版本 / Version**: 1.21.1
- **NeoForge版本 / Version**: 21.1.211
- **模组ID / Mod ID**: daiyoseisfinegrainpermissionsmod

## 构建 / Building

```bash
# Windows
gradlew.bat build

# Linux/Mac
./gradlew build
```

构建完成后，模组JAR文件将位于 `build/libs/` 目录。

After building, the mod JAR will be in the `build/libs/` directory.

## 许可证 / License

GPLv3.0

## 作者 / Authors

Daiyosei

---

**注意 / Note**: 此模组主要用于服务端，但客户端也需要安装相同版本的模组才能连接到服务器。

**Note**: This mod is primarily server-side, but clients must also install the same version to connect to the server.
