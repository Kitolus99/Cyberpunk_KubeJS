package com.cyberpunk.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public class CyberpunkKubeJSPlugin extends KubeJSPlugin {

    private final CyberwareJS cyberware = new CyberwareJS();

    @Override
    public void registerBindings(BindingsEvent event) {
        // 将 global.cyberware 暴露给所有脚本类型（startup、server、client）
        event.add("cyberware", cyberware);
    }

    @Override
    public String toString() {
        return "Cyberpunk Cyberware KubeJS Integration";
    }
}
