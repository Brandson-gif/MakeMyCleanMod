package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Reach extends Module {
    public final Setting<Double> Distance = addSetting(new Setting<>("Distance", 3.4));

    public Reach() { super("Reach", Category.COMBAT); }
}
```