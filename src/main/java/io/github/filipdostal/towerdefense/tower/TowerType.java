package io.github.filipdostal.towerdefense.tower;

public enum TowerType {
    GROUND(250, 40.0, 200.0, 20, 60),
    FIRE(250, 40.0, 200.0, 20, 60),
    WATER(250, 40.0, 200.0, 20, 60);

    public final int price;
    public final double size;
    public final double range;
    public final int damage;
    public final int cooldownMax;

    TowerType(int price, double size, double range, int damage, int cooldownMax) {
        this.price = price;
        this.size = size;
        this.range = range;
        this.damage = damage;
        this.cooldownMax = cooldownMax;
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
