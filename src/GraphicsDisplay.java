package bsu.rfe.java.teacher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public class GraphicsDisplay extends JPanel {

    private final List<Double[]> graphicsData = new ArrayList<>();

    private double minX;
    private double maxX;
    private double minY;
    private double maxY;

    private double originalMinX;
    private double originalMaxX;
    private double originalMinY;
    private double originalMaxY;

    private Point startPoint;
    private Point currentPoint;
    private int selectedMarker = -1;

    private boolean scaleMode = false;

    private final int markerRadius = 5;
    private final int captureRadius = 10;

    public GraphicsDisplay() {
        setBackground(Color.WHITE);

        MouseAdapter mouseHandler = new MouseAdapter() {

            @Override
            public void mouseMoved(MouseEvent e) {
                selectedMarker = findSelectedPoint(e.getPoint());
                setCursor(selectedMarker >= 0
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    reset();
                    return;
                }

                if (SwingUtilities.isLeftMouseButton(e)) {
                    selectedMarker = findSelectedPoint(e.getPoint());

                    if (selectedMarker < 0) {
                        startPoint = e.getPoint();
                        currentPoint = e.getPoint();
                        scaleMode = true;
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (scaleMode) {
                    currentPoint = e.getPoint();
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (scaleMode && SwingUtilities.isLeftMouseButton(e)) {
                    currentPoint = e.getPoint();
                    scaleMode = false;

                    Rectangle selection = getSelectionRectangle();

                    if (selection.width > 5 && selection.height > 5) {
                        double[] first = translatePointToXY(
                                new Point(selection.x, selection.y));

                        double[] second = translatePointToXY(
                                new Point(selection.x + selection.width,
                                        selection.y + selection.height));

                        minX = Math.min(first[0], second[0]);
                        maxX = Math.max(first[0], second[0]);
                        minY = Math.min(first[1], second[1]);
                        maxY = Math.max(first[1], second[1]);
                    }

                    startPoint = null;
                    currentPoint = null;
                    repaint();
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void displayGraphics(List<Double[]> data) {
        graphicsData.clear();
        graphicsData.addAll(data);
        reset();
    }

    public void reset() {
        if (graphicsData.isEmpty()) {
            repaint();
            return;
        }

        minX = Double.MAX_VALUE;
        maxX = -Double.MAX_VALUE;
        minY = Double.MAX_VALUE;
        maxY = -Double.MAX_VALUE;

        for (Double[] point : graphicsData) {
            minX = Math.min(minX, point[0]);
            maxX = Math.max(maxX, point[0]);
            minY = Math.min(minY, point[1]);
            maxY = Math.max(maxY, point[1]);
        }

        double dx = maxX - minX;
        double dy = maxY - minY;

        if (dx == 0) {
            dx = 1;
        }

        if (dy == 0) {
            dy = 1;
        }

        minX -= dx * 0.1;
        maxX += dx * 0.1;
        minY -= dy * 0.1;
        maxY += dy * 0.1;

        originalMinX = minX;
        originalMaxX = maxX;
        originalMinY = minY;
        originalMaxY = maxY;

        repaint();
    }

    private int findSelectedPoint(Point cursor) {
        for (int i = 0; i < graphicsData.size(); i++) {
            Point point = translateXYtoPoint(
                    graphicsData.get(i)[0],
                    graphicsData.get(i)[1]
            );

            int dx = cursor.x - point.x;
            int dy = cursor.y - point.y;

            if (dx * dx + dy * dy <= captureRadius * captureRadius) {
                return i;
            }
        }

        return -1;
    }

    private Point translateXYtoPoint(double x, double y) {
        int left = 50;
        int right = 20;
        int top = 20;
        int bottom = 40;

        int width = getWidth() - left - right;
        int height = getHeight() - top - bottom;

        int px = left + (int) ((x - minX) / (maxX - minX) * width);
        int py = getHeight() - bottom
                - (int) ((y - minY) / (maxY - minY) * height);

        return new Point(px, py);
    }

    private double[] translatePointToXY(Point point) {
        int left = 50;
        int right = 20;
        int top = 20;
        int bottom = 40;

        int width = getWidth() - left - right;
        int height = getHeight() - top - bottom;

        double x = minX + (point.x - left) * (maxX - minX) / width;
        double y = minY + (getHeight() - bottom - point.y)
                * (maxY - minY) / height;

        return new double[]{x, y};
    }

    private Rectangle getSelectionRectangle() {
        if (startPoint == null || currentPoint == null) {
            return new Rectangle();
        }

        int x = Math.min(startPoint.x, currentPoint.x);
        int y = Math.min(startPoint.y, currentPoint.y);
        int width = Math.abs(startPoint.x - currentPoint.x);
        int height = Math.abs(startPoint.y - currentPoint.y);

        return new Rectangle(x, y, width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (graphicsData.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.drawString("Откройте файл с данными графика", 20, 30);
            g2.dispose();
            return;
        }

        paintGrid(g2);
        paintAxis(g2);
        paintGraphics(g2);
        paintMarkers(g2);

        if (selectedMarker >= 0 && selectedMarker < graphicsData.size()) {
            paintSelectedMarker(g2);
        }

        if (scaleMode && startPoint != null && currentPoint != null) {
            paintSelection(g2);
        }

        g2.dispose();
    }

    private void paintGrid(Graphics2D g2) {
        g2.setColor(new Color(225, 225, 225));

        for (int i = 0; i <= 10; i++) {
            int x = 50 + i * (getWidth() - 70) / 10;
            int y = 20 + i * (getHeight() - 60) / 10;

            g2.drawLine(x, 20, x, getHeight() - 40);
            g2.drawLine(50, y, getWidth() - 20, y);
        }
    }

    private void paintAxis(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));

        if (minY <= 0 && maxY >= 0) {
            int y = translateXYtoPoint(0, 0).y;
            g2.drawLine(50, y, getWidth() - 20, y);
        }

        if (minX <= 0 && maxX >= 0) {
            int x = translateXYtoPoint(0, 0).x;
            g2.drawLine(x, 20, x, getHeight() - 40);
        }

        g2.drawString("X", getWidth() - 25, getHeight() - 45);
        g2.drawString("Y", 35, 20);
    }

    private void paintGraphics(Graphics2D g2) {
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));

        for (int i = 1; i < graphicsData.size(); i++) {
            Point p1 = translateXYtoPoint(
                    graphicsData.get(i - 1)[0],
                    graphicsData.get(i - 1)[1]
            );

            Point p2 = translateXYtoPoint(
                    graphicsData.get(i)[0],
                    graphicsData.get(i)[1]
            );

            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    private void paintMarkers(Graphics2D g2) {
        g2.setColor(Color.RED);

        for (int i = 0; i < graphicsData.size(); i++) {
            if (i == selectedMarker) {
                continue;
            }

            Point p = translateXYtoPoint(
                    graphicsData.get(i)[0],
                    graphicsData.get(i)[1]
            );

            g2.fillOval(
                    p.x - markerRadius,
                    p.y - markerRadius,
                    markerRadius * 2,
                    markerRadius * 2
            );
        }
    }

    private void paintSelectedMarker(Graphics2D g2) {
        Double[] data = graphicsData.get(selectedMarker);

        Point p = translateXYtoPoint(data[0], data[1]);

        g2.setColor(Color.ORANGE);
        g2.fillOval(p.x - 7, p.y - 7, 14, 14);

        String text = String.format(
                "X = %.4f, Y = %.4f",
                data[0],
                data[1]
        );

        FontMetrics fm = g2.getFontMetrics();

        int textWidth = fm.stringWidth(text);
        int x = p.x + 12;
        int y = p.y - 12;

        if (x + textWidth > getWidth()) {
            x = p.x - textWidth - 12;
        }

        if (y - fm.getHeight() < 0) {
            y = p.y + fm.getHeight() + 12;
        }

        g2.setColor(new Color(255, 255, 200));
        g2.fillRect(x - 4, y - fm.getAscent(),
                textWidth + 8, fm.getHeight() + 4);

        g2.setColor(Color.BLACK);
        g2.drawRect(x - 4, y - fm.getAscent(),
                textWidth + 8, fm.getHeight() + 4);

        g2.drawString(text, x, y);
    }

    private void paintSelection(Graphics2D g2) {
        Rectangle rectangle = getSelectionRectangle();

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[]{5, 5},
                0
        ));

        g2.drawRect(
                rectangle.x,
                rectangle.y,
                rectangle.width,
                rectangle.height
        );
    }
}