package com.orkai.module.modules.render;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class FullBright extends Module {
    public FullBright() {
        super("FullBright", Category.RENDER);
        addSetting(new Setting("Gamma", 10.0, 1.0, 16.0));
    }
}