/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.setting

import androidx.compose.ui.geometry.Offset
import com.movtery.layer_controller.utils.snap.SnapMode
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.game.version.installed.GraphicsApi
import com.movtery.zalithlauncher.fpsmeter.FpsMeterRamUnit
import com.movtery.zalithlauncher.recorder.RecorderFrameRate
import com.movtery.zalithlauncher.recorder.RecorderResolution
import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import com.movtery.zalithlauncher.setting.enums.AppLanguage
import com.movtery.zalithlauncher.setting.enums.BackgroundBlur
import com.movtery.zalithlauncher.setting.enums.DarkMode
import com.movtery.zalithlauncher.setting.enums.GamepadInputMode
import com.movtery.zalithlauncher.setting.enums.GestureActionType
import com.movtery.zalithlauncher.setting.enums.MouseControlMode
import com.movtery.zalithlauncher.setting.enums.MouseTouchBlockMode
import com.movtery.zalithlauncher.setting.enums.MusicSourceType
import com.movtery.zalithlauncher.setting.enums.ResolutionRule
import com.movtery.zalithlauncher.startup.StartupVideoScale
import com.movtery.zalithlauncher.ui.control.HotbarRule
import com.movtery.zalithlauncher.ui.control.gamepad.JoystickMode
import com.movtery.zalithlauncher.ui.control.mouse.CENTER_HOTSPOT
import com.movtery.zalithlauncher.ui.control.mouse.CursorHotspot
import com.movtery.zalithlauncher.ui.control.mouse.LEFT_TOP_HOTSPOT


object AllSettings : SettingsRegistry() {
    //Renderer
    /**
     * 全局渲染器
     */
    val renderer = stringSetting("renderer", "")

    /**
     * Vulkan 驱动器
     */
    val vulkanDriver = stringSetting("vulkanDriver", "default turnip")

    /**
     * 图形 API（Minecraft 26.2+）
     */
    val graphicsApi = enumSetting("graphicsApi", GraphicsApi.DEFAULT_OPENGL)

    /**
     * 分辨率
     */
    val resolutionRatio = intSetting("resolutionRatio", 100, 25..300)

    /**
     * 分辨率规则
     */
    val resolutionRule = enumSetting("resolutionRule", ResolutionRule.PERCENTAGE)

    /**
     * 自定义分辨率宽度，0 表示尚未初始化
     */
    val customResolutionWidth = intSetting("customResolutionWidth", 0)

    /**
     * 自定义分辨率高度，0 表示尚未初始化
     */
    val customResolutionHeight = intSetting("customResolutionHeight", 0)

    /**
     * 游戏页面全屏化
     */
    val gameFullScreen = boolSetting("gameFullScreen", true)

    /**
     * 游戏运行时请求系统切换到同分辨率最高刷新率档位（关闭则回落系统自适应刷新）
     */
    val requestMaxRefreshRate = boolSetting("requestMaxRefreshRate", true)

    /**
     * Zink 垂直同步
     */
    val vsyncInZink = boolSetting("vsyncInZink", false)

    /**
     * 启用着色器日志输出
     */
    val dumpShaders = boolSetting("dumpShaders", false)

    //Game
    /**
     * 版本隔离
     */
    val versionIsolation = boolSetting("versionIsolation", true)

    /**
     * 不检查游戏完整性
     */
    val skipGameIntegrityCheck = boolSetting("skipGameIntegrityCheck", false)

    /**
     * 启动器的Java环境
     */
    val javaRuntime = stringSetting("javaRuntime", "")

    /**
     * 自动选择Java环境
     */
    val autoPickJavaRuntime = boolSetting("autoPickJavaRuntime", true)

    /**
     * 游戏内存分配大小
     */
    val ramAllocation = intSetting("ramAllocation", null, min = 256)

    /**
     * 自定义Jvm启动参数
     */
    val jvmArgs = stringSetting("jvmArgs", "")

    /** Server address joined automatically when launching without a quick play target */
    val autoJoinServerIp = stringSetting("autoJoinServerIp", "")

    /**
     * 已禁用的原生库插件列表
     */
    val disableNativeLibPlugins = stringListSetting("nativeLibPlugins", emptyList())

