package com.orkai.module.modules.player;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class NoFall extends Module {
    public final Setting<String> Mode = addSetting(new Setting<>("Mode", "Packet", "Packet", "Motion"));
    public NoFall() { super("NoFall", Category.PLAYER); }
}
```