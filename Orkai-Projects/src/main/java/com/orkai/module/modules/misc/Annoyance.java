package com.orkai.module.modules.misc;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Annoyance extends Module {
    public Annoyance() {
        super("Annoyance", Category.MISC);
        addSetting(new Setting("Team Kill", true));
    }
}