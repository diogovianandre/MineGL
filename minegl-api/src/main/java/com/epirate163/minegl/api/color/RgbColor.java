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

    public RgbColor multiply(double intensity) {
        if (!Double.isFinite(intensity) || intensity < 0) {
            throw new IllegalArgumentException("Intensity must be greater than 0.");
        }

        return new RgbColor(
                Math.clamp(Math.round(red * intensity), 0, 255),
                Math.clamp(Math.round(green * intensity), 0, 255),
                Math.clamp(Math.round(blue * intensity), 0, 255)
        );
    }

    public static RgbColor random() {
        return new RgbColor((int) Math.round(Math.random() * 256),
                (int) Math.round(Math.random() * 256),
                (int) Math.round(Math.random() * 256));
    }
}
