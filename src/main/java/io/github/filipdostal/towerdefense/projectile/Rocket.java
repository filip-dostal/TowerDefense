package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.tower.TowerType;

import java.util.List;

public class Rocket extends Projectile {
    private static final double SPLASH_RADIUS = 100.0;
    private static final double EXPLOSION_DURATION = 0.40;

    private final TowerType towerType;
    private final List<Enemy> enemies;
    private double impactX;
    private double impactY;
    private double explosionTimeRemaining;
    private boolean exploding;

    public Rocket(double x, double y, Enemy target, int damage, TowerType towerType, List<Enemy> enemies) {
        super(x, y, target, 200.0, damage);
        this.towerType = towerType;
        this.enemies = enemies;
    }

    @Override
    public void move(double dt) {
        if (exploding) {
            explosionTimeRemaining -= dt;
            if (explosionTimeRemaining <= 0) {
                active = false;
            }
            return;
        }

        super.move(dt);
    }

    @Override
    protected void onHit() {
        impactX = target.getX();
        impactY = target.getY();

        for (Enemy enemy : enemies) {
            if (enemy.isAlive()
                    && Math.hypot(enemy.getX() - impactX, enemy.getY() - impactY) <= SPLASH_RADIUS) {
                enemy.dealDamage(damage, towerType);
            }
        }

        target = null;
        explosionTimeRemaining = EXPLOSION_DURATION;
        exploding = true;
    }

    public TowerType getTowerType() {
        return towerType;
    }

    public double getImpactX() {
        return impactX;
    }

    public double getImpactY() {
        return impactY;
    }

    public double getExplosionProgress() {
        return 1.0 - explosionTimeRemaining / EXPLOSION_DURATION;
    }

    public boolean isExploding() {
        return exploding;
    }

    public double getSplashRadius() {
        return SPLASH_RADIUS;
    }
}
