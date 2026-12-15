package com.orkai.module.setting;

/**
 * Generic setting for modules (Boolean, Double, Mode, Color, etc.)
 */
public class Setting<T> {
    private final String name;
    private T value;
    private final T defaultValue;
    private final T[] modes; // for mode settings

    @SuppressWarnings("unchecked")
    public Setting(String name, T defaultValue, T... modes) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
        this.modes = modes;
    }

    public String getName() { return name; }
    public T getValue() { return value; }
    public T getDefaultValue() { return defaultValue; }
    public T[] getModes() { return modes; }

    public void setValue(T value) { this.value = value; }
    public void reset() { this.value = defaultValue; }

    public boolean isMode() { return modes != null && modes.length > 0; }

    public void cycleValue() {
        if (!isMode()) return;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(value)) {
                value = modes[(i + 1) % modes.length];
                return;
            }
        }
        value = modes[0];
    }
}
```