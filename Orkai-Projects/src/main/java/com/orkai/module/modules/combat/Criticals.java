package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class Criticals extends Module {
    public final Setting<String> Mode = addSetting(new Setting<>("Mode", "Packet", "Packet", "Motion", "Ground"));

    public Criticals() { super("Criticals", Category.COMBAT); }
}
```