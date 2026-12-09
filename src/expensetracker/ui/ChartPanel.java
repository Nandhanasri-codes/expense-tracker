package expensetracker.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChartPanel extends JPanel {

    private List<Object[]> data;

    public ChartPanel() {
        setPreferredSize(new Dimension(450, 300));
        setBackground(Color.WHITE);
    }

    public void setData(List<Object[]> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.BLACK);
        g2.drawString("Expense Distribution by Category", getWidth() / 2 - 90, 20);

        if (data == null || data.isEmpty()) {
            g2.drawString("No data available for selected period", 100, getHeight() / 2);
            return;
        }

        int panelWidth = getWidth();
        int panelHeight = getHeight();
        int padding = 40;
        int labelPadding = 25;

        double maxValue = 0;
        for (Object[] row : data) {
            double val = (Double) row[1];
            if (val > maxValue) maxValue = val;
        }
        if (maxValue == 0) maxValue = 1;

        int chartWidth = panelWidth - 2 * padding;
        int chartHeight = panelHeight - 2 * padding - labelPadding;
        int barWidth = chartWidth / data.size();

        Color[] colors = {Color.BLUE, Color.RED, Color.GREEN, Color.ORANGE, Color.MAGENTA, Color.CYAN, Color.PINK, new Color(128, 0, 128), Color.GRAY};

        // Axes
        g2.drawLine(padding, padding, padding, panelHeight - padding - labelPadding);
        g2.drawLine(padding, panelHeight - padding - labelPadding, panelWidth - padding, panelHeight - padding - labelPadding);

        for (int i = 0; i < data.size(); i++) {
            String category = (String) data.get(i)[0];
            double value = (Double) data.get(i)[1];

            int barHeight = (int) ((value / maxValue) * (chartHeight - 20));
            int x = padding + i * barWidth + 10;
            int y = panelHeight - padding - labelPadding - barHeight;

            g2.setColor(colors[i % colors.length]);
            g2.fillRect(x, y, Math.max(barWidth - 20, 10), barHeight);

            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, Math.max(barWidth - 20, 10), barHeight);
            g2.drawString(String.format("%.2f", value), x, y - 5);

            FontMetrics fm = g2.getFontMetrics();
            int labelWidth = fm.stringWidth(category);
            g2.drawString(category, x + (Math.max(barWidth - 20, 10) - labelWidth) / 2, panelHeight - padding - labelPadding + 15);
        }
    }
}