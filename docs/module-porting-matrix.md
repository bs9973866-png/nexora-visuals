# NEXRA module porting matrix

This inventory records feature names present in the user-provided archive as a scope checklist. It is not copied implementation code. Every NEXRA implementation is written independently and reviewed for current Fabric 1.21.11 APIs, user privacy, server rules, and safe handling of credentials.

Status legend:
- **Implemented in NEXRA** — independently implemented and registered in the current branch.
- **Existing foundation** — a related NEXRA system exists, but parity and runtime behavior still need review.
- **Pending** — not yet ported; do not treat as available functionality.

## Player (10)

| Source feature | NEXRA status |
|---|---|
| AutoEat | Implemented in NEXRA — eats held main/offhand food at low hunger; no automatic inventory swapping |
| AutoSprint | Implemented in NEXRA — Auto Sprint |
| AutoSwap | Implemented in NEXRA — selects the fastest hotbar tool while mining a targeted block |
| FastExp | Implemented in NEXRA — live XP level and progress HUD |
| HealHelper | Implemented in NEXRA — low-health warning with golden-apple inventory count |
| ItemScroller | Implemented in NEXRA — Shift + mouse wheel quick-moves the hovered inventory stack |
| LockSlot | Implemented in NEXRA — locks the selected hotbar slot until disabled |
| QuickRespawn | Implemented in NEXRA — one-shot respawn request on the death screen |
| ShiftTap | Existing foundation — Auto Sprint and sprint-state helpers are present; tap timing pending |
| TapeMouse | Pending — automatic mouse clicking needs server-rule and anti-cheat review |

## Render and visual (67)

| Source feature | NEXRA status |
|---|---|
| Ambience | Implemented in NEXRA — subtle local violet ambience tint |
| Animations | Existing foundation — animation synchronization exists; parity pending |
| ArmorDurabilityTag | Implemented in NEXRA — armor piece and durability HUD |
| ArmorNotifier | Implemented in NEXRA — threshold alerts for equipped armor durability |
| AspectRatio | Implemented in NEXRA — optional 16:9 cinematic letterboxing |
| BlockOverlay | Implemented in NEXRA — targeted block name and coordinates HUD |
| Cape | Implemented in NEXRA — original NEXRA cape |
| ChangeHand | Implemented in NEXRA — temporarily switches the main hand to left and restores the prior setting |
| ClickGui | Existing foundation — NEXRA Click GUI |
| Cooldowns | Implemented in NEXRA — live attack cooldown percentage HUD |
| Cosmetics | Existing foundation — NEXRA cape, hat, halo, orbitals, custom model and name tags; full catalogue/parity pending |
| Crosshair | Existing foundation — NEXRA custom crosshair |
| Cubes | Implemented in NEXRA — floating 3D accent cubes around the local player |
| CustomHand | Existing foundation — view-model controls; parity pending |
| CustomHitBox | Implemented in NEXRA — visual-only entity hitbox outlines; collision and reach are unchanged |
| CustomModels | Implemented in NEXRA — original wireframe NEXRA monogram cosmetic above the local player |
| CustomWorld | Existing foundation — world tweaks and local weather |
| EffectRemind | Implemented in NEXRA — active potion-effect count HUD |
| Emotions | Implemented in NEXRA — local wave/heart/spark emote commands with particle feedback |
| Firefly | Implemented in NEXRA — lightweight ambient accent particles around the local player |
| FogBlur | Existing foundation — fog and post-processing controls; parity pending |
| FrameESP | Implemented in NEXRA — cached item-frame outline ESP |
| FriendLabels | Implemented in NEXRA — friend badge prefix in player name tags |
| FriendMarkers | Implemented in NEXRA — world-space guide lines to saved friends |
| FriendScreen | Implemented in NEXRA — friend manager screen with add/remove/list controls |
| Gamma | Implemented in NEXRA — temporary client-side maximum brightness with restoration |
| GuiCustomized | Existing foundation — NEXRA theme and appearance settings |
| Hands | Existing foundation — view-model controls |
| Hats | Implemented in NEXRA — original violet 3D top-hat cosmetic above the local player |
| Halo | Implemented in NEXRA — original floating violet/gold halo cosmetic |
| Orbitals | Implemented in NEXRA — animated violet orbital rings around the local player |
| HitBubbles | Implemented in NEXRA — small violet burst at player-initiated entity attacks |
| HitColor | Implemented in NEXRA — changes the custom crosshair accent when targeting an entity |
| HitCounter | Implemented in NEXRA — local counter for player-initiated entity attacks |
| HitRange | Implemented in NEXRA — live crosshair hit-distance HUD |
| Hud | Existing foundation — NEXRA HUD and editor |
| ItemHelper | Implemented in NEXRA — held-item name, count and durability HUD |
| ItemPhysic | Implemented in NEXRA — stable dropped-item rendering with vanilla bob offset removed |
| JumpCircle | Existing foundation — jump circles |
| Karaoke | Existing foundation — World Lyrics supports user-supplied lyric text; audio sync is not ported |
| KillEffect | Implemented in NEXRA — violet particle burst on client-observed entity death |
| MainMenu | Existing foundation — NEXRA branded main menu overlay; full redesign pending |
| Markers | Implemented in NEXRA — persistent local waypoints |
| MeteorFly | Pending — movement automation requires server-rule and anti-cheat review |
| NameTag | Implemented in NEXRA — NEXRA name tags |
| NoFluids | Implemented in NEXRA — cancels local fluid surface rendering when enabled |
| NoRender | Existing foundation — NEXRA No Particles suppresses particle rendering; other render filters pending |
| Optimization | Existing foundation — NEXRA performance controls |
| Particles | Existing foundation — NEXRA particle system |
| PingMarker | Implemented in NEXRA — temporary 60-second world ping via /nexra ping |
| PotionHighlight | Implemented in NEXRA — active effect names, levels and remaining time |
| Prediction | Implemented in NEXRA — local trajectory preview for player-owned projectiles |
| Saturation | Implemented in NEXRA — live saturation and hunger HUD |
| Scoreboard | Implemented in NEXRA — custom player/world/position/FPS/ping status board |
| SeeInvisible | Implemented in NEXRA — renders invisible entities to the local player only |
| ShulkerPreview | Implemented in NEXRA — held container contents preview with item names and counts |
| SpeechBubbles | Implemented in NEXRA — local timed speech bubble command and HUD panel |
| Split | Existing foundation — vanilla stack splitting and Item Scroller quick-move; custom split workflow pending |
| SwingAnimation | Existing foundation — swing animation controls |
| TargetESP | Existing foundation — NEXRA target ESP |
| TimeChanger | Existing foundation — world time presets |
| TntTimer | Implemented in NEXRA — nearby primed TNT fuse and distance HUD |
| Trails | Implemented in NEXRA — local movement trail with bounded history and render-time lines |
| TrapTimer | Implemented in NEXRA — local trap detection and elapsed-time HUD |
| ViewModel | Existing foundation — NEXRA view-model controls |
| Wave | Implemented in NEXRA — periodic expanding ground wave rings |
| WorldLines | Implemented in NEXRA — world-space lines from the player to saved local markers |
| WorldLyrics | Implemented in NEXRA — timed user-supplied lyric text overlay; no bundled lyrics or audio |
| Zoom | Implemented in NEXRA — reversible client FOV zoom with restoration |

