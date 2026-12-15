package com.orkai.module.modules.render;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class ESP extends Module {
    public ESP() {
        super("ESP", Category.RENDER);
        addSetting(new Setting("Players", true));
        addSetting(new Setting("Boxes", true));
        addSetting(new Setting("Tracers", true));
        addSetting(new Setting("Names", true));
        addSetting(new Setting("Health", true));
        addSetting(new Setting("Distance", true));
        addSetting(new Setting("Fill Opacity", 0.15f, 0.0f, 1.0f));
    }
}