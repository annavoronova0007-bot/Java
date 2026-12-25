
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class GraphicsDisplay extends JPanel {

    private Double[][] graphicsData;

    private boolean showAxis = true;
    private boolean showMarkers = true;
    private boolean showTicks = true;

    private double minX, maxX;
    private double minY, maxY;

    private static final int MARKER_SIZE = 11;

    private final Color graphColor = new Color(35, 85, 180);
    private final Color highlightColor = new Color(220, 55, 55);


    private final BasicStroke graphicsStroke =
            new BasicStroke(
                    2.0f,
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_ROUND,
                    10.0f,
                    new float[]{10.0f, 4.0f, 2.0f, 4.0f},
                    0.0f
            );

    private final BasicStroke axisStroke =
            new BasicStroke(1.5f);

    private final BasicStroke markerStroke =
            new BasicStroke(1.2f);

    public GraphicsDisplay() {
        setBackground(Color.WHITE);
    }


    public void showGraphics(Double[][] graphicsData) {
        this.graphicsData = graphicsData;
        repaint();
    }


    public void setShowAxis(boolean showAxis) {
        this.showAxis = showAxis;
        repaint();
    }


    public void setShowMarkers(boolean showMarkers) {
        this.showMarkers = showMarkers;
        repaint();
    }


    public void setShowTicks(boolean showTicks) {
        this.showTicks = showTicks;
        repaint();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (graphicsData == null || graphicsData.length == 0) {
            return;
        }

        Graphics2D canvas = (Graphics2D) g.create();

        canvas.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        calculateBounds();

        if (maxX <= minX || maxY <= minY) {
            canvas.dispose();
            return;
        }

        if (showAxis) {
            paintAxis(canvas);
        }

        if (showTicks) {
            paintTicks(canvas);
        }

        paintGraphics(canvas);

        if (showMarkers) {
            paintMarkers(canvas);
        }

        canvas.dispose();
    }


    private void calculateBounds() {
        minX = graphicsData[0][0];
        maxX = graphicsData[0][0];

        minY = graphicsData[0][1];
        maxY = graphicsData[0][1];

        for (Double[] point : graphicsData) {
            minX = Math.min(minX, point[0]);
            maxX = Math.max(maxX, point[0]);

            minY = Math.min(minY, point[1]);
            maxY = Math.max(maxY, point[1]);
        }

        double dx = maxX - minX;
        double dy = maxY - minY;

        if (dx == 0) dx = 1;
        if (dy == 0) dy = 1;

        minX -= dx * 0.05;
        maxX += dx * 0.05;

        minY -= dy * 0.05;
        maxY += dy * 0.05;
    }


    private Point2D.Double xyToPoint(double x, double y) {
        int left = 60;
        int right = 30;
        int top = 30;
        int bottom = 50;

        double width = getWidth() - left - right;
        double height = getHeight() - top - bottom;

        double screenX =
                left + (x - minX) / (maxX - minX) * width;

        double screenY =
                top + (maxY - y) / (maxY - minY) * height;

        return new Point2D.Double(screenX, screenY);
    }


    private void paintAxis(Graphics2D canvas) {
        canvas.setColor(Color.BLACK);
        canvas.setStroke(axisStroke);

        Point2D.Double leftBottom = xyToPoint(minX, minY);
        Point2D.Double rightTop = xyToPoint(maxX, maxY);


        if (minY <= 0 && maxY >= 0) {
            Point2D.Double p1 = xyToPoint(minX, 0);
            Point2D.Double p2 = xyToPoint(maxX, 0);

            canvas.draw(new Line2D.Double(p1, p2));
        }


        if (minX <= 0 && maxX >= 0) {
            Point2D.Double p1 = xyToPoint(0, minY);
            Point2D.Double p2 = xyToPoint(0, maxY);

            canvas.draw(new Line2D.Double(p1, p2));
        }


        canvas.drawString("X", (float) rightTop.x + 5,
                (float) leftBottom.y + 20);

        canvas.drawString("Y", (float) leftBottom.x - 20,
                (float) rightTop.y - 5);
    }


    private void paintTicks(Graphics2D canvas) {
        canvas.setColor(Color.DARK_GRAY);
        canvas.setStroke(new BasicStroke(1.0f));

        double stepX = (maxX - minX) / 100.0;
        double stepY = (maxY - minY) / 100.0;

        int left = 60;
        int right = getWidth() - 30;
        int top = 30;
        int bottom = getHeight() - 50;


        double axisY = (minY <= 0 && maxY >= 0)
                ? 0 : minY;


        for (int i = 0; i <= 100; i++) {
            double x = minX + i * stepX;

            Point2D.Double p = xyToPoint(x, axisY);

            int length = (i % 5 == 0) ? 10 : 5;

            canvas.drawLine(
                    (int) p.x,
                    (int) p.y - length / 2,
                    (int) p.x,
                    (int) p.y + length / 2
            );
        }


        double axisX = (minX <= 0 && maxX >= 0)
                ? 0 : minX;


        for (int i = 0; i <= 100; i++) {
            double y = minY + i * stepY;

            Point2D.Double p = xyToPoint(axisX, y);

            int length = (i % 5 == 0) ? 10 : 5;

            canvas.drawLine(
                    (int) p.x - length / 2,
                    (int) p.y,
                    (int) p.x + length / 2,
                    (int) p.y
            );
        }
    }


    private void paintGraphics(Graphics2D canvas) {
        canvas.setColor(graphColor);
        canvas.setStroke(graphicsStroke);

        for (int i = 1; i < graphicsData.length; i++) {
            Point2D.Double p1 = xyToPoint(
                    graphicsData[i - 1][0],
                    graphicsData[i - 1][1]
            );

            Point2D.Double p2 = xyToPoint(
                    graphicsData[i][0],
                    graphicsData[i][1]
            );

            canvas.draw(new Line2D.Double(p1, p2));
        }
    }


    private boolean isHighlighted(double value) {
        double nearestInteger = Math.rint(value);

        return Math.abs(value - nearestInteger) <= 0.1 + 1e-10;
    }


    private void paintMarkers(Graphics2D canvas) {
        canvas.setStroke(markerStroke);

        for (Double[] point : graphicsData) {
            double x = point[0];
            double y = point[1];

            Point2D.Double p = xyToPoint(x, y);

            double half = MARKER_SIZE / 2.0;


            if (isHighlighted(y)) {
                canvas.setColor(highlightColor);
            } else {
                canvas.setColor(graphColor);
            }


            Rectangle2D.Double square =
                    new Rectangle2D.Double(
                            p.x - half,
                            p.y - half,
                            MARKER_SIZE,
                            MARKER_SIZE
                    );

            canvas.draw(square);


            canvas.drawLine(
                    (int) (p.x - half),
                    (int) (p.y - half),
                    (int) (p.x + half),
                    (int) (p.y + half)
            );

            canvas.drawLine(
                    (int) (p.x - half),
                    (int) (p.y + half),
                    (int) (p.x + half),
                    (int) (p.y - half)
            );
        }
    }
}
