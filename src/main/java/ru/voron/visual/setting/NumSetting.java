package ru.voron.visual.setting;

public class NumSetting extends Setting {
    public double value;
    public final double min, max, step;
    public NumSetting(String name, double value, double min, double max, double step) {
        super(name);
        this.value = value; this.min = min; this.max = max; this.step = step;
    }
    public String display() {
        return step >= 1 ? String.valueOf((int) value) : String.format("%.1f", value);
    }
}
