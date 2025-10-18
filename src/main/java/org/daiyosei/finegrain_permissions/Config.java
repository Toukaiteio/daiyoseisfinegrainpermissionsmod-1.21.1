package org.daiyosei.finegrain_permissions;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.Arrays;
import java.util.List;

/**
 * 大妖精的细粒度权限控制模组配置类
 * Configuration class for Daiyosei's Fine-Grain Permissions Mod
 */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ===== 消息配置 / Message Configuration =====
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_PREFIX;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_COMMAND_DISABLED;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_COOLDOWN_EXCEEDED;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_RELOAD_SUCCESS;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_RELOAD_FAILED;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_VERSION_MISMATCH;
    public static final ModConfigSpec.ConfigValue<String> MESSAGE_MOD_NOT_INSTALLED;

    // ===== 命令配置 / Command Configuration =====
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_COMMANDS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> COOLDOWN_COMMANDS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PERMISSION_OVERRIDE_COMMANDS;
    public static final ModConfigSpec.BooleanValue DEEP_DISABLE_MODE;

    static final ModConfigSpec SPEC;

    static {
        BUILDER.comment("大妖精的细粒度权限控制模组配置")
                .comment("Daiyosei's Fine-Grain Permissions Mod Configuration")
                .push("messages");

        MESSAGE_PREFIX = BUILDER
                .comment("消息前缀 / Message prefix")
                .define("prefix", "[大妖精的权限控制]");

        MESSAGE_COMMAND_DISABLED = BUILDER
                .comment("命令被禁用时的提示消息 / Message when command is disabled")
                .comment("可用占位符 / Available placeholders: {command}")
                .define("command_disabled", "此命令已被服务器禁用。");

        MESSAGE_COOLDOWN_EXCEEDED = BUILDER
                .comment("命令冷却时间未到时的提示消息 / Message when command cooldown is not ready")
                .comment("可用占位符 / Available placeholders: {command}, {times}, {seconds}, {remaining}")
                .define("cooldown_exceeded", "该命令的使用频率超限，当前频率为：{times}次 每 {seconds}秒，请等待 {remaining}秒。");

        MESSAGE_RELOAD_SUCCESS = BUILDER
                .comment("配置重载成功的消息 / Message when config reload succeeds")
                .define("reload_success", "配置已成功重载！");

        MESSAGE_RELOAD_FAILED = BUILDER
                .comment("配置重载失败的消息 / Message when config reload fails")
                .define("reload_failed", "配置重载失败，请检查配置文件！");

        MESSAGE_VERSION_MISMATCH = BUILDER
                .comment("客户端模组版本不匹配的消息 / Message when client mod version mismatches")
                .comment("可用占位符 / Available placeholders: {server_version}, {client_version}")
                .define("version_mismatch", "模组版本不匹配！服务器版本: {server_version}, 客户端版本: {client_version}");

        MESSAGE_MOD_NOT_INSTALLED = BUILDER
                .comment("客户端未安装模组的消息 / Message when client doesn't have the mod installed")
                .define("mod_not_installed", "你需要安装 大妖精的细粒度权限控制模组 才能加入此服务器！");

        BUILDER.pop();

        BUILDER.comment("命令权限配置 / Command Permission Configuration")
                .push("commands");

        DISABLED_COMMANDS = BUILDER
                .comment("禁用的命令列表 / List of disabled commands")
                .comment("格式 / Format: command_name")
                .comment("示例 / Example: [\"gamemode\", \"give\"]")
                .defineListAllowEmpty(
                    Arrays.asList("disabled_commands"),
                    () -> Arrays.asList(),
                    obj -> obj instanceof String
                );

        COOLDOWN_COMMANDS = BUILDER
                .comment("冷却时间限制的命令列表 / List of commands with cooldown")
                .comment("格式 / Format: command_name:max_times:seconds")
                .comment("示例 / Example: \"home:3:60\" 表示 home 命令每60秒最多使用3次")
                .comment("Example: \"home:3:60\" means home command can be used 3 times per 60 seconds")
                .defineListAllowEmpty(
                    Arrays.asList("cooldown_commands"),
                    () -> Arrays.asList("home:3:60", "tpa:5:120"),
                    obj -> obj instanceof String && ((String)obj).split(":").length == 3
                );

        PERMISSION_OVERRIDE_COMMANDS = BUILDER
                .comment("允许非管理员执行的命令列表 / List of commands that non-admins can execute")
                .comment("格式 / Format: command_name")
                .comment("示例 / Example: [\"sethome\", \"home\"]")
                .defineListAllowEmpty(
                    Arrays.asList("permission_override_commands"),
                    () -> Arrays.asList(),
                    obj -> obj instanceof String
                );

        DEEP_DISABLE_MODE = BUILDER
                .comment("是否使用深度禁用模式 / Whether to use deep disable mode")
                .comment("true = 深度禁用（完全禁用命令） / Deep disable (completely disable commands)")
                .comment("false = 浅层禁用（仅禁止聊天栏输入） / Shallow disable (only prevent chat input)")
                .define("deep_disable_mode", false);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    /**
     * 获取格式化的消息前缀
     * Get formatted message prefix
     */
    public static String getPrefix() {
        return MESSAGE_PREFIX.get();
    }

    /**
     * 获取带前缀的消息
     * Get message with prefix
     */
    public static String getMessageWithPrefix(String message) {
        return getPrefix() + " " + message;
    }
}
