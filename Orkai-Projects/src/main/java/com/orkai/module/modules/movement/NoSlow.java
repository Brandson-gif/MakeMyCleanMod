package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class NoSlow extends Module {
    public NoSlow() {
        super("NoSlow", Category.MOVEMENT);
        addSetting(new Setting("Soul Sand", true));
        addSetting(new Setting("Web", true));
        addSetting(new Setting("Bow", true));
    }
}