# Changelog

<!--
One section per release, newest first. The heading must be "## " followed by the exact
launcher_version_name from ZalithLauncher/gradle.properties. The section becomes the GitHub
release description and the in-app update notification. The release workflow fails if it is empty.
-->

## 2.9.2 Ray Stable

**HIGHLIGHTS:**
- Added: A built-in FPS meter with an RTSS-style overlay (FPS, frame time, CPU, GPU, SoC, battery, RAM and swap), draggable, with a toggle for each value
- Added: Home cards can now be placed anywhere, including on top of each other
- Added: Card-to-card glass reflection for Liquid Glass
- Added: A new launcher icon
- Synced with upstream ZalithLauncher 2.9, 2.9.1 and 2.9.2

**ADDED:**
- Launcher runtimes can now be removed
- RAM and swap values in the FPS meter can be shown in GB or MB
- Launch card can be resized in both directions, the launch button takes the extra height

**ADJUSTED:**
- Launch card is more compact, with no gap between the version and the launch button
- Home version card follows the upstream layout with Liquid Glass applied
- Removed the white outlines from all Liquid Glass components
- Text under Liquid Glass is now white in the music card, search fields and card headers
- The control layouts page slides in from the top like the other pages
- Search suggestions on the addon page use a new list design
- Improved compatibility when importing control layouts from other launchers
- Updated the Java runtimes (8u482, 17.0.21.1, 21.0.13.1, 25.0.5.1), the game version list and the CurseForge and Modrinth APIs
- Removed the bundled Kopper Zink renderer and the unused x86 natives
- Removed dead code and China-only mirror features

**FIXED:**
- The startup video playing again after a game exit or crash
- FLAC files failing to import and the navigation droplet glitch
- Launch failure caused by a trailing slash in the auth server ID
- Mod manager losing its state when opened from the home version card
- Frame limiter busy waiting and wake latency
- Launcher initialization timing issues
- Game crashes on some devices caused by experimental changes in 2.9.1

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
