# 更新日志

## 1.2.0

### 修复

- **Elytra Slot 启动崩溃修复**：`compat.ElytraSlotPlatformMixin` 直接注入 `ForgeElytraPlatform`，而 Elytra Slot 自己的 Mixin 插件会在准备阶段提前加载该平台类，导致启动时抛出 `MixinTargetAlreadyLoadedException`（`target ... was loaded too early`）。本版本改为在较晚加载的 `ElytraSlotCommonMod.canFly` 返回阶段纠正失效鞘翅的飞行判定，不再引用提前加载的平台实现类。
- **可选兼容隔离**：把所有可选模组兼容 Mixin 拆分到 `apollyon_doom_shield.compat.mixins.json`，并将该配置设为 `required: false`；可选 Mixin 同时标记 `@Pseudo`。单个可选目标不匹配、版本变化或被提前加载时只记录警告并跳过该兼容项，不会中止游戏启动。

### 变更

- **饰品失效保留：直接读取路径补全**：为 L2 Hostility、Elytra Slot、Celestial Artifacts、Blessing of Pandora、Icy L2Hostility Small Extra、The Long Travail 中绕过 `findFirstCurio` / `findCurios` 的直接槽位扫描加入兼容处理；同时覆盖 L2 Damage Tracker 的图腾查询路径（影响 Curse of Pandora 与 Celestial Artifacts 的图腾类饰品）。
- **动态属性同步**：末日阶段开始/结束、开关切换或保护名单变化时，主动移除或恢复失效饰品的普通 Curios 属性修饰符，不再依赖 Curios 仅在物品变化时重建属性。`SlotAttribute` 栏位修饰符与 handler 上的直接栏位修饰符继续保留。
- **直接属性与套装效果**：Artifacts 与 L2 Artifacts 在进入/离开失效状态时执行对应的装备/卸下回调，确保直接写入玩家属性的加成与套装效果同步失效和恢复。
- **额外栏位保留**：旅行家帽子（Enigmatic Enhance）、苦旅（The Long Travail）及其 Sea in a Bottle、Pandora 祝福的额外栏位在饰品失效期间不收缩；Curse of Pandora 诅咒物品通过临时 Token / SlotAdder 增加的栏位也会保留，直到物品真正被移除。

### 兼容性与其他

- 核心 Curios / RevelationFix Mixin 仍位于必需配置中，核心功能继续正常工作。
- 网络协议未变更，仍为协议 2；客户端与服务端都需要使用 1.2.0。
- 仍只影响名单外、原本会被收走的 Curios 饰品；名单内和保护名单内物品保持原有规则。

### English

- **Elytra Slot startup crash fix**: `compat.ElytraSlotPlatformMixin` injected into `ForgeElytraPlatform`, but Elytra Slot's own mixin plugin initializes that platform service during mixin preparation, causing `MixinTargetAlreadyLoadedException` (`target ... was loaded too early`). This build corrects `ElytraSlotCommonMod.canFly`'s result for inert elytra at return time instead, without referencing the early-loaded platform implementation.
- **Optional compatibility isolation**: all optional-mod compatibility mixins now live in `apollyon_doom_shield.compat.mixins.json` with `required: false`, and optional mixins are marked `@Pseudo`. If one optional target is missing, changes version, or is loaded too early, only a warning is logged and that compatibility piece is skipped; game startup is not aborted.
- **Inert-curio retention: direct scan coverage**: added compatibility for direct Curios stack scans in L2 Hostility, Elytra Slot, Celestial Artifacts, Blessing of Pandora, Icy L2Hostility Small Extra and The Long Travail; the shared L2 Damage Tracker totem lookup is covered as well (Curse of Pandora and Celestial Artifacts totem curios).
- **Dynamic attribute sync**: ordinary Curios attribute modifiers are removed/re-applied when the Doom state, toggle or protection list changes, instead of relying on Curios rebuilding them only when the stack changes. `SlotAttribute` and direct slot-handler modifiers remain untouched.
- **Direct attributes and set effects**: Artifacts and L2 Artifacts receive equip/unequip callbacks when their inert state changes, keeping directly applied attributes and artifact set effects in sync.
- **Extra slots**: the extra slots from the Traveler Hat (Enigmatic Enhance), The Long Travail / Sea in a Bottle and Pandora blessings stay active while the item is inert; slot modifiers added by Curse of Pandora curse items through their short-lived Token / SlotAdder system are preserved until the item is actually removed.
- Core Curios / RevelationFix mixins remain in the required config, so core behavior still works.
- Network protocol unchanged (still protocol 2); both client and server must use 1.2.0.

