package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class LongJump extends Module {
    public LongJump() {
        super("LongJump", Category.MOVEMENT);
        addSetting(new Setting("Multiplier", 1.5, 1.0, 3.0));
    }
}