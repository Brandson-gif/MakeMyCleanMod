package com.orkai.module.modules.player;

import com.orkai.module.Module;
import com.orkai.module.setting.Setting;

public class ElytraMace extends Module {
    public ElytraMace() {
        super("ElytraMace", Category.PLAYER);
        addSetting(new Setting("AutoEquip", true));
        addSetting(new Setting("AutoLaunch", true));
        addSetting(new Setting("MidAirMace", true));
        addSetting(new Setting("AutoThermal", true));
        addSetting(new Setting("BoostHeight", 120.0, 40.0, 256.0));
        addSetting(new Setting("ReturnMode", "Elytra"));
        addSetting(new Setting("HoverAtTarget", true));
        addSetting(new Setting("SlamDelay (ms)", 200));
    }
}