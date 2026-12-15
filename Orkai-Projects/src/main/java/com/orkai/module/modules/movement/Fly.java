package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Fly extends Module {
    public Fly() {
        super("Fly", Category.MOVEMENT);
        addSetting(new Setting("Speed", 2.0, 0.5, 5.0));
        addSetting(new Setting("Ground Skip", false));
    }
}