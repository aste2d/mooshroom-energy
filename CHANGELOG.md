# 2.0.0 — 2026-12-01

- Integrated the reviewed English, Simplified Chinese, Traditional Chinese and Japanese copy while retaining all 132 translation keys.
- Added the reviewed README cover, gallery artwork and mod icon.
- Retained all 56 hosted appearances and the existing recipes, nutrition and effects.
- Exact-version builds cover 13 releases from 1.21.4 through 26.3; 1.21.4 retains only vanilla-obtainable egg types.

# 2.0.0-rc.1

- Four-language item names, lore, advancements, command feedback and item-tag labels: English, Simplified Chinese, Traditional Chinese and Japanese.
- Refresh server-translated inventory and advancement text when a player changes language, preserving progress and anvil names.
- All 56 approved head textures are published and embedded, including the final three Sandwich textures.
- Separate builds from Minecraft 1.21.4 onward; exact validation and dependencies are in COMPATIBILITY.md. Minecraft 1.21.4 includes only vanilla-obtainable egg types.
- Older Polymer builds send placed-food head profiles when a chunk is sent, preserving the appearance after reconnecting.

# 2.0.0-preview.5 — published redraws and test-world fixes

- Published and embedded 53 of 56 approved head textures, verifying both head layers against the reviewed PNGs.
- Saved servings update their texture while retaining names, fillings and mixed potions.
- Both advancement tabs use moss. The author root is a plain golden carrot with the requested short description; Mooshroom Energy uses the Classic can head.
- `/effect clear` now stops drink particles and resets food/temperature timers, including when no vanilla effect remains. Clearing one named effect preserves those timers.
- The test-kitchen clear button also cancels its hunger-drain loops.

Pending texture publication: aste:sandwich_brown_egg_1, aste:sandwich_brown_egg_3, aste:sandwich_turtle_egg_3. Gameplay is present for all items.

# 2.0.0-preview.4 — shared author tab and collection routes

- Added the shared aste tab with a glinting golden carrot and loaded-project nodes.
- Added 18 Mooshroom inventory milestones with Chinese obtaining instructions and stable branch layout.
- Remembered all four Energy editions across separate acquisitions and reloads.
- Added public `/aste`, `/aste home` and `/trigger aste_home` homepage links to https://www.aste.uk.
- Added independent resource overlays for Apple Enchant, Food Balance, Mooshroom Energy and Miller’s Planet.
- Updated visible authorship to aste and included an interactive local advancement preview.

# 2.0.0-preview.3 — approved cafe collection

- Added 18 Sandwich variants; nutrition and use time sum one bread and the contained eggs.
- Added exact burger filling recipes, rare-egg duration multipliers and dragon-egg-count knockback immunity.
- Added full-saturation rewards, Pickles and Macaron reward windows, and the final snack recipes.
- Changed Potato Chips to two baked potatoes, paper and red dye with 10 hunger and 12 saturation.
- Kept potion ingredients private in Survival, restricted colored particles and finalized drink temperature rules.
- Added saved-item upgrades and mode-sensitive tooltips, plus the approved compact cafe display and README.
- Kept the 56 redrawn signed textures local at the author's request.

# 2.0.0-preview.2 — food and drink system

- Added 2-block placement, instant server mining and single-serving drops preserving complete food and potion data.
- Added six egg-specific burgers and selected snacks, with an expanded aste advancement branch.
- Restored Potato Chips: 2 paper + 2 baked potatoes, 4 hunger / 2 saturation, two absorption hearts for 120 seconds.
- Added dynamic Energy/cocktail recipes, simultaneous multi-potion mixing and container accounting.
- Added three Iced tiers, four frappes and four heated variants, with separate cooling, anti-ignition and warming timers.
- Updated legacy migration to apply current balance while retaining player customizations.
- Production skin recolors and publication are tracked separately in TEXTURES.md.

# 2.0.0-preview.1 — local Fabric preview

- Moved all 13 custom items into the `aste:` item namespace.
- Replaced the datapack's shared vanilla item bases with registered Fabric items, exposed to vanilla clients through Polymer.
- Kept the four drinks, burgers and fries meal's existing effects and appearances.
- Removed reach penalties and drinking remainders; retained stacks of 64.
- Restricted all food to players below full hunger; drinks remain usable at full hunger.
- Added six furnace recipes for fried eggs using the six selected textures. All eggs restore 4 hunger and 6 saturation in 0.8 seconds.
- Replaced raw eggs in burger recipes with exact common/rare fried-egg item tags.
- Added the `aste` advancement tab and explicit legacy-inventory migration.
- Targeted Minecraft 26.2. No other Minecraft versions are claimed by this build.
