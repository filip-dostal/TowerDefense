package io.github.filipdostal.towerdefense.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;
import java.util.List;

public class TankEnemy extends Enemy {

    public TankEnemy(List<Point2D> waypoints) {
        super(EnemyType.TANK, waypoints);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.SILVER);
        drawBody(gc);
    }
}
