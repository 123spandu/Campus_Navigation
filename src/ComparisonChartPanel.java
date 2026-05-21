import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

public class ComparisonChartPanel extends JPanel {

    private static final Color PANEL_TOP = new Color(17, 31, 53);
    private static final Color PANEL_BOTTOM = new Color(31, 64, 92);
    private static final Color DIJKSTRA_COLOR = new Color(255, 193, 72);
    private static final Color FLOYD_COLOR = new Color(81, 195, 166);

    private double dijkstraMs;
    private double floydMs;
    private int iterations;

    public ComparisonChartPanel() {
        setPreferredSize(new Dimension(420, 260));
        setOpaque(true);
    }

    public void setResults(double dijkstraMs, double floydMs, int iterations) {
        this.dijkstraMs = dijkstraMs;
        this.floydMs = floydMs;
        this.iterations = iterations;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint background = new GradientPaint(0, 0, PANEL_TOP, 0, getHeight(), PANEL_BOTTOM);
        g2.setPaint(background);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillRoundRect(12, 12, getWidth() - 24, getHeight() - 24, 24, 24);

        g2.setColor(Color.WHITE);
        g2.setFont(getFont().deriveFont(Font.BOLD, 18f));
        g2.drawString("Runtime Comparison", 24, 40);

        g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g2.setColor(new Color(240, 244, 255, 200));
        g2.drawString("Average over " + iterations + " runs", 24, 58);

        double max = Math.max(dijkstraMs, floydMs);
        if (max <= 0.0) {
            g2.drawString("Run the comparison to populate the chart.", 24, 100);
            g2.dispose();
            return;
        }

        int chartLeft = 30;
        int chartBottom = getHeight() - 46;
        int chartTop = 82;
        int chartHeight = chartBottom - chartTop;
        int barWidth = Math.max(120, (getWidth() - 140) / 2);
        int maxBarHeight = chartHeight - 34;

        drawBar(g2, chartLeft, chartBottom, barWidth, maxBarHeight, dijkstraMs / max, DIJKSTRA_COLOR, "Dijkstra", dijkstraMs);
        drawBar(g2, chartLeft + barWidth + 50, chartBottom, barWidth, maxBarHeight, floydMs / max, FLOYD_COLOR, "Floyd-Warshall", floydMs);

        g2.setColor(new Color(255, 255, 255, 160));
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawLine(chartLeft - 6, chartBottom, getWidth() - 30, chartBottom);

        g2.dispose();
    }

    private void drawBar(Graphics2D g2, int left, int bottom, int width, int maxBarHeight, double ratio, Color color, String label, double valueMs) {
        int barHeight = Math.max(6, (int) Math.round(maxBarHeight * ratio));
        int top = bottom - barHeight;

        g2.setColor(new Color(0, 0, 0, 65));
        g2.fill(new RoundRectangle2D.Double(left + 4, top + 4, width, barHeight, 22, 22));

        g2.setPaint(new GradientPaint(left, top, color.brighter(), left, bottom, color.darker()));
        g2.fill(new RoundRectangle2D.Double(left, top, width, barHeight, 22, 22));

        g2.setColor(Color.WHITE);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        FontMetrics metrics = g2.getFontMetrics();
        int labelWidth = metrics.stringWidth(label);
        g2.drawString(label, left + (width - labelWidth) / 2, bottom + 22);

        String value = formatValue(valueMs);
        int valueWidth = metrics.stringWidth(value);
        g2.drawString(value, left + (width - valueWidth) / 2, top - 8);
    }

    private String formatValue(double valueMs) {
        if (valueMs < 0.01) {
            return String.format("%.2f µs", valueMs * 1000.0);
        }
        return String.format("%.3f ms", valueMs);
    }
}