package io.github.filipdostal.towerdefense.tower;

import io.github.filipdostal.towerdefense.projectile.Projectile;
import io.github.filipdostal.towerdefense.enemy.Enemy;
import io.github.filipdostal.towerdefense.projectile.Rocket;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class RocketTower extends Tower {
    public RocketTower(double x, double y) {
        super(x, y, TowerType.ROCKET);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.BLUE);
        drawBody(gc);
    }

    @Override
    protected Projectile createProjectile(Enemy target, List<Enemy> enemies) {
        return new Rocket(centerX, centerY, target, damage, type, enemies);
    }
}
