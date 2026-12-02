package io.github.filipdostal.towerdefense.tower;

import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;

public abstract class Tower {
    protected final TowerType type;
    protected final double centerX;
    protected final double centerY;
    protected final double width;
    protected final double height;
    protected int cooldownMax;
    protected int cooldown = 0;
    protected double range;

    public Tower(TowerType type, double centerX, double centerY, double width, double height, int cooldownMax, double range) {
        this.type = type;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.cooldownMax = cooldownMax;
        this.range = range;
    }

    public abstract void render(GraphicsContext gc);

    protected final void drawBody(GraphicsContext gc) {
        double drawX = centerX - (width / 2);
        double drawY = centerY - (height / 2);
        gc.fillRect(drawX, drawY, width, height);
    }

    public Projectile updateProjectile(List<Enemy> enemies) {
        if (cooldown > 0) {
            cooldown--;
            return null;
        }

        Enemy target = findTarget(enemies);
        if (target != null) {
            cooldown = cooldownMax;
            return createProjectile(target);
        }

        return null;
    }

    protected Enemy findTarget(List<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                double distance = Math.hypot(enemy.getX() - centerX, enemy.getY() - centerY);
                if (distance <= range) {
                    return enemy;
                }
            }
        }
        return null;
    }

    protected abstract Projectile createProjectile(Enemy target);
}