## Miscellaneous and server utilities (32)

| Source feature | NEXRA status |
|---|---|
| AhResell | Pending — requires independent design and server-policy review |
| AnarchyFinder | Pending — requires independent design and server-policy review |
| AucSearch | Pending — requires independent design and server-policy review |
| AutoEvent | Pending — event providers must be public/authorized; no embedded credentials |
| AutoLogin | Pending — credentials must use an approved secure vault; no plaintext storage or copied source secrets |
| AutoMessage | Existing foundation — Macros provides manual, user-triggered chat messages; automatic messaging is intentionally not included |
| AutoReconnect | Implemented in NEXRA — retries the last server up to two times with a five-second delay |
| AutoResell | Pending — requires independent design and server-policy review |
| ChatHelper | Implemented in NEXRA — local coordinate/dimension/help commands and clipboard support |
| ChestSorter | Existing foundation — Item Scroller supports quick-move; full chest sorting pending |
| ClanInvest | Pending — requires independent design and server-policy review |
| CustomSword | Existing foundation — ViewModel and Swing Animation cover sword presentation; custom sword model pending |
| Events | Implemented in NEXRA — local persistent event list and HUD panel; external providers remain optional |
| FakePlayer | Implemented in NEXRA — local-only dummy player entity for visual testing; no server packets |
| FastLabel | Existing foundation — NEXRA name tags and Friend Labels; optimized label modes pending |
| FreeFPS | Implemented in NEXRA — raises the local FPS cap and restores the previous setting |
| Freelook | Implemented in NEXRA — independent camera yaw/pitch while player rotation stays fixed |
| FTHelper | Pending — server-specific integration must use authorized public interfaces |
| Globals | Implemented in NEXRA — local dimension, coordinates, biome and player-count HUD |
| HWHelper | Pending — server-specific integration must use authorized public interfaces |
| InventoryManager | Implemented in NEXRA — inventory capacity, stack count and offhand status HUD |
| Joiner | Existing foundation — Auto Reconnect and local connection helpers; auto-join flow pending |
| Macros | Implemented in NEXRA — named, user-triggered chat message macros with local persistence |
| Mines | Pending — server-specific integration must use authorized public interfaces |
| NoCapsLock | Implemented in NEXRA — local lowercase chat input when enabled |
| PickUpLogger | Implemented in NEXRA — local pickup toast with item name and amount |
| Protect | Implemented in NEXRA — health, armor and totem status panel with low-health warning |
| PvPSafe | Implemented in NEXRA — low-health warning when other players are nearby |
| ServerPackUnlocker | Pending — requires compatibility and server-policy review |
| StreamerMode | Existing foundation — masks player names in NEXRA target and distance HUD; full vanilla UI coverage pending |
| TotemTracker | Existing foundation — totem count HUD exists; parity pending |
| Xeaklt | Pending — behavior requires review before any implementation |

### NEXRA HUD and world overlays already present

- Armor Status: equipped armor count and average remaining durability.
- Potion Status: active status-effect count.
- Direction HUD: cardinal heading derived from player yaw.
- Keystrokes: live WASD and jump key state display.
- Ping HUD, FPS Graph, Clock HUD, Biome HUD, Totem Counter, Item Durability, Low Health Alert, Weather HUD and Entity Distance.
- Tracers, Target Highlight and Frame ESP use cached world-space render data.

## Current implementation note

The branch currently includes previously documented NEXRA systems plus a functional Auto Sprint module. The inventory intentionally distinguishes a working foundation from complete parity. A row is not considered complete merely because a similarly named toggle exists in the GUI. Each pending item must receive an actual implementation or be explicitly documented as incompatible, unsafe, or dependent on unavailable/unauthorized services.
