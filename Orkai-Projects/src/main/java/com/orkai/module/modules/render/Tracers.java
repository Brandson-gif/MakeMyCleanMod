package com.orkai.module.modules.render;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Tracers extends Module {
    public Tracers() {
        super("Tracers", Category.RENDER);
        addSetting(new Setting("FromCenter", true));
    }
}