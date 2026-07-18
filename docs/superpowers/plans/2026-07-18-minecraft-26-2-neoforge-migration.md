# MineMenu Minecraft 26.2 NeoForge Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task with review checkpoints.

**Goal:** Port the isolated MineMenu upstream master clone from Minecraft 26.1 NeoForge to Minecraft 26.2 NeoForge while preserving the radial menu's GUI, input, rendering, and release-selection behavior.

**Architecture:** Keep the existing common/Fabric/NeoForge multi-loader layout. Update shared version metadata only as required by the 26.2 dependency graph, keep the 26.1 baseline in git history, and make focused Java changes where compilation or the input audit proves a contract changed. The GUI remains on the extraction/render-state pipeline introduced by the 26.1 port.

**Tech Stack:** Java 25, Gradle wrapper, ModDevGradle 2.x, Minecraft 26.2, NeoForge 26.2 beta, Gson, GLFW, NeoForge client events.

---

### Task 1: Establish and verify the isolated baseline

**Files:** `gradlew-curl`, `docs/superpowers/specs/2026-07-18-minecraft-26-2-neoforge-migration-design.md`

- [x] Clone `https://github.com/GirafiStudios/MineMenu.git` into `/Users/nkanf/compat-lab/mine-menu` and keep `master` as the 26.1 baseline.
- [x] Add the reusable wrapper from `/Users/nkanf/compat-lab/longsur-core-original-20260718/gradlew-curl`; it must write only under the clone's `.gradle` directory.
- [x] Commit the design record with `git commit -m "docs: define Minecraft 26.2 NeoForge migration"`.
- [ ] Run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava` and record the first baseline dependency or compile failure before changing version metadata.

### Task 2: Move the dependency graph to 26.2

**Files:** `gradle.properties`

- [ ] Resolve the current official artifact with `curl -fsSL https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml | rg -o '<version>26\\.2[^<]+' | sed 's/<version>//' | tail -1`; use the returned version, currently `26.2.0.25-beta`.
- [ ] Check every existing Controlling, Searchables, Common Networking, and config API coordinate for a 26.2 artifact. Use Common Network `common-networking-neoforge-26.2-1.1.0` when present; record any unavailable optional artifact as a risk.
- [ ] Update only the clone's `gradle.properties`: `minecraft_version=26.2`, `minecraft_version_range=[26.2,26.3)`, `neo_form_version=26.2-1`, `neoforge_version=26.2.0.25-beta`, and the resolved `common_networking` version. Keep Java 25 and all 26.1 reference commits.
- [ ] Re-run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava`; preserve the complete wrapper log under the clone's ignored `.gradle/curl-fallback/gradle.log`.

### Task 3: Port GUI extraction, input events, and rendering contracts

**Files:** `common/src/main/java/com/girafi/minemenu/gui/RadialMenuScreen.java`, `common/src/main/java/com/girafi/minemenu/menu/`, `common/src/main/java/com/girafi/minemenu/menu/list/`, `common/src/main/java/com/girafi/minemenu/gui/controlling/`, `neoforge/src/main/java/com/girafi/minemenu/handler/`

- [ ] Classify failures using `rg -n 'GuiGraphicsExtractor|extractRenderState|extractContent|GuiElementRenderState|RenderPipelines|ClientTickEvent|MouseButtonEvent|KeyEvent|setDown|clickCount' common neoforge --glob '*.java'`.
- [ ] Keep the 26.1 extraction structure: `Screen.extractRenderState`, `GuiGraphicsExtractor`, `GuiElementRenderState`, and `guiRenderState.addGuiElement(...)`. Change only names, imports, or argument types proven different in 26.2; do not revert to legacy `GuiGraphics.render`.
- [ ] Keep the radial slice vertex order, `RenderPipelines.GUI`, `TextureSetup.noTexture()`, `VertexConsumer.addVertexWith2DPose`, and explicit bounds unless the 26.2 compiler requires a direct replacement.
- [ ] Keep `KeyboardHandler` on the client tick event and `MouseButtonEvent` for synthetic left-selection. If event accessors changed, update only the accessor and recompile after each API group.

### Task 4: Make key-action and release-selection semantics explicit

**Files:** `common/src/main/java/com/girafi/minemenu/data/click/ClickActionKey.java`, `common/src/main/java/com/girafi/minemenu/data/json/ClickActionSerializer.java`, `common/src/main/java/com/girafi/minemenu/helper/KeyboardHandlerHelper.java`, `common/src/main/java/com/girafi/minemenu/gui/RadialMenuScreen.java`

- [ ] Make toggle state instance-owned: `public final boolean toggle;` and assign it only in the constructor. Keep JSON `{ "key": ..., "toggle": ... }`; remove editor writes to `ClickActionKey.toggle`.
- [ ] Replace `private static final List<KeyMapping> FIRED_KEYS` with `private static final Set<KeyMapping> FIRED_KEYS = new LinkedHashSet<>();` so one physical mapping has one pending release. `fireKey` adds and presses; the next eligible tick releases once and clears the set. `toggleKey` never enters it.
- [ ] Preserve the open-key transition as the sole edge trigger. In hold mode, `releaseToSelect` selects exactly once on down-to-up; in toggle mode, preserve the current second-press close behavior and apply selection only when configured. Empty slots close without firing.
- [ ] Re-run `./gradlew-curl --no-daemon :common:compileJava :neoforge:compileJava`, `git diff --check`, and inspect the diff for static toggle state or duplicate pending releases.

### Task 5: Final build and handoff report

**Files:** only paths changed by Tasks 2–4

- [ ] Run `./gradlew-curl --no-daemon :common:build :neoforge:build`; report the exact task and unresolved coordinate if beta dependencies prevent completion.
- [ ] Run `git status --short --branch`, `git diff --name-status origin/master...HEAD`, and `git diff --check origin/master...HEAD`. Confirm all changed paths are inside `/Users/nkanf/compat-lab/mine-menu` and no outside deletion occurred.
- [ ] Report clone state, baseline/final commits, changed files, build commands/results, GUI extractor/input/render findings, key/release semantics, and remaining beta/dependency/client-runtime risks.
