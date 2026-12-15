package com.orkai.module.modules.misc;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class AutoGG extends Module {
    public AutoGG() {
        super("AutoGG", Category.MISC);
        addSetting(new Setting("Message", "gg"));
        addSetting(new Setting("Delay (ticks)", 40));
    }
}