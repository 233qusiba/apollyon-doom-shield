# 更新日志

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
