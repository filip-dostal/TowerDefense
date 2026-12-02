package io.github.filipdostal.towerdefense.tower;

public enum TowerType {
    TOWERTEST(250);

    final int value;
    TowerType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
