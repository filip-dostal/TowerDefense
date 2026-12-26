package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.tower.TowerType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bullet extends Projectile {
    private final TowerType towerType;
    private final Color color;

    public Bullet(double x, double y, Enemy target, int damage, TowerType towerType, Color color) {
        super(x, y, target, 300.0, damage);
        this.towerType = towerType;
        this.color = color;
    }

    @Override
    protected void onHit() {
        if (target != null) {
            target.dealDamage(damage, towerType);
            active = false;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(color);
        gc.fillOval(x - 4, y - 4, 8, 8);
    }
}
