package io.github.filipdostal.towerdefense;

import java.awt.geom.Point2D;
import java.io.*;
import java.util.*;

public class Map {
    private final char[][] grid;
    private final List<Point2D> waypoints;
    private final double tileWidth;
    private final double tileHeight;

    public Map(String resourcePath, int canvasWidth, int canvasHeight) {
        this.grid = loadGrid(resourcePath);
        int rows = grid.length;
        int cols = grid[0].length;
        this.tileWidth = (double) canvasWidth / cols;
        this.tileHeight = (double) canvasHeight / rows;
        this.waypoints = List.copyOf(loadWaypoints(grid));
    }

    public List<Point2D> getWaypoints() {
        return waypoints;
    }

    public boolean isAreaBuildable(double x, double y, double radius) {
        return isTileBuildable(x, y)
                && isTileBuildable(x + radius, y + radius)
                && isTileBuildable(x + radius, y - radius)
                && isTileBuildable(x - radius, y + radius)
                && isTileBuildable(x - radius, y - radius);
    }

    private boolean isTileBuildable(double x, double y) {
        int col = (int) (x / tileWidth);
        int row = (int) (y / tileHeight);
        if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) {
            return false;
        }
        return grid[row][col] == '0';
    }

    private static char[][] loadGrid(String resourcePath) {
        InputStream stream = Map.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalArgumentException("Map resource not found: " + resourcePath);
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        char[][] grid = new char[lines.size()][];
        for (int i = 0; i < lines.size(); i++) {
            grid[i] = lines.get(i).toCharArray();
        }
        return grid;
    }

    private List<Point2D> loadWaypoints(char[][] grid) {
        Point2D start = null;
        Point2D end = null;
        TreeMap<Integer, Point2D> middle = new TreeMap<>();

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                char symbol = grid[row][col];
                double x = (col + 0.5) * tileWidth;
                double y = (row + 0.5) * tileHeight;

                if (symbol == 's') {
                    start = new Point2D.Double(x, y);
                } else if (symbol == 'e') {
                    end = new Point2D.Double(x, y);
                } else if (Character.isDigit(symbol) && symbol != '0' && symbol != '1') {
                    middle.put(Character.getNumericValue(symbol), new Point2D.Double(x, y));
                }
            }
        }
        List<Point2D> waypoints = new ArrayList<>();

        if (start != null) {
            waypoints.add(start);
        }

        waypoints.addAll(middle.values());

        if (end != null) {
            waypoints.add(end);
        }
        return waypoints;
    }
}
