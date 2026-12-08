package io.github.filipdostal.towerdefense.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;
import java.util.List;

public class ElectricEnemy extends Enemy {

    public ElectricEnemy(List<Point2D> waypoints) {
        super(EnemyType.ELECTRIC, waypoints);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.YELLOW);
        drawBody(gc);
    }
}
