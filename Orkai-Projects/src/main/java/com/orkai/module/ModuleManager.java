package com.orkai.module;

import com.orkai.module.modules.combat.*;
import com.orkai.module.modules.movement.*;
import com.orkai.module.modules.player.*;
import com.orkai.module.modules.render.*;
import com.orkai.module.modules.misc.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // Combat
        modules.add(new KillAura());
        modules.add(new Velocity());
        modules.add(new AutoClicker());
        modules.add(new Criticals());
        modules.add(new Reach());
        modules.add(new Hitbox());
        modules.add(new AutoTotem());
        modules.add(new AntiBot());

        // Movement
        modules.add(new Fly());
        modules.add(new Speed());
        modules.add(new Step());
        modules.add(new LongJump());
        modules.add(new Jesus());
        modules.add(new NoSlow());
        modules.add(new SprintReset());
        modules.add(new ReverseStep());

        // Player
        modules.add(new Sprint());
        modules.add(new NoFall());
        modules.add(new FastPlace());
        modules.add(new Scaffold());
        modules.add(new AutoFish());
        modules.add(new ElytraMace());

        // Render
        modules.add(new ESP());
        modules.add(new FullBright());
        modules.add(new NoWeather());
        modules.add(new Chams());
        modules.add(new Tracers());
        modules.add(new NameTags());
        modules.add(new StorageESP());

        // Misc
        modules.add(new AutoGG());
        modules.add(new AutoLeave());
        modules.add(new FastUse());
        modules.add(new Blink());
        modules.add(new Annoyance());
        modules.add(new AutoPearl());
        modules.add(new BlinkDown());
    }

    public Module getByName(String name) {
        return modules.stream().filter(m -> m.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public List<Module> getModules() { return modules; }

    public List<Module> getCategory(Module.Category cat) {
        return modules.stream().filter(m -> m.getCategory() == cat).sorted(Comparator.comparing(Module::getName)).collect(Collectors.toList());
    }

    public List<Module> getEnabled() {
        return modules.stream().filter(Module::isEnabled).collect(Collectors.toList());
    }

    public void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }

    public void onRender(float tickDelta) {
        for (Module m : modules) {
            if (m.isEnabled()) m.onRender(tickDelta);
        }
    }
}