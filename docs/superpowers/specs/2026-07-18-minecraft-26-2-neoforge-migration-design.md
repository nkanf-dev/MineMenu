# MineMenu Minecraft 26.2 NeoForge Migration Design

## Goal

Migrate the isolated MineMenu copy from the upstream 26.1.x NeoForge baseline to
Minecraft 26.2 NeoForge without changing any main project or unrelated user
directories. Preserve the 26.1 source as the comparison baseline through git
history and keep the existing common/Fabric structure intact unless compilation
proves a shared API change is required.

## Approach

Use a compiler-led, minimal-diff port. First update the Gradle metadata and
NeoForge/dependency coordinates to a known 26.2 toolchain. Then use the 26.2
compile output and official NeoForge/Minecraft sources to classify failures into
GUI extraction, input events, rendering state, and unrelated dependency issues.
Only the files required by those classifications will be changed.

The existing 26.1 GUI pipeline is treated as intentional: screen rendering uses
`extractRenderState`, `GuiGraphicsExtractor`, `GuiElementRenderState`, and the
26.1 render pipeline APIs. The port will verify each of those names and method
contracts against 26.2 before changing them, rather than reverting to the old
`GuiGraphics.render` path.

## Input and selection semantics

The radial-menu open key remains edge-polled once per client tick so keyboard and
mouse bindings behave identically. Release-to-select must invoke the same left
selection path exactly once on the transition from down to up, and must not run
when the menu never opened or when the selected slot is empty. Toggle actions
remain persistent until explicitly toggled or removed; press actions are released
on the following tick.

Each `ClickActionKey` owns its own toggle setting. Pending press releases are
tracked per key mapping, so repeated menu actions cannot create duplicate release
events or release a later press prematurely. The migration will preserve the JSON
shape (`key` plus `toggle`) while fixing only the shared-state/duplicate-pending
behavior that violates those semantics.

## Verification

Run the copied `gradlew-curl` wrapper for the relevant common and NeoForge build
tasks. Use source-level checks for the four focused areas and, if the client run
is available, launch the NeoForge client far enough to confirm the mod loads and
the radial screen can be opened. Report build blockers separately from code
failures, including missing optional 26.2 dependencies.

## Isolation and risk

All edits are confined to `/Users/nkanf/compat-lab/mine-menu`. The original
upstream remote remains available as `origin`; no force checkout, reset, or
deletion is allowed. The primary risks are fast-moving 26.2 beta API names and
third-party Controlling/Searchables artifacts that may not yet publish matching
26.2 versions. If those prevent a full build, the report must retain the exact
failure and the last verified task.
