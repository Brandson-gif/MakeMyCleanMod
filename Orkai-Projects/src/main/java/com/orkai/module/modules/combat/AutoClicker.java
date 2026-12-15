package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class AutoClicker extends Module {
    public final Setting<Double> MinCPS = addSetting(new Setting<>("MinCPS", 8.0));
    public final Setting<Double> MaxCPS = addSetting(new Setting<>("MaxCPS", 14.0));
    public final Setting<Boolean> WhileHeld = addSetting(new Setting<>("WhileHeld", false));

    public AutoClicker() { super("AutoClicker", Category.COMBAT); }
}
```