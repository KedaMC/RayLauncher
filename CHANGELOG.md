# Changelog

<!--
One section per release, newest first. The heading must be "## " followed by the exact
launcher_version_name from ZalithLauncher/gradle.properties. The section becomes the GitHub
release description and the in-app update notification. The release workflow fails if it is empty.
-->

## 2.9.3 Ray Hotfix

**HIGHLIGHTS:**
- Drastically reduced the launcher size: extra components are now downloaded once with the game
- Added support for MojoLauncher's LTW renderer (through the renderer plugin)
- Added "Alternate rendering surface" and "Force rendering on big cores" options (Settings > Ray, off by default)
- Improved compatibility with low-end devices (Helio P35 or similar) that crashed because of unaligned memory access
- Fixed Minecraft failing to start with Java 21 on devices with older kernels

**OTHER CHANGES:**
- Fixed: MobileGlues failing to load its config, which broke shaders and caused a black screen on the latest Minecraft versions
- Fixed: Update notifications and download links not working correctly
- Fixed: The 32-bit launcher loading 64-bit runtimes and plugin libraries on 64-bit devices
- Reduced memory usage while the game is running
- Reduced lag with Liquid Glass in Ray settings and when downloading mods with dependencies
- FPS meter now uses white text and follows the menu overlay style and opacity
- Various minor tweaks

## 2.9.3 Ray Stable

**HIGHLIGHTS:**
- Upgraded the base to upstream ZalithLauncher 2.9.3
- Liquid Glass can now be tuned manually
- Drastically reduced the launcher APK size
- Improved screen recorder customization (resolution, FPS and more)
- Removed 450+ lines of dead code

**OTHER CHANGES:**
- Fixed: Cards such as the visualizer or the launch card crashing the launcher when stacked
- LWJGL jars, Vulkan, ANGLE, shaderconv, OpenAL, JNA natives and the launcher helper jars (Cacio, authlib-injector, Mio) are now downloaded once with the game instead of being bundled, so updates no longer re-download them
- Cleaned up unnecessary UI
- Various minor tweaks

## 2.9.2 Ray Stable

**HIGHLIGHTS:**
- Upgraded the base to upstream 2.9.2
- LWJGL tuning
- Added: FPS monitor
- Cleaned up the codebase (removed 1,800+ lines)

**OTHER CHANGES:**
- Fixed: The three navigation bars glitching when animations are turned off while using Liquid Glass
- Fixed: The startup video playing again after the game exits or crashes
- Changed: The Minecraft version card, photo overlay and video overlay can now be stacked and placed freely
- Added: Java runtimes can now be removed
- Removed: The Kopper Zink renderer
- Removed: The Liquid Glass outline
- Removed: The zoom-out feature on the home screen
- Slightly reduced the launcher size

## 2.8.2 Ray RC1

**HIGHLIGHTS:**
- Drastically reduced the Launcher's file size
- Cleaned up the codebase (removed 4,000+ lines)
- Added: A visualizer separate from the audio widget
- Added: A custom boot launcher
- Added: A "Ray" page containing Ray-specific features
- The Launcher menu now supports zooming out, allowing cards to be placed anywhere

**OTHER CHANGES:**
- Fixed: An issue where the Minecraft version for a card would default to the Launcher's version when downloading mods
- Fixed: Update notifications appearing even when the Launcher is already up to date
- Fixed: Audio widget appearing squashed when no audio is loaded
- Fixed: Audio widget pausing playback when navigating to another page while music is imported
- Added: A "don't auto-close log" option to prevent the log window from closing automatically when the Mojang logo appears
- Removed: The delete button for Launcher cards
- Removed: Unnecessary duplicate UI settings
- Updated: Page-transition animations so they can be toggled independently (preventing all animations from being disabled at once)
- Renamed: The "Controls" menu to "Mouse"
- Tweaked: The three navigation buttons at the top
- Various other minor adjustments
