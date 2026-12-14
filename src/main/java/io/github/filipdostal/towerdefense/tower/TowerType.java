package io.github.filipdostal.towerdefense.tower;

public enum TowerType {
    GROUND(250, 40.0, 200.0, 20, 1),
    RAPID(400, 30.0, 200.0, 15, 0.5),
    ROCKET(400, 40.0, 200.0, 50, 5);

    public final int price;
    public final double size;
    public final double range;
    public final int damage;
    public final double cooldown;

    TowerType(int price, double size, double range, int damage, double cooldown) {
        this.price = price;
        this.size = size;
        this.range = range;
        this.damage = damage;
        this.cooldown = cooldown;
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
