package io.github.filipdostal.towerdefense.tower;

public enum TowerType {
    GROUND("Ground tower", 250, 40.0, 200.0, 20, 1),
    RAPID("Rapid tower", 400, 30.0, 200.0, 15, 0.5),
    ROCKET("Rocket tower", 400, 40.0, 200.0, 50, 5);

    public final String displayName;
    public final int price;
    public final double size;
    public final double range;
    public final int damage;
    public final double cooldown;

    TowerType(String displayName, int price, double size, double range, int damage, double cooldown) {
        this.displayName = displayName;
        this.price = price;
        this.size = size;
        this.range = range;
        this.damage = damage;
        this.cooldown = cooldown;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPrice() {
        return price;
    }

    public double getRadius() {
        return size / 2;
    }

    public double getRange() {
        return range;
    }
}
