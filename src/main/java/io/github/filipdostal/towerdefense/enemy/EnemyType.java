package io.github.filipdostal.towerdefense.enemy;

import io.github.filipdostal.towerdefense.tower.TowerType;

public enum EnemyType {
    ELECTRIC(100, 60.0, 20, 40, 40, TowerType.GROUND),
    TANK(200, 30.0, 40, 50, 50, TowerType.RAPID),
    LAVA(100, 60.0, 20, 40, 40, TowerType.ROCKET);

    private final int health;
    private final double speed;
    private final int reward;
    private final int width;
    private final int height;
    public final TowerType weakness;

    EnemyType(int health, double speed, int reward, int width, int height, TowerType weakness) {
        this.health = health;
        this.speed = speed;
        this.reward = reward;
        this.width = width;
        this.height = height;
        this.weakness = weakness;
    }

    public int getHealth() {
        return health;
    }

    public double getSpeed() {
        return speed;
    }

    public int getReward() {
        return reward;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