    /**
     * 启动游戏时自动展示日志，直到游戏开始渲染
     */
    val showLogAutomatic = boolSetting("showLogAutomatic", false)

    /**
     * Keep the automatically shown log open after the game starts rendering
     */
    val keepLogOnRendering = boolSetting("keepLogOnRendering", false)

    /**
     * 日志字体大小
     */
    val logTextSize = intSetting("logTextSize", 15, 5..20)

    /**
     * 日志缓冲区刷新时间
     */
    val logBufferFlushInterval = intSetting("logBufferFlushInterval", 200, 100..1000)

    //Control
    /**
     * 实体鼠标控制
     */
    val physicalMouseMode = boolSetting("physicalMouseMode", true)

    /**
     * 按键键值，按下按键呼出输入法
     */
    val physicalKeyImeCode = intSetting("physicalKeyImeCode", null)

    /**
     * 隐藏虚拟鼠标
     */
    val hideMouse = boolSetting("hideMouse", false)

    /**
     * 虚拟鼠标大小（Dp）
     */
    val mouseSize = intSetting("mouseSize", 24, 5..50)

    /**
     * 虚拟鼠标箭头热点坐标
     */
    val arrowMouseHotspot = parcelableSetting("arrowMouseHotspot", LEFT_TOP_HOTSPOT)

    /**
     * 虚拟鼠标链接选择热点坐标
     */
    val linkMouseHotspot = parcelableSetting("linkMouseHotspot", CursorHotspot(xPercent = 23, yPercent = 0))

