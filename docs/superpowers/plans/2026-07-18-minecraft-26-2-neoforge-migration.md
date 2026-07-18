# MineMenu Minecraft 26.2 NeoForge Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task with review checkpoints.

**Goal:** Port the isolated MineMenu upstream master clone from Minecraft 26.1 NeoForge to Minecraft 26.2 NeoForge while preserving the radial menu's GUI, input, rendering, and release-selection behavior.

**Architecture:** Keep the existing common/Fabric/NeoForge multi-loader layout. Remove the shared common-networking API dependency and expose a small platform send hook from common; implement the hook with native NeoForge custom payload registration and leave the Fabric module/source intact without inventing a 26.2 dependency. Update shared version metadata only as required by the NeoForge 26.2 dependency graph, and make focused Java changes where compilation proves a contract changed.

**Tech Stack:** Java 25, Gradle wrapper, ModDevGradle 2.x, Minecraft 26.2, NeoForge 26.2 beta, Gson, GLFW, NeoForge client events.

---

### Task 1: Establish and verify the isolated baseline

**Files:** `gradlew-curl`, `docs/superpowers/specs/2026-07-18-minecraft-26-2-neoforge-migration-design.md`

- [x] Clone `https://github.com/GirafiStudios/MineMenu.git` into `/Users/nkanf/compat-lab/mine-menu` and keep `master` as the 26.1 baseline.
- [x] Add the reusable wrapper from `/Users/nkanf/compat-lab/longsur-core-original-20260718/gradlew-curl`; it must write only under the clone's `.gradle` directory.
- [x] Commit the design record with `git commit -m "docs: define Minecraft 26.2 NeoForge migration"`.
- [x] Run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava` and record the first baseline dependency or compile failure before changing version metadata.

### Task 2: Remove the unavailable shared networking dependency

**Files:** `common/build.gradle`, `neoforge/build.gradle`, `common/src/main/java/com/girafi/minemenu/MineMenuCommon.java`, `common/src/main/java/com/girafi/minemenu/network/packet/server/PacketUseItem.java`, `common/src/main/java/com/girafi/minemenu/data/click/ClickActionUseItem.java`, `common/src/main/java/com/girafi/minemenu/platform/services/IPlatformHelper.java`, `neoforge/src/main/java/com/girafi/minemenu/platform/NeoForgePlatformHelper.java`, `neoforge/src/main/java/com/girafi/minemenu/MineMenu.java`

- [x] Remove `mysticdrew` dependencies from common and NeoForge build scripts; do not alter Fabric's existing declarations.
- [x] Make the packet a native `CustomPacketPayload` with a stable type and codec, and move packet registration/sending behind the common platform helper.
- [x] Register the serverbound payload with NeoForge's `RegisterPayloadHandlersEvent`, validate the slot, and preserve the existing item-use logic.
- [x] Send the payload from `ClickActionUseItem` through the platform helper so the use-item action remains functional.
- [x] Re-run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava` and confirm no common source imports `commonnetwork`.

### Task 3: Port remaining NeoForge 26.2 compile contracts

**Files:** `common/src/main/java/com/girafi/minemenu/gui/RadialMenuScreen.java`, `common/src/main/java/com/girafi/minemenu/menu/`, `common/src/main/java/com/girafi/minemenu/menu/list/`, `common/src/main/java/com/girafi/minemenu/gui/controlling/`, `neoforge/src/main/java/com/girafi/minemenu/handler/`

- [x] Classify each remaining `:neoforge:compileJava` failure by API group.
- [x] Change only imports, names, or argument types required by the 26.2 compiler; preserve the existing extraction/render-state pipeline and radial-menu behavior.

### Task 4: Verify key-action and release-selection behavior

**Files:** `common/src/main/java/com/girafi/minemenu/data/click/ClickActionKey.java`, `common/src/main/java/com/girafi/minemenu/data/json/ClickActionSerializer.java`, `common/src/main/java/com/girafi/minemenu/helper/KeyboardHandlerHelper.java`, `common/src/main/java/com/girafi/minemenu/gui/RadialMenuScreen.java`

- [x] Inspect existing key and release-selection code for regressions introduced by the networking migration; change it only if compilation or a focused source audit shows a required issue.
- [x] Re-run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava` and `git diff --check`.

### Task 5: Final build, commit, and push

**Files:** only paths changed by Tasks 2–4

- [x] Run `./gradlew-curl --no-daemon :neoforge:build` and capture the exact failure if any.
- [ ] Run `git diff --check`, inspect the diff, commit the implementation, and push the target branch `port/minecraft-26.2` to `https://github.com/nkanf-dev/MineMenu.git`.
