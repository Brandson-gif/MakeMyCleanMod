package com.orkai.module.modules.combat;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

/**
 * KillAura — auto attacks nearby entities with configurable range, speed,
 * priorities, and rotation style. Prestige-style with custom bypasses.
 */
public class KillAura extends Module {
    public final Setting<Double> range = addSetting(new Setting<>("Range", 4.0));
    public final Setting<Double> CPS = addSetting(new Setting<>("CPS", 12.0));
    public final Setting<String> Priority = addSetting(new Setting<>("Priority", "Health", "Health", "Distance", "Angle", "Armor"));
    public final Setting<String> Rotation = addSetting(new Setting<>("Rotation", "Smooth", "Smooth", "Snap", "KeepSprint"));
    public final Setting<Boolean> PlayersOnly = addSetting(new Setting<>("PlayersOnly", true));
    public final Setting<Boolean> ViaBypass = addSetting(new Setting<>("Bypasses", true));
    public final Setting<Boolean> NoMiss = addSetting(new Setting<>("NoMiss", true));

    public KillAura() { super("KillAura", Category.COMBAT); }
}
```