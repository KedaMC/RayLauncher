# Changelog

<!--
One section per release, newest first. The heading must be "## " followed by the exact
launcher_version_name from ZalithLauncher/gradle.properties. The section becomes the GitHub
release description and the in-app update notification. The release workflow fails if it is empty.
-->

## 2.9.3 Ray Stable

**HIGHLIGHTS:**
- Upgraded the base to upstream 2.9.3
- Added: A "Fall back to system Vulkan" switch in Settings -> Ray. When it is off, a failed PanVk driver is no longer replaced by the built-in Vulkan driver

**OTHER CHANGES:**
- Fixed: SDL OpenGL ES context compatibility
- Fixed: Offline account UUIDs being regenerated when the skin changes
- Fixed: Compose BOM reverted to avoid issues with multiple launchers
- Changed: Deleting items in Resource Packs, Shaders and Saves no longer reloads the whole list
- Added: Minecraft 26.4 to the version list
- Changed: LWJGL natives and SPIRV-Cross are no longer bundled in the APK. They are downloaded once from the repository, like the Java runtimes (only the files for the device ABI and the LWJGL version the game needs), with download progress, when the first game is installed, and are never downloaded again once verified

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
