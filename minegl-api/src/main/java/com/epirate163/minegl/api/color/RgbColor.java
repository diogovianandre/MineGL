package com.epirate163.minegl.api.color;

public record RgbColor(int red, int green, int blue) {
    public static final RgbColor BLACK = new RgbColor(0, 0, 0);
    public static final RgbColor WHITE = new RgbColor(255, 255, 255);
    public static final RgbColor RED = new RgbColor(255, 0, 0);
    public static final RgbColor GREEN = new RgbColor(0, 255, 0);
    public static final RgbColor BLUE = new RgbColor(0, 0, 255);

    public RgbColor {
        if (red < 0 || green < 0 || blue < 0 || red > 255 || green > 255 || blue > 255) {
            throw new IllegalArgumentException("RGB values must be between 0 and 255 (inclusive).");
        }
    }

    public RgbColor multiply(float intensity) {
        if (!Float.isFinite(intensity) || intensity < 0 || intensity > 1) {
            throw new IllegalArgumentException("Intensity must be finite and between 0 and 1.");
        }

        return new RgbColor(
                Math.round(red * intensity),
                Math.round(green * intensity),
                Math.round(blue * intensity)
        );
    }
}
