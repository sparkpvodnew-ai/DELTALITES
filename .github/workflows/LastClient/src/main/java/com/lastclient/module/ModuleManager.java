package com.lastclient.module;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();
    public final Module watermark;
    public final Module arrayList;

    public ModuleManager() {
        all.add(new KillAura());
        all.add(new TriggerBot());
        all.add(new Sprint());

        watermark = new Toggle("Watermark", "Надпись LastClient на экране");
        arrayList = new Toggle("ArrayList", "Список модулей справа");
        watermark.enabled = true;
        arrayList.enabled = true;
        all.add(watermark);
        all.add(arrayList);
    }

    public List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : all) if (m.category == c) out.add(m);
        return out;
    }

    public void onTick(MinecraftClient mc) {
        for (Module m : all) {
            if (m.enabled) m.onTick(mc);
        }
    }

    /** Простой переключатель для HUD-настроек. */
    private static class Toggle extends Module {
        Toggle(String name, String desc) {
            super(name, desc, Category.VISUAL, -1);
            this.hidden = true;
        }
    }
}
