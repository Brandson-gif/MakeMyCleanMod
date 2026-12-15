package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Velocity extends Module {
    public final Setting<Double> Horizontal = addSetting(new Setting<>("Horizontal", 0.0));
    public final Setting<Double> Vertical = addSetting(new Setting<>("Vertical", 0.0));
    public final Setting<Boolean> FullyReset = addSetting(new Setting<>("ResetVelocity", true));

    public Velocity() { super("Velocity", Category.COMBAT); }
}
```