package com.lastclient.module;

import net.minecraft.client.MinecraftClient;

public abstract class Module {
    public final String name;
    public final String desc;
    public final Category category;
    public int key;
    public boolean enabled = false;
    public boolean hidden = false;   // не показывать в списке справа
    public boolean keyWasDown = false;
    public float anim = 0f;          // анимация переключателя в меню

    public Module(String name, String desc, Category category, int key) {
        this.name = name;
        this.desc = desc;
        this.category = category;
        this.key = key;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
}
