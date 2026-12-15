package com.orkai.module.modules.player;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Scaffold extends Module {
    public final Setting<Boolean> Tower = addSetting(new Setting<>("Tower", true));
    public final Setting<Boolean> KeepSprint = addSetting(new Setting<>("KeepSprint", true));
    public Scaffold() { super("Scaffold", Category.PLAYER); }
}
```