package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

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

    @Override
    public void render(GraphicsContext gc) {
        if (!exploding) {
            gc.setFill(Color.DARKORANGE);
            gc.fillOval(x - 5, y - 5, 10, 10);
            return;
        }

        double progress = 1.0 - explosionTimeRemaining / EXPLOSION_DURATION;
        double radius = SPLASH_RADIUS * (0.4 + 0.6 * progress);
        double opacity = 0.45 * (1.0 - progress);
        gc.setFill(Color.rgb(255, 140, 0, opacity));
        gc.fillOval(impactX - radius, impactY - radius, radius * 2, radius * 2);
        gc.setStroke(Color.rgb(255, 220, 100, opacity));
        gc.strokeOval(impactX - radius, impactY - radius, radius * 2, radius * 2);
    }
}
