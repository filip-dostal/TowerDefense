package io.github.filipdostal.towerdefense.enemy;

public enum EnemyType {
    ZOMBIE(100, 60.0, 20, 40, 40);

    private final int health;
    private final double speed;
    private final int reward;
    private final int width;
    private final int height;

    EnemyType(int health, double speed, int reward, int width, int height) {
        this.health = health;
        this.speed = speed;
        this.reward = reward;
        this.width = width;
        this.height = height;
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
