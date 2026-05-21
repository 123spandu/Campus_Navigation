import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.Timer;

public class CampusMapPanel extends JPanel {

    private static final Color BACKGROUND_TOP = new Color(10, 29, 61);
    private static final Color BACKGROUND_BOTTOM = new Color(19, 77, 102);
    private static final Color GRID_COLOR = new Color(255, 255, 255, 16);
    private static final Color EDGE_COLOR = new Color(255, 255, 255, 70);
    private static final Color EDGE_LABEL_BG = new Color(8, 18, 36, 180);
    private static final Color EDGE_LABEL_TEXT = new Color(246, 245, 238);
    private static final Color NODE_FILL = new Color(248, 244, 228);
    private static final Color NODE_STROKE = new Color(20, 86, 122);
    private static final Color PATH_COLOR = new Color(255, 193, 72);
    private static final Color ACTIVE_COLOR = new Color(255, 107, 53);

    private final Graph graph;
    private List<Integer> highlightedPath;
    private List<Integer> animatedPath;
    private double animationProgress;
    private final Timer timer;

    public CampusMapPanel(Graph graph) {
        this.graph = graph;
        this.highlightedPath = new ArrayList<Integer>();
        this.animatedPath = new ArrayList<Integer>();
        setOpaque(true);
        setPreferredSize(new Dimension(960, 760));
        setMinimumSize(new Dimension(640, 480));

        Timer createdTimer = new Timer(18, null);
        createdTimer.addActionListener(e -> {
            if (animatedPath == null || animatedPath.size() < 2) {
                animationProgress = 0;
                createdTimer.stop();
                repaint();
                return;
            }

            animationProgress += 0.025;
            if (animationProgress >= animatedPath.size() - 1) {
                animationProgress = animatedPath.size() - 1;
                createdTimer.stop();
            }
            repaint();
        });
        timer = createdTimer;
    }

    public void setHighlightedPath(List<Integer> path, boolean animate) {
        highlightedPath = new ArrayList<Integer>(path);
        if (animate) {
            animatedPath = new ArrayList<Integer>(path);
            animationProgress = 0;
            if (animatedPath.size() > 1) {
                timer.start();
            }
        } else {
            animatedPath = new ArrayList<Integer>();
            animationProgress = 0;
            timer.stop();
        }
        repaint();
    }

    public void clearPath() {
        highlightedPath = new ArrayList<Integer>();
        animatedPath = new ArrayList<Integer>();
        animationProgress = 0;
        timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        paintBackground(g2);
        Map<Integer, Point2D.Double> layout = buildLayout();
        drawConnections(g2, layout);
        drawPath(g2, layout, highlightedPath, PATH_COLOR, 10f, 150);
        drawPath(g2, layout, animatedPath, ACTIVE_COLOR, 14f, 220);
        drawNodes(g2, layout);

        g2.dispose();
    }

    private void paintBackground(Graphics2D g2) {
        GradientPaint paint = new GradientPaint(0, 0, BACKGROUND_TOP, 0, getHeight(), BACKGROUND_BOTTOM);
        g2.setPaint(paint);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(GRID_COLOR);
        for (int x = 0; x < getWidth(); x += 42) {
            g2.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += 42) {
            g2.drawLine(0, y, getWidth(), y);
        }

        g2.setColor(new Color(255, 255, 255, 20));
        g2.fillRoundRect(22, 22, getWidth() - 44, getHeight() - 44, 40, 40);
    }

    private Map<Integer, Point2D.Double> buildLayout() {
        Map<Integer, Point2D.Double> positions = new HashMap<Integer, Point2D.Double>();
        List<CampusNode> nodes = graph.getNodes();
        if (nodes.isEmpty()) {
            return positions;
        }

        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (CampusNode node : nodes) {
            minX = Math.min(minX, node.getX());
            minY = Math.min(minY, node.getY());
            maxX = Math.max(maxX, node.getX());
            maxY = Math.max(maxY, node.getY());
        }

        double availableWidth = Math.max(1, getWidth() - 140);
        double availableHeight = Math.max(1, getHeight() - 140);
        double scaleX = availableWidth / Math.max(1, maxX - minX);
        double scaleY = availableHeight / Math.max(1, maxY - minY);
        double scale = Math.min(scaleX, scaleY);
        double offsetX = (getWidth() - ((maxX - minX) * scale)) / 2.0;
        double offsetY = (getHeight() - ((maxY - minY) * scale)) / 2.0;

        for (CampusNode node : nodes) {
            double x = offsetX + (node.getX() - minX) * scale;
            double y = offsetY + (node.getY() - minY) * scale;
            positions.put(node.getId(), new Point2D.Double(x, y));
        }

        return positions;
    }

    private void drawConnections(Graphics2D g2, Map<Integer, Point2D.Double> layout) {
        Set<String> drawn = new HashSet<String>();
        g2.setStroke(new BasicStroke(2.2f));
        for (Map.Entry<Integer, List<Edge>> entry : graph.getAdjacencyList().entrySet()) {
            CampusNode sourceNode = graph.getNode(entry.getKey());
            Point2D.Double sourcePoint = layout.get(sourceNode.getId());
            if (sourcePoint == null) {
                continue;
            }

            for (Edge edge : entry.getValue()) {
                int low = Math.min(sourceNode.getId(), edge.destination);
                int high = Math.max(sourceNode.getId(), edge.destination);
                String key = low + "-" + high;
                if (drawn.contains(key)) {
                    continue;
                }
                drawn.add(key);

                Point2D.Double destinationPoint = layout.get(edge.destination);
                if (destinationPoint == null) {
                    continue;
                }

                g2.setColor(EDGE_COLOR);
                g2.draw(new Line2D.Double(sourcePoint, destinationPoint));
                drawEdgeWeight(g2, sourcePoint, destinationPoint, edge.weight);
            }
        }
    }

