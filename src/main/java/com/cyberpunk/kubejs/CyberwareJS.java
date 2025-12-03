package com.cyberpunk.kubejs;

import com.cyberpunk.api.CyberpunkAPI;
import com.cyberpunk.api.CyberwareData;
import com.cyberpunk.api.CyberwareSlotType;
import com.cyberpunk.api.CyberwareTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class CyberwareJS {

    // ---------------------------------------------------------------------
    // Registration
    // ---------------------------------------------------------------------

    /**
     * 使用给定物品 ID 注册一条义体数据。
     */
    @SuppressWarnings("unchecked")
    public void register(Object id, Object dataObject) {
        ResourceLocation rl = resolveId(id);
        if (rl == null || dataObject == null) {
            return;
        }

        if (!(dataObject instanceof Map<?, ?> map)) {
            return;
        }

        CyberwareData.Builder builder = new CyberwareData.Builder();

        Object slotTypeObj = map.get("slot_type");
        if (slotTypeObj instanceof String slotId) {
            CyberwareSlotType slotType = CyberwareSlotType.byId(slotId);
            if (slotType != null) {
                builder.slotType(slotType);
            }
        }

        builder.modification(toFloat(map.get("modification"), 0.0f));
        builder.resource(toFloat(map.get("resource"), 0.0f));
        builder.disorder(toFloat(map.get("disorder"), 0.0f));

        Object tierObj = map.get("tier");
        if (tierObj instanceof String tierId) {
            builder.tier(CyberwareTier.byId(tierId));
        }

        CyberwareData data = builder.build();
        CyberpunkAPI.registerCyberware(rl, data);
    }

    /**
     * 使用给定物品 ID 注销之前注册的义体数据。
     */
    public void unregister(Object id) {
        ResourceLocation rl = resolveId(id);
        if (rl != null) {
            CyberpunkAPI.unregisterCyberware(rl);
        }
    }

    /**
     * 清除所有在游戏运行时通过脚本注册的义体数据。
     * 通常用于 /reload 之后，由脚本重新完整注册一遍所有义体。
     */
    public void clear() {
        CyberpunkAPI.clearRegistry();
    }

    // ---------------------------------------------------------------------
    // Query helpers
    // ---------------------------------------------------------------------

    /**
     * 返回给定物品是否被视为义体。
     */
    public boolean is(Object idOrItem) {
        Item item = resolveItem(idOrItem);
        return item != null && CyberpunkAPI.isCyberware(item);
    }

    /**
     * 获取给定物品对应的义体数据快照（普通 JS 对象），
     * 若未注册任何义体，则返回 null。
     */
    public Map<String, Object> get(Object idOrItem) {
        Item item = resolveItem(idOrItem);
        if (item == null) {
            return null;
        }

        CyberwareData data = CyberpunkAPI.getCyberwareData(item);
        if (data == null) {
            return null;
        }

        ResourceLocation rl = ForgeRegistries.ITEMS.getKey(item);

        Map<String, Object> map = new LinkedHashMap<>();
        if (rl != null) {
            map.put("item", rl.toString());
        }

        map.put("slot_type", data.slotType().getId());
        map.put("modification", data.modification());
        map.put("resource", data.resource());
        map.put("disorder", data.disorder());
        map.put("tier", data.tier().getId());
        map.put("effective_modification", data.getEffectiveModification());
        map.put("effective_resource", data.getEffectiveResource());
        map.put("effective_disorder", data.getEffectiveDisorder());

        return map;
    }

    /**
     * 返回所有已注册义体的数据列表。
     */
    public List<Map<String, Object>> list() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ResourceLocation rl : CyberpunkAPI.getRegisteredCyberware()) {
            Item item = ForgeRegistries.ITEMS.getValue(rl);
            if (item != null) {
                Map<String, Object> data = get(item);
                if (data != null) {
                    list.add(data);
                }
            }
        }
        return list;
    }

    /**
     * 返回与指定插槽匹配的义体数据列表。
     * 插槽可以是字符串 ID（例如 "hand"）或 CyberwareSlotType。
     */
    public List<Map<String, Object>> forSlot(Object slot) {
        CyberwareSlotType slotType = resolveSlotType(slot);
        if (slotType == null) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Item item : CyberpunkAPI.getCyberwareForSlot(slotType)) {
            Map<String, Object> data = get(item);
            if (data != null) {
                list.add(data);
            }
        }

        return list;
    }

    // ---------------------------------------------------------------------
    // Slot / tier helpers exposed as simple maps
    // ---------------------------------------------------------------------

    /**
     * 返回一个枚举名 -> 插槽 ID 的映射。
     * 示例：cyberware.slotTypes().HAND === "hand"。
     */
    public Map<String, String> slotTypes() {
        Map<String, String> map = new LinkedHashMap<>();
        for (CyberwareSlotType type : CyberwareSlotType.values()) {
            map.put(type.name(), type.getId());
        }
        return map;
    }

    /**
     * 返回一个枚举名 -> 稀有度 ID 的映射。
     * 示例：cyberware.tiers().RARE === "rare"。
     */
    public Map<String, String> tiers() {
        Map<String, String> map = new LinkedHashMap<>();
        for (CyberwareTier tier : CyberwareTier.values()) {
            map.put(tier.name(), tier.getId());
        }
        return map;
    }

    // ---------------------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------------------

    private ResourceLocation resolveId(Object id) {
        if (id instanceof ResourceLocation rl) {
            return rl;
        }

        if (id instanceof String s) {
            return new ResourceLocation(s);
        }

        Item item = resolveItem(id);
        if (item != null) {
            return ForgeRegistries.ITEMS.getKey(item);
        }

        return null;
    }

    private Item resolveItem(Object obj) {
        if (obj instanceof Item item) {
            return item;
        }

        if (obj instanceof String s) {
            ResourceLocation rl = new ResourceLocation(s);
            return ForgeRegistries.ITEMS.getValue(rl);
        }

        // 可在此处扩展对其他脚本对象（例如 KubeJS 的 ItemStackJS） 的支持。
        return null;
    }

    private CyberwareSlotType resolveSlotType(Object obj) {
        if (obj instanceof CyberwareSlotType type) {
            return type;
        }

        if (obj instanceof String s) {
            return CyberwareSlotType.byId(s);
        }

        return null;
    }

    private float toFloat(Object value, float def) {
        if (value instanceof Number n) {
            return n.floatValue();
        }

        if (value instanceof String s) {
            try {
                return Float.parseFloat(s);
            } catch (NumberFormatException ignored) {
            }
        }

        return def;
    }
}