## 1.1.3

### 修复

- 修复打开原版或 Controlling 的按键绑定界面时，`KeyBindsListMixin` 在 Mixin 处理器内对 `KeyMapping[]` 调用 `clone()`，导致 Mixin 0.8.5 对数组类型解析失败并抛出空指针、客户端崩溃的问题。改用 `Arrays.copyOf`，不改变隐藏分类和按键的逻辑。

### 兼容性与其他

- 网络协议未变更，仍为协议 2；客户端与服务端都需要使用 1.1.3。

### English

- Fixed a client crash when opening the vanilla or Controlling key bind screen: `KeyBindsListMixin` called `clone()` on a `KeyMapping[]` inside a mixin handler, which made Mixin 0.8.5 fail while resolving the array type with an NPE. Replaced it with `Arrays.copyOf`; the key bind hiding behavior is unchanged.
- Network protocol unchanged (still protocol 2); both client and server must use 1.1.3.

## 1.1.2

### 变更

- **饰品失效保留：栏位属性白名单**：在末日阶段保留饰品时，饰品提供的增加或调整饰品栏位效果（Curios `SlotAttribute`）不再随其他属性一起被清除，会保持正常生效。通过饰品自身属性/NBT 添加的栏位，以及 `addTransientSlotModifiers` / `addPermanentSlotModifiers` 添加的栏位都会保留，避免缩栏位时把额外栏位中的饰品挤出。普通属性加成、tick、查询与特殊能力仍按原逻辑失效。

### 兼容性与其他

- 网络协议未变更，仍为协议 2；客户端与服务端都需要使用 1.1.2。

### English

- **Inert-curio retention: slot-attribute whitelist**: When curios are retained during the Apollyon Doom phase, their slot-increasing or slot-adjusting effects (`SlotAttribute`) no longer get cleared with the other attributes. Slot modifiers from item attributes/NBT and from `addTransientSlotModifiers` / `addPermanentSlotModifiers` all remain active, preventing slot shrinkage from ejecting items. Normal attribute bonuses, ticking, queries and special abilities remain disabled as before.
- Network protocol unchanged (still protocol 2); both client and server must use 1.1.2.

## 1.1.0

### 新功能

- **饰品失效保留**：管理界面下方新增开关。开启后，亚坡伦末日阶段本应被收走的 Curios 饰品不会离开饰品栏，而是暂时失效，等同于未佩戴；离开末日阶段后恢复。保护名单内物品不受影响。该开关按世界保存、客户端与服务端同步。
- **界面快捷键开关**：新增客户端配置 `ui.enableUiKeybind`（默认开启）。关闭后，按键绑定中的“亚坡伦末日屏蔽”分类和按键会被隐藏，按原快捷键也不会打开界面；支持 Configured 配置界面和 Controlling 的隐藏分类机制。

### 修复

- 修复管理界面中“已添加”“未添加”标签页和“饰品失效保留”按钮被列表误判命中、导致误加/误删物品且按钮不响应的问题。

### 兼容性与其他

- 网络协议已升级到 2；客户端与服务端都需要更新到 1.1.0。
- 旧存档的“饰品失效保留”默认关闭，原有保护名单不变。
- 需要 Goety: Revelation（包含 RevelationFix 4.9+）和 Curios（由 Goety 依赖链提供）。

### English

- **Inert-curio retention**: a new toggle in the management screen keeps curios that would be confiscated during the Apollyon Doom phase in their slots, but temporarily disables their attributes and abilities as if they were not worn. Items on the protection list are unaffected. The setting is saved per world and synced.
- **UI key-bind toggle**: new client config `ui.enableUiKeybind` (default: on). When off, the “Apollyon Doom Shield” category and key entry are hidden from Controls and the key does nothing. Works with Configured and Controlling.
- Fixed clicks on the management screen’s “Added”, “Unadded” and “Inert Curios” buttons being consumed by list rows, which could add/remove an item instead of activating the button.
- Network protocol bumped to 2; both client and server must run 1.1.0.