    private void drawEdgeWeight(Graphics2D g2, Point2D.Double source, Point2D.Double destination, int weight) {
        double midX = (source.x + destination.x) / 2.0;
        double midY = (source.y + destination.y) / 2.0;
        String label = String.valueOf(weight);
        Font font = getFont().deriveFont(Font.BOLD, 13f);
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(label) + 12;
        int height = metrics.getHeight() - 2;
        int left = (int) Math.round(midX - width / 2.0);
        int top = (int) Math.round(midY - height / 2.0);
        g2.setColor(EDGE_LABEL_BG);
        g2.fillRoundRect(left, top, width, height, 12, 12);
        g2.setColor(EDGE_LABEL_TEXT);
        g2.drawString(label, left + 6, top + metrics.getAscent() - 1);
    }

    private void drawPath(Graphics2D g2, Map<Integer, Point2D.Double> layout, List<Integer> path, Color color, float strokeWidth, int alpha) {
        if (path == null || path.size() < 2) {
            return;
        }

        Stroke originalStroke = g2.getStroke();
        Color originalColor = g2.getColor();
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Color tinted = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        for (int index = 0; index < path.size() - 1; index++) {
            Point2D.Double a = layout.get(path.get(index));
            Point2D.Double b = layout.get(path.get(index + 1));
            if (a == null || b == null) {
                continue;
            }
            g2.setColor(new Color(0, 0, 0, Math.max(0, alpha / 3)));
            g2.draw(new Line2D.Double(a.x + 1.5, a.y + 1.5, b.x + 1.5, b.y + 1.5));
            g2.setColor(tinted);
            g2.draw(new Line2D.Double(a, b));
        }
        g2.setStroke(originalStroke);
        g2.setColor(originalColor);
        drawAnimatedDot(g2, layout, path);
    }

    private void drawAnimatedDot(Graphics2D g2, Map<Integer, Point2D.Double> layout, List<Integer> path) {
        if (path == null || path.size() < 2) {
            return;
        }

        double progress = animatedPath.equals(path) ? animationProgress : path.size() - 1;
        int segmentIndex = (int) Math.floor(Math.min(progress, path.size() - 1));
        if (segmentIndex >= path.size() - 1) {
            Point2D.Double destination = layout.get(path.get(path.size() - 1));
            if (destination != null) {
                drawPulse(g2, destination.x, destination.y);
            }
            return;
        }

        double segmentProgress = progress - segmentIndex;
        Point2D.Double start = layout.get(path.get(segmentIndex));
        Point2D.Double end = layout.get(path.get(segmentIndex + 1));
        if (start == null || end == null) {
            return;
        }

        double x = start.x + (end.x - start.x) * segmentProgress;
        double y = start.y + (end.y - start.y) * segmentProgress;
        drawPulse(g2, x, y);
    }

    private void drawPulse(Graphics2D g2, double x, double y) {
        g2.setColor(new Color(255, 255, 255, 50));
        g2.fill(new Ellipse2D.Double(x - 18, y - 18, 36, 36));
        g2.setColor(ACTIVE_COLOR);
        g2.fill(new Ellipse2D.Double(x - 9, y - 9, 18, 18));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(x - 3, y - 3, 6, 6));
    }

    private void drawNodes(Graphics2D g2, Map<Integer, Point2D.Double> layout) {
        Font nodeFont = getFont().deriveFont(Font.BOLD, 14f);
        g2.setFont(nodeFont);

        Set<Integer> pathNodes = new HashSet<Integer>(highlightedPath);
        Set<Integer> animatedNodes = new HashSet<Integer>(animatedPath);

        for (CampusNode node : graph.getNodes()) {
            Point2D.Double point = layout.get(node.getId());
            if (point == null) {
                continue;
            }

            boolean inHighlightedPath = pathNodes.contains(node.getId());
            boolean inAnimatedPath = animatedNodes.contains(node.getId());
            double diameter = inAnimatedPath ? 28 : (inHighlightedPath ? 24 : 22);

            if (inHighlightedPath) {
                g2.setColor(new Color(255, 193, 72, 80));
                g2.fill(new Ellipse2D.Double(point.x - diameter / 2 - 8, point.y - diameter / 2 - 8, diameter + 16, diameter + 16));
            }

            g2.setColor(inAnimatedPath ? ACTIVE_COLOR : NODE_STROKE);
            g2.fill(new Ellipse2D.Double(point.x - diameter / 2, point.y - diameter / 2, diameter, diameter));
            g2.setColor(NODE_FILL);
            g2.fill(new Ellipse2D.Double(point.x - diameter / 2 + 4, point.y - diameter / 2 + 4, diameter - 8, diameter - 8));

            g2.setColor(inHighlightedPath ? PATH_COLOR : NODE_STROKE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new Ellipse2D.Double(point.x - diameter / 2, point.y - diameter / 2, diameter, diameter));

            String label = node.getName();
            FontMetrics metrics = g2.getFontMetrics();
            int labelWidth = metrics.stringWidth(label) + 16;
            int labelHeight = metrics.getHeight() + 4;
            int labelLeft = (int) Math.round(point.x - labelWidth / 2.0);
            int labelTop = (int) Math.round(point.y + diameter / 2 + 10);

            g2.setColor(new Color(7, 18, 35, 185));
            g2.fillRoundRect(labelLeft, labelTop, labelWidth, labelHeight, 16, 16);
            g2.setColor(Color.WHITE);
            g2.drawString(label, labelLeft + 8, labelTop + metrics.getAscent() + 1);
        }
    }
}