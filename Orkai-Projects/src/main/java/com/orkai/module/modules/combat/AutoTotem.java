package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class AutoTotem extends Module {
    public final Setting<Boolean> OffhandOnly = addSetting(new Setting<>("OffhandOnly", true));

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }
}
```