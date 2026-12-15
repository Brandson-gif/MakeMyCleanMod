package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Step extends Module {
    public Step() {
        super("Step", Category.MOVEMENT);
        addSetting(new Setting("Height", 2.0, 1.0, 4.0));
    }
}