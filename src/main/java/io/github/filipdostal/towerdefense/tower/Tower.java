package io.github.filipdostal.towerdefense.tower;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.projectile.Bullet;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.projectile.Rocket;

import java.util.List;

public class Tower {
    protected double centerX;
    protected double centerY;
    protected double range;
    protected double size;
    protected double radius;
    protected double cooldownMax;
    protected double cooldown = 0;
    protected int damage;
    protected TowerType type;

    public Tower(double centerX, double centerY, TowerType type) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.size = type.size;
        this.radius = size / 2;
        this.range = type.range;
        this.damage = type.damage;
        this.cooldownMax = type.cooldown;
        this.type = type;
    }

    public Projectile updateProjectile(List<Enemy> enemies, double dt) {
        if (cooldown > 0) {
            cooldown -= dt;
            return null;
        }

        Enemy target = findTarget(enemies);
        if (target != null) {
            cooldown = cooldownMax;
            return createProjectile(target, enemies);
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

    private Projectile createProjectile(Enemy target, List<Enemy> enemies) {
        return switch (type) {
            case GROUND, RAPID -> new Bullet(centerX, centerY, target, damage, type);
            case ROCKET -> new Rocket(centerX, centerY, target, damage, type, enemies);
        };
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public double getSize() {
        return size;
    }

    public double getRadius() {
        return radius;
    }

    public double getRange() {
        return range;
    }

    public TowerType getType() {
        return type;
    }
}
