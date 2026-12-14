package io.github.filipdostal.towerdefense.tower;

import io.github.filipdostal.towerdefense.projectile.Bullet;
import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class GroundTower extends Tower {
    public GroundTower(double x, double y) {
        super(x, y, TowerType.GROUND);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.TAN);
        drawBody(gc);
    }

    @Override
    protected Projectile createProjectile(Enemy target, List<Enemy> enemies) {
        return new Bullet(centerX, centerY, target, damage, type, Color.TAN);
    }
}