    /**
     * 虚拟鼠标输入选择热点坐标
     */
    val iBeamMouseHotspot = parcelableSetting("iBeamMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标十字热点坐标
     */
    val crossHairMouseHotspot = parcelableSetting("crossHairMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标调整大小（上下）热点坐标
     */
    val resizeNSMouseHotspot = parcelableSetting("resizeNSMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标调整大小（左右）热点坐标
     */
    val resizeEWMouseHotspot = parcelableSetting("resizeEWMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标调整大小（全部方向）热点坐标
     */
    val resizeAllMouseHotspot = parcelableSetting("resizeAllMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标禁止/无效操作热点坐标
     */
    val notAllowedMouseHotspot = parcelableSetting("notAllowedMouseHotspot", CENTER_HOTSPOT)

    /**
     * 虚拟鼠标灵敏度
     */
    val cursorSensitivity = intSetting("cursorSensitivity", 100, 25..300)

    /**
     * 被抓获指针移动灵敏度
     */
    val mouseCaptureSensitivity = intSetting("mouseCaptureSensitivity", 100, 25..300)

    /**
     * 虚拟鼠标控制模式
     */
    val mouseControlMode = enumSetting("mouseControlMode", MouseControlMode.SLIDE)

    /**
     * 阻止半屏触摸虚拟鼠标
     */
    val mouseTouchBlockMode = enumSetting("mouseTouchBlockMode", MouseTouchBlockMode.NONE)

    /**
     * 鼠标控制长按延迟
     */
    val mouseLongPressDelay = intSetting("mouseLongPressDelay", 300, 100..1000)

    /**
     * 是否开启虚拟鼠标点击操作
     */
    val enableMouseClick = boolSetting("enableMouseClick", true)

    /**
     * 是否启用手柄控制
     */
    val gamepadControl = boolSetting("gamepadControl", true)

    /**
     * SDL 下是否允许自动唤起输入法
     */
    val sdlAutoShowIme = boolSetting("sdlAutoShowIme", false)

    /**
     * 输入时是否默认弹出游戏画面放大镜
     */
    val imeMagnifierAutoShow = boolSetting("imeMagnifierAutoShow", true)

    /**
     * 手柄输入模式（映射虚拟按键 / SDL 直通）
     */
    val gamepadInputMode = enumSetting("gamepadInputMode", GamepadInputMode.Mapped)

    /**
     * 是否已完成手柄输入模式的选择询问
     */
    val gamepadInputModePrompted = boolSetting("gamepadInputModePrompted", false)

    /**
     * 摇杆死区缩放
     */
    val gamepadDeadZoneScale = intSetting("gamepadDeadZoneScale", 100, 50..200)

    /**
     * 手柄映射配置
     */
    val gamepadMappingConfig = stringSetting("gamepadMappingConfig", "default")

    /**
     * 摇杆控制模式
     */
    val joystickControlMode = enumSetting("joystickControlMode", JoystickMode.LeftMovement)

    /**
     * 手柄摇杆控制鼠标指针时的灵敏度
     */
    val gamepadCursorSensitivity = intSetting("gamepadCursorSensitivity", 100, 25..300)

    /**
     * 手柄摇杆控制游戏视角时的灵敏度
     */
    val gamepadCameraSensitivity = intSetting("gamepadCameraSensitivity", 100, 25..300)

    /**
     * 手势控制
     */
    val gestureControl = boolSetting("gestureControl", false)

    /**
     * 手势控制点击时触发的鼠标按钮
     */
    val gestureTapMouseAction = enumSetting("gestureTapMouseAction", GestureActionType.MOUSE_RIGHT)

    /**
     * 手势控制长按时触发的鼠标按钮
     */
    val gestureLongPressMouseAction = enumSetting("gestureLongPressMouseAction", GestureActionType.MOUSE_LEFT)

    /**
     * 手势控制长按延迟
     */
    val gestureLongPressDelay = intSetting("gestureLongPressDelay", 300, 100..1000)

    //Launcher
    /**
     * 启动器UI深色主题
     */
    val launcherDarkMode = enumSetting("launcherDarkMode", DarkMode.FollowSystem)

    /**
     * 启动器语言
     */
    val launcherLanguage = enumSetting("launcherLanguage", AppLanguage.FOLLOW_SYSTEM)

    /**
     * 持续型节日彩蛋效果
     */
    val launcherFestivalEffects = boolSetting("launcherFestivalEffects", true)

    /**
     * Liquid Glass 效果（PrismalAGSL），默认关闭
     */
    val launcherLiquidGlass = boolSetting("launcherLiquidGlass", false)

    //Manual Liquid Glass tuning, applied to every glass card, panel and dialog (defaults = the old fixed look)
    /** Tint laid over glass surfaces, percent. */
    val glassTintAlpha = intSetting("glassTintAlpha", 30, 0..100)

    /** Blur strength as a percent of each surface's own blur radius. */
    val glassBlurScale = intSetting("glassBlurScale", 100, 10..250)

    /** Refraction height at the glass edge, in px. */
    val glassRefractionHeight = intSetting("glassRefractionHeight", 16, 0..48)

    /** Refraction amount (how far the edge bends the backdrop), in px. */
    val glassRefractionAmount = intSetting("glassRefractionAmount", 32, 0..80)

    /** Chromatic aberration (color split at the glass edge), percent. */
    val glassChromaticAberration = intSetting("glassChromaticAberration", 0, 0..100)

    /** Brightness offset of the backdrop seen through the glass, percent. */
    val glassBrightness = intSetting("glassBrightness", 0, -50..50)

    /** Backdrop saturation, percent (100 = unchanged). */
    val glassSaturation = intSetting("glassSaturation", 150, 0..300)

    /** Edge highlight opacity, percent. 0 = off. */
    val glassSpecularAlpha = intSetting("glassSpecularAlpha", 0, 0..100)

    /** Edge highlight width, in tenths of a dp. */
    val glassSpecularWidth = intSetting("glassSpecularWidth", 5, 1..40)

    /**
     * Manual fallback to the system Vulkan driver when a custom driver plugin (e.g. PanVk)
     * fails to load. Off by default: a failed plugin driver is not silently replaced.
     */
    val vulkanSystemFallback = boolSetting("vulkanSystemFallback", false)

    /**
     * In-game Liquid Glass switch (game menu panels). Only takes effect while [launcherLiquidGlass]
     * is on, and never changes how the launcher UI itself looks.
     */
    val gameLiquidGlass = boolSetting("gameLiquidGlass", true)

    /** Recorder output resolution (the longer side is fitted into this size, aspect ratio kept). */
    val recorderResolution = enumSetting("recorderResolution", RecorderResolution.P720)

    /** Recorder output frame rate, capped by what the encoder supports. */
    val recorderFrameRate = enumSetting("recorderFrameRate", RecorderFrameRate.FPS_30)

    /** Record the whole game window so touch controls and the virtual cursor are visible. */
    val recorderShowControls = boolSetting("recorderShowControls", false)

    /**
     * Glass quality used while [launcherLiquidGlass] is on in the launcher (LITE or FULL).
     */

    /**
     * 启用页面切换动画
     */
    val launcherSwapAnimEnabled = boolSetting("launcherSwapAnimEnabled", true)

    /**
     * Full-page slide between the main pages
     */
    val launcherPageSlideEnabled = boolSetting("launcherPageSlideEnabled", true)

    /**
     * 动画速度
     */
    val launcherAnimateSpeedLevel = intSetting("launcherAnimateSpeedLevel", 10, 1..30)

    /**
     * 主界面操作菜单的停泊侧
     */
    val launcherActionMenuSide = enumSetting("launcherActionMenuSide", ActionMenuSide.END)

    /**
     * Play the imported video at startup
     */
    val startupAnimationEnabled = boolSetting("startupAnimationEnabled", true)

    /**
     * Placement of the startup video, see StartupVideoLayout
     */
    val startupVideoScale = enumSetting("startupVideoScale", StartupVideoScale.FIT)
    val startupVideoZoom = intSetting("startupVideoZoom", 100, 50..400)
    val startupVideoOffsetX = intSetting("startupVideoOffsetX", 0, -2000..2000)
    val startupVideoOffsetY = intSetting("startupVideoOffsetY", 0, -2000..2000)

    /**
     * Startup fade in duration, in tenths of a second
     */
    val startupFadeInDuration = intSetting("startupFadeInDuration", 5, 0..30)

    /**
     * Startup fade out duration, in tenths of a second
     */
    val startupFadeOutDuration = intSetting("startupFadeOutDuration", 5, 0..30)

    /**
     * Music Card source: local files or music from other apps
     */
    val musicCardSource = enumSetting("musicCardSource", MusicSourceType.LOCAL)

    /**
     * 启动器背景元素不透明度
     */
    val launcherBackgroundOpacity = intSetting("launcherBackgroundOpacity", 80, 20..100)

    /**
     * 启动器视频背景音量
     */
    val videoBackgroundVolume = intSetting("videoBackgroundVolume", 0, 0..100)

    /**
     * 启动器背景模糊效果
     */
    val backgroundBlur = intSetting("backgroundBlur", 0, 0..40)

    /**
     * 启动器背景模糊效果类型
     */
    val backgroundBlurType = enumSetting("backgroundBlurType", BackgroundBlur.Background)

    /**
     * 启动器上次检查更新时，用户选择忽略的版本号
     */
    val lastIgnoredVersion = intSetting("lastIgnoredVersion", null)

    /**
     * 启动器日志保留天数
     */
    val launcherLogRetentionDays = intSetting("launcherLogRetentionDays", 7, 1..14)

    //Control
    /**
     * 全局默认控制布局文件名
     */
    val controlLayout = stringSetting("controlLayout", "")

    //Other
    /**
     * 当前选择的账号
     */
    val currentAccount = stringSetting("currentAccount", "")

    /**
     * 当前选择的游戏目录id
     */
    val currentGamePathId = stringSetting("currentGamePathId", GamePathManager.DEFAULT_ID)

    /**
     * 启动器任务菜单是否展开
     */
    val launcherTaskMenuExpanded = boolSetting("launcherTaskMenuExpanded", true)

    /**
     * In-game FPS meter: main switch and one switch per value
     */
    val fpsMeterEnabled = boolSetting("fpsMeterEnabled", false)
    val fpsMeterFps = boolSetting("fpsMeterFps", true)
    val fpsMeterFrameTime = boolSetting("fpsMeterFrameTime", false)
    val fpsMeterCpuLoad = boolSetting("fpsMeterCpuLoad", false)
    val fpsMeterCpuFreq = boolSetting("fpsMeterCpuFreq", false)
    val fpsMeterCpuTemp = boolSetting("fpsMeterCpuTemp", false)
    val fpsMeterGpuLoad = boolSetting("fpsMeterGpuLoad", false)
    val fpsMeterGpuFreq = boolSetting("fpsMeterGpuFreq", false)
    val fpsMeterGpuTemp = boolSetting("fpsMeterGpuTemp", false)
    val fpsMeterSocTemp = boolSetting("fpsMeterSocTemp", false)
    val fpsMeterBatteryTemp = boolSetting("fpsMeterBatteryTemp", false)
    val fpsMeterBatteryLevel = boolSetting("fpsMeterBatteryLevel", false)
    val fpsMeterBatteryPower = boolSetting("fpsMeterBatteryPower", false)
    val fpsMeterBatteryCurrent = boolSetting("fpsMeterBatteryCurrent", false)
    val fpsMeterRamUsed = boolSetting("fpsMeterRamUsed", false)
    val fpsMeterRamAvailable = boolSetting("fpsMeterRamAvailable", false)
    val fpsMeterSwap = boolSetting("fpsMeterSwap", false)

    /** Unit of the memory values of the FPS meter */
    val fpsMeterRamUnit = enumSetting("fpsMeterRamUnit", FpsMeterRamUnit.GB)

    /** FPS meter appearance */
    val fpsMeterTextSize = intSetting("fpsMeterTextSize", 12, 8..24)
    val fpsMeterTextOpacity = intSetting("fpsMeterTextOpacity", 100, 20..100)
    val fpsMeterBackgroundOpacity = intSetting("fpsMeterBackgroundOpacity", 60, 0..100)

    /** FPS meter position in pixels, negative until the user drags it */
    val fpsMeterPos = offsetSetting("fpsMeterPos", Offset(-1f, -1f))

    /**
     * 在游戏画面上展示菜单悬浮窗
     */
    val showMenuBall = boolSetting("showMenuBall", true)

    /**
     * 游戏菜单悬浮窗位置
     */
    val menuBallPos = offsetSetting("menuBallPos", Offset.Zero)

    /**
     * 游戏菜单悬浮窗不透明度
     */
    val menuBallOpacity = intSetting("menuBallOpacity", 100, 20..100)

    /**
     * 快捷栏判定箱计算规则
     */
    val hotbarRule = enumSetting("hotbarRule", HotbarRule.Auto)

    /**
     * 快捷栏宽度百分比
     */
    val hotbarWidth = intSetting("hotbarWidth", 500, 0..1000)

    /**
     * 快捷栏高度百分比
     */
    val hotbarHeight = intSetting("hotbarHeight", 100, 0..1000)

    /**
     * 快捷栏双击与副手交换物品
     */
    val hotbarDoubleClick = boolSetting("hotbarDoubleClick", true)

    /**
     * 快捷栏长按丢弃所选物品
     */
    val hotbarLongClick = boolSetting("hotbarLongClick", true)

    /**
     * 快捷栏长按快捷栏触发延迟
     */
    val hotbarLongClickDelay = intSetting("hotbarLongClickDelay", 300, 100..1000)

    /**
     * 游戏内控制布局的整体不透明度
     */
    val controlsOpacity = intSetting("controlsOpacity", 100, 0..100)

    /**
     * 控制布局编辑器：是否开启控件吸附功能
     */
    val editorEnableWidgetSnap = boolSetting("editorEnableWidgetSnap", true)

    /**
     * 控制布局编辑器：是否在所有控件层范围内吸附
     */
    val editorSnapInAllLayers = boolSetting("editorSnapInAllLayers", false)

    /**
     * 控制布局编辑器：控件吸附模式
     */
    val editorWidgetSnapMode = enumSetting("editorWidgetSnapMode", SnapMode.FullScreen)

    /**
     * 上次检查更新的时间戳
     */
    val lastUpgradeCheck = longSetting("lastUpgradeCheck", 0L)

    /**
     * 搜索模组的初始搜索平台
     */
    val searchModPlatform = enumSetting("searchModPlatform", Platform.MODRINTH)

    /**
     * 搜索整合包的初始搜索平台
     */
    val searchModpackPlatform = enumSetting("searchModpackPlatform", Platform.MODRINTH)

    /**
     * 搜索资源包的初始搜索平台
     */
    val searchResourcePackPlatform = enumSetting("searchResourcePackPlatform", Platform.MODRINTH)

    /**
     * 搜索光影的初始搜索平台
     */
    val searchShadersPlatform = enumSetting("searchShadersPlatform", Platform.MODRINTH)
}