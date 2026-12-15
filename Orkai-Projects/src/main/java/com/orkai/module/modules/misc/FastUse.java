package com.orkai.module.modules.misc;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class FastUse extends Module {
    public FastUse() {
        super("FastUse", Category.MISC);
        addSetting(new Setting("Speed", 2.0, 1.0, 10.0));
    }
}