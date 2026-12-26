package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;

public abstract class Projectile {
    protected double x;
    protected double y;
    protected Enemy target;
    protected double speed;
    protected int damage;
    protected boolean active = true;

    public Projectile(double x, double y, Enemy target, double speed, int damage) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.speed = speed;
        this.damage = damage;
    }

    public void move(double dt) {
        if (target == null) {
            active = false;
            return;
        }

        double deltaX = target.getX() - x;
        double deltaY = target.getY() - y;
        double distance = Math.hypot(deltaX, deltaY);

        if (distance <= speed * dt) {
            x = target.getX();
            y = target.getY();
            onHit();
        } else {
            x += (deltaX / distance) * speed * dt;
            y += (deltaY / distance) * speed * dt;
        }
    }

    protected abstract void onHit();

    public boolean isActive() {
        return active;
    }

    public Enemy getTarget() {
        return target;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSpeed() {
        return speed;
    }

    public int getDamage() {
        return damage;
    }
}
