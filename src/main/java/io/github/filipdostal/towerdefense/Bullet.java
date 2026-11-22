package io.github.filipdostal.towerdefense;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bullet {
    double x;
    double y;
    Enemy target;
    double speed = 5;
    boolean hit = false;

    public Bullet(double x, double y, Enemy target) {
        this.x = x;
        this.y = y;
        this.target = target;
    }

    public void move() {
        double deltaX = target.getX() - x;
        double deltaY = target.getY() - y;
        double distance = Math.hypot(deltaX, deltaY);

        if (distance <= speed) {
            hit = true;
        } else {
            x += deltaX / distance * speed;
            y += deltaY / distance * speed;
        }
    }

    public void render(GraphicsContext gc) {
        gc.setFill(Color.YELLOW);
        gc.fillOval(x - 4, y - 4, 8, 8);
    }
}
