package com.orkai.module.modules.render;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Chams extends Module {
    public Chams() {
        super("Chams", Category.RENDER);
        addSetting(new Setting("Players", true));
        addSetting(new Setting("Fill Opacity", 0.4f, 0.0f, 1.0f));
        addSetting(new Setting("Visible Color", "#FF5555"));
        addSetting(new Setting("Hidden Color", "#5555FF"));
    }
}