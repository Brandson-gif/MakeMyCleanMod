package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Hitbox extends Module {
    public final Setting<Double> Size = addSetting(new Setting<>("Size", 0.2));

    public Hitbox() { super("Hitbox", Category.COMBAT); }
}
```