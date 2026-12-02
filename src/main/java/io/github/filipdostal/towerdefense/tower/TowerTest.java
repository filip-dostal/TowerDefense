package io.github.filipdostal.towerdefense.tower;

import io.github.filipdostal.towerdefense.projectile.Bullet;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class TowerTest extends Tower {
    public TowerTest(double x, double y) {
        super(TowerType.TOWERTEST, x, y, 40, 40, 60, 150);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.BLUE);
        drawBody(gc);
    }

    @Override
    protected Projectile createProjectile(Enemy target) {
        return new Bullet(centerX, centerY, target, 20);
    }
}
