package io.github.filipdostal.towerdefense.enemy;

import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.scene.canvas.GraphicsContext;

import java.awt.geom.Point2D;
import java.util.List;

public abstract class Enemy {
    private final EnemyType type;
    private double x;
    private double y;
    protected final double width, height;
    private final List<Point2D> waypoints;
    private int currentWaypointIndex = 0;
    private final double speed;
    private double velX = 0;
    private double velY = 0;
    private int health;
    private final int reward;

    public Enemy(EnemyType type,
                 List<Point2D> waypoints) {

        this.type = type;
        health = type.getHealth();
        speed = type.getSpeed();
        width = type.getWidth();
        height = type.getHeight();
        reward = type.getReward();

        if (waypoints == null) {
            throw new IllegalArgumentException("waypoints must not be null");
        }

        Point2D start = waypoints.getFirst();
        this.x = start.getX();
        this.y = start.getY();
        this.waypoints = List.copyOf(waypoints);

        calculateVelocity();
    }

    public abstract void render(GraphicsContext gc);

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    protected final void drawBody(GraphicsContext gc) {
        double drawX = x - (width / 2);
        double drawY = y - (height / 2);
        gc.fillRect(drawX, drawY, width, height);
    }

    public final void move(double dt) {
        if (currentWaypointIndex >= waypoints.size()) {
            return;
        }

        Point2D target = waypoints.get(currentWaypointIndex);

        double deltaX = target.getX() - x;
        double deltaY = target.getY() - y;

        if (Math.hypot(deltaX, deltaY) <= speed * dt) {
            x = target.getX();
            y = target.getY();

            currentWaypointIndex++;
            calculateVelocity();

            return;
        }

        x += velX * dt;
        y += velY * dt;
    }

    protected final void calculateVelocity() {
        if (currentWaypointIndex >= waypoints.size()) {
            velX = 0;
            velY = 0;
            return;
        }

        Point2D target = waypoints.get(currentWaypointIndex);
        double deltaX = target.getX() - x;
        double deltaY = target.getY() - y;
        double distance = Math.hypot(deltaX, deltaY);

        if (distance > 0) {
            velX = deltaX / distance * speed;
            velY = deltaY / distance * speed;
        }
    }

    public final void dealDamage(int damage, TowerType towerType) {
        if (towerType == type.weakness) {
            damage = damage * 2;
        }
        health -= damage;
        if (health <= 0) {
            health = 0;
        }
    }

    public final int getHealth() {
        return health;
    }

    public int getReward() {
        return reward;
    }

    public final boolean isAlive() {
        return health > 0;
    }

    public final boolean hasReachedEnd() {
        return currentWaypointIndex >= waypoints.size();
    }
}
