package io.github.filipdostal.towerdefense.projectile;

import io.github.filipdostal.towerdefense.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bullet extends Projectile {

    public Bullet(double x, double y, Enemy target, int damage) {
        super(x, y, target, 300.0, damage);
    }

    @Override
    protected void onHit() {
        if (target != null) {
            target.dealDamage(damage);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.YELLOW);
        gc.fillOval(x - 4, y - 4, 8, 8);
    }
}
