package com.orkai.module.modules.movement;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Speed extends Module {
    public Speed() {
        super("Speed", Category.MOVEMENT);
        addSetting(new Setting("Mode", "Hop"));
        addSetting(new Setting("Hop Ticks", 2));
        addSetting(new Setting("Strafe", true));
    }
}