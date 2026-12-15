package com.orkai.module.modules.render;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class NameTags extends Module {
    public NameTags() {
        super("NameTags", Category.RENDER);
        addSetting(new Setting("Scale", 1.0, 0.5, 2.0));
    }
}