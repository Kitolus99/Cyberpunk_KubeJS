# Cyberpunk_KubeJS API 文档

Cyberpunk_KubeJS 是为「Cyberpunk 义体系统」提供 KubeJS 脚本支持的附属模组。
本文件只描述脚本可用的 API 接口，方便编写和维护 KubeJS 脚本。

---

## 全局对象

在 KubeJS 中，本模组会注册一个全局对象：

- 全名：`global.cyberware`
- 常用写法：脚本里可以直接写 `cyberware`

所有下面的方法都挂在这个对象上，例如：`cyberware.register(...)`。

---

## 数据结构说明

### 义体数据对象 `data`

用于 `cyberware.register(id, data)` 的第二个参数，典型结构：

```js
{
  slot_type: "hand",    // 插槽类型 ID
  modification: 12.5,    // 改造值
  resource: 4.0,         // 资源消耗
  disorder: 1.5,         // 紊乱值
  tier: "rare"          // 义体稀有度 ID
}
```

字段说明：

- `slot_type: string`
  - 义体安装的插槽类型 ID。
  - 具体可用 ID 由主模组 Cyberpunk 的 `CyberwareSlotType` 定义（例如：`"hand"` 等）。

- `modification: number | string`
  - 改造值，可写为数字或可解析为数字的字符串。

- `resource: number | string`
  - 资源消耗，同样支持数字或字符串。

- `disorder: number | string`
  - 紊乱值，同样支持数字或字符串。

- `tier: string`
  - 义体稀有度 ID。
  - 具体可用 ID 由主模组的 `CyberwareTier` 定义（例如：`"common"`、`"rare"` 等）。

---

## API 列表

### `cyberware.register(id, data)`

**功能**：

- 使用给定物品 ID 注册一条义体数据。

**参数**：

- `id: string | ResourceLocation | Item`
  - 最常用写法是物品 ID 字符串，例如：`"minecraft:netherite_sword"`。

- `data: object`
  - 上面「义体数据对象」一节中描述的结构。

**返回值**：

- 无（`void`）。

---

### `cyberware.unregister(id)`

**功能**：

- 注销之前通过脚本为某个物品注册的义体数据。

**参数**：

- `id: string | ResourceLocation | Item`

**返回值**：

- 无（`void`）。

---

### `cyberware.clear()`

**功能**：

- 清空当前运行时所有通过脚本注册的义体数据。
- 常用于 `/reload` 流程中，先清空再由脚本重新完整注册一遍。

**参数**：

- 无。

**返回值**：

- 无（`void`）。

---

### `cyberware.is(idOrItem)`

**功能**：

- 判断给定物品当前是否被视为「义体」。

**参数**：

- `idOrItem: string | ResourceLocation | Item`

**返回值**：

- `boolean`：是义体则为 `true`，否则为 `false`。

---

### `cyberware.get(idOrItem)`

**功能**：

- 获取给定物品对应的义体数据快照（普通 JS 对象）。

**参数**：

- `idOrItem: string | ResourceLocation | Item`

**返回值**：

- 若未注册义体：`null`
- 若已注册义体：包含以下字段的对象：

```js
{
  item: "modid:item_name",          // 物品 ID 字符串
  slot_type: "hand",                // 插槽类型 ID
  modification: 12.5,
  resource: 4.0,
  disorder: 1.5,
  tier: "rare",                     // 义体稀有度 ID
  effective_modification: 12.5,      // 实际生效的改造值（由主模组计算）
  effective_resource: 4.0,           // 实际生效的资源消耗
  effective_disorder: 1.5            // 实际生效的紊乱值
}
```

---

### `cyberware.list()`

**功能**：

- 返回当前所有已注册义体的数据列表。

**参数**：

- 无。

**返回值**：

- `Array<object>`：每一项结构与 `cyberware.get(...)` 返回的对象相同。

---

### `cyberware.forSlot(slot)`

**功能**：

- 返回与指定插槽类型匹配的所有义体数据列表。

**参数**：

- `slot: string | CyberwareSlotType`
  - 一般脚本里使用插槽 ID 字符串，例如：`"hand"`。

**返回值**：

- `Array<object>`：结构与 `cyberware.get(...)` 返回值相同。
- 若提供的插槽无效，则返回空数组。

---

### `cyberware.slotTypes()`

**功能**：

- 返回所有可用插槽类型的枚举名与 ID 对应关系。

**参数**：

- 无。

**返回值**：

- `Record<string, string>`：键为 `CyberwareSlotType` 的枚举名，值为实际插槽 ID。

示例：

```js
const types = cyberware.slotTypes()
// types.HAND 可能等于 "hand"（具体值视主模组实现而定）
```

---

### `cyberware.tiers()`

**功能**：

- 返回所有义体稀有度的枚举名与 ID 对应关系。

**参数**：

- 无。

**返回值**：

- `Record<string, string>`：键为 `CyberwareTier` 的枚举名，值为实际稀有度 ID。

示例：

```js
const tiers = cyberware.tiers()
// tiers.RARE 可能等于 "rare"（具体值视主模组实现而定）
```

---

## 简单脚本示例

下面是一个综合示例，展示了注册义体、判断、以及按插槽列出义体的常见用法：

```js
// 为下界合金剑注册一条义体数据
cyberware.register('minecraft:netherite_sword', {
  slot_type: 'hand',
  modification: 12.5,
  resource: 4.0,
  disorder: 1.5,
  tier: 'rare'
})

// 判断是否为义体
console.log('是否为义体：', cyberware.is('minecraft:netherite_sword'))

// 获取具体义体数据
const data = cyberware.get('minecraft:netherite_sword')
console.log('义体数据：', data)

// 列出所有手部义体
const handCyberware = cyberware.forSlot('hand')
console.log('手部义体数量：', handCyberware.length)
```
