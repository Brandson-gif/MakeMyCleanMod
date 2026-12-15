package com.orkai.module.modules.misc;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class AutoPearl extends Module {
    public AutoPearl() {
        super("AutoPearl", Category.MISC);
        addSetting(new Setting("Health Below", 8.0, 1.0, 20.0));
        addSetting(new Setting("Only When Close", true));
    }
}