package com.orkai;

import com.orkai.module.*;
import com.orkai.module.modules.combat.*;
import com.orkai.module.modules.render.*;
import com.orkai.module.modules.player.*;
import com.orkai.module.modules.misc.*;
import com.orkai.module.modules.movement.*;
import com.orkai.module.setting.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Orkai Client — Main entry point for the client portion.
 * Mimics Prestige Client feature set with custom menu & style.
 */
public class OrkaiClient {

    private static OrkaiClient INSTANCE;
    private final List<Module> modules = new ArrayList<>();
    private String version = "1.0";
    private String mcVersion = "1.21.4";

    public OrkaiClient() {
        INSTANCE = this;
        registerModules();
    }

    public static OrkaiClient getInstance() {
        if (INSTANCE == null) INSTANCE = new OrkaiClient();
        return INSTANCE;
    }

    // ── Module Registration (Prestige-style feature parity) ──
    private void registerModules() {
        // ── Combat ──
        modules.add(new KillAura());
        modules.add(new Velocity());
        modules.add(new AutoClicker());
        modules.add(new Criticals());
        modules.add(new Reach());
        modules.add(new Hitbox());
        modules.add(new AutoTotem());
        modules.add(new AntiBot());

        // ── Player ──
        modules.add(new Sprint());
        modules.add(new NoFall());
        modules.add(new FastPlace());
        modules.add(new Scaffold());
        modules.add(new AutoFish());

        // ── Movement ──
        modules.add(new Fly());
        modules.add(new Speed());
        modules.add(new Jesus());
        modules.add(new Spider());
        modules.add(new NoSlow());
        modules.add(new Step());

        // ── Elytra (automatic mace/elytra mode) ──
        modules.add(new ElytraBot());

        // ── Render ──
        modules.add(new ESP());
        modules.add(new Nametags());
        modules.add(new FullBright());
        modules.add(new ChromaESP());
        modules.add(new Trajectories());

        // ── Misc ──
        modules.add(new BypassNetherPortal());
        modules.add(new AntiVoid());
        modules.add(new ChatFunctions());
    }

    // ── Getters ──
    public List<Module> getModules() { return modules; }

    public Module getModule(String name) {
        return modules.stream()
            .filter(m -> m.getName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
    }

    public Module getModule(Class<? extends Module> cls) {
        return modules.stream()
            .filter(m -> m.getClass().equals(cls))
            .findFirst().orElse(null);
    }

    public String getVersion() { return version; }
    public String getMcVersion() { return mcVersion; }
}
```