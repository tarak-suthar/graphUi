package com.tarak.graphui;

import javax.swing.*;
import java.awt.*;

public class GraphCanvas extends JPanel {

    private int[][] matrix = null;
    private boolean directed = false;

    public GraphCanvas() {
        setPreferredSize(new Dimension(600, 600));
        setBackground(Color.WHITE);
    }

    public void updateGraph(int[][] matrix, boolean directed) {
        this.matrix = matrix;
        this.directed = directed;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (matrix == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = matrix.length;

        int radius = 20;
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int circleRadius = Math.min(cx, cy) - 60;

        Point[] points = new Point[n];

        // node positions on a circle
        for (int i = 0; i < n; i++) {
            double angle = (2 * Math.PI * i) / n;
            int x = cx + (int)(circleRadius * Math.cos(angle));
            int y = cy + (int)(circleRadius * Math.sin(angle));
            points[i] = new Point(x, y);
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));

        // draw edges
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) continue; // skip self-loops for now
                if (matrix[i][j] != 0) {
                    Point from = points[i];
                    Point to = points[j];

                    if (directed) {
                        drawArrowEdge(g2, from.x, from.y, to.x, to.y, radius);
                    } else {
                        if (j > i) { // draw undirected edge only once
                            g2.drawLine(from.x, from.y, to.x, to.y);
                        }
                    }
                }
            }
        }

        // weights on edges can be added here if needed
        // draw edge weights
        g2.setColor(Color.BLUE);
        Font originalFont = g2.getFont();
        g2.setFont(originalFont.deriveFont(Font.BOLD, 12f));

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                if (matrix[i][j] != 0) {
                    Point from = points[i];
                    Point to = points[j];

                    // calculate midpoint
                    int midX = (from.x + to.x) / 2;
                    int midY = (from.y + to.y) / 2;

                    // offset slightly for better visibility
                    double dx = to.x - from.x;
                    double dy = to.y - from.y;
                    double length = Math.sqrt(dx * dx + dy * dy);
                    double perpX = -dy / length * 8; // perpendicular offset
                    double perpY = dx / length * 8;

                    int textX = midX + (int)perpX;
                    int textY = midY + (int)perpY;

                    String weight = String.valueOf(matrix[i][j]);
                    FontMetrics fm = g2.getFontMetrics();
                    int textWidth = fm.stringWidth(weight);

                    // draw background rectangle for better readability
                    g2.setColor(Color.WHITE);
                    g2.fillRect(textX - textWidth/2 - 2, textY - fm.getAscent() + 2,
                               textWidth + 4, fm.getHeight());

                    g2.setColor(Color.BLUE);
                    g2.drawString(weight, textX - textWidth/2, textY);

                    // for undirected graphs, only draw weight once
                    if (!directed && j <= i) continue;
                }
            }
        }

        g2.setFont(originalFont);

        // draw nodes
        for (int i = 0; i < n; i++) {
            g2.setColor(Color.ORANGE);
            g2.fillOval(points[i].x - radius, points[i].y - radius, radius*2, radius*2);
            g2.setColor(Color.BLACK);
            g2.drawOval(points[i].x - radius, points[i].y - radius, radius*2, radius*2);

            g2.drawString(String.valueOf(i), points[i].x - 5, points[i].y + 5);
        }

        g2.dispose();
    }

    private void drawArrowEdge(Graphics2D g2, int x1, int y1, int x2, int y2, int nodeRadius) {
        // calculate direction vector
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.sqrt(dx * dx + dy * dy);

        // normalize
        double ux = dx / length;
        double uy = dy / length;

        // shorten line to stop at node edge
        int startX = x1 + (int)(nodeRadius * ux);
        int startY = y1 + (int)(nodeRadius * uy);
        int endX = x2 - (int)(nodeRadius * ux);
        int endY = y2 - (int)(nodeRadius * uy);

        // draw line
        g2.drawLine(startX, startY, endX, endY);

        // draw arrowhead
        int arrowSize = 10;
        double angle = Math.atan2(dy, dx);

        int[] xPoints = new int[3];
        int[] yPoints = new int[3];

        xPoints[0] = endX;
        yPoints[0] = endY;
        xPoints[1] = endX - (int)(arrowSize * Math.cos(angle - Math.PI / 6));
        yPoints[1] = endY - (int)(arrowSize * Math.sin(angle - Math.PI / 6));
        xPoints[2] = endX - (int)(arrowSize * Math.cos(angle + Math.PI / 6));
        yPoints[2] = endY - (int)(arrowSize * Math.sin(angle + Math.PI / 6));

        g2.fillPolygon(xPoints, yPoints, 3);
    }
}

