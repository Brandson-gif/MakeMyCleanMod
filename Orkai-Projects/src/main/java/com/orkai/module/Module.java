package com.orkai.module;

import java.util.ArrayList;
import java.util.List;

/**
 * Base module class — every feature extends this.
 */
public abstract class Module {
    private final String name;
    private final Category category;
    private boolean enabled = false;
    private final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    // ── Settings helper ──
    protected <T> Setting<T> addSetting(Setting<T> setting) {
        settings.add(setting);
        return setting;
    }

    // ── Lifecycle callbacks ──
    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    // ── Getters/Setters ──
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public List<Setting<?>> getSettings() { return settings; }

    public void setEnabled(boolean e) {
        if (enabled != e) {
            enabled = e;
            if (e) onEnable(); else onDisable();
        }
    }

    public void toggle() { setEnabled(!enabled); }

    // ── Category enum ──
    public enum Category {
        COMBAT("Combat"),
        PLAYER("Player"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        MISC("Misc"),
        ELYTRA("Elytra");

        private final String display;
        Category(String d) { display = d; }
        public String getDisplay() { return display; }
    }
}
```