package io.github.filipdostal.towerdefense.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;
import java.util.List;

public class MetalEnemy extends Enemy {

    public MetalEnemy(List<Point2D> waypoints, double speed) {
        super(40, 40, EnemyType.METAL, waypoints, speed);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.SILVER);
        drawBody(gc);
    }
}
