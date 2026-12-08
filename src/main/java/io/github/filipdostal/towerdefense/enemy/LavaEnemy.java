package io.github.filipdostal.towerdefense.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;
import java.util.List;

public class LavaEnemy extends Enemy {

    public LavaEnemy(List<Point2D> waypoints) {
        super(EnemyType.LAVA, waypoints);
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.RED);
        drawBody(gc);
    }
}
