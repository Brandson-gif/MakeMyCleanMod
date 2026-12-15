package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Jesus extends Module {
    public Jesus() {
        super("Jesus", Category.MOVEMENT);
        addSetting(new Setting("Walk On Water", true));
        addSetting(new Setting("Lava Walk", true));
    }
}