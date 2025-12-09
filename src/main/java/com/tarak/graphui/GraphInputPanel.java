package com.tarak.graphui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GraphInputPanel extends JPanel {

    private final JTextArea inputArea;
    private final JButton renderButton;
    private final JComboBox<String> typeCombo;
    private final GraphCanvas canvas;

    public GraphInputPanel() {
        setLayout(new BorderLayout());

        inputArea = new JTextArea(6, 40);
        inputArea.setBorder(BorderFactory.createTitledBorder("Paste Edges [u,v],... or [u,v,w],..."));

        renderButton = new JButton("Render Graph");

        typeCombo = new JComboBox<>(new String[]{"Undirected", "Directed"});
        typeCombo.setSelectedIndex(0);

        canvas = new GraphCanvas();

        // inputPanel gets the titled border and contains the combo above the text area
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder());

        JPanel comboRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        comboRow.add(new JLabel("Graph Type:"));
        comboRow.add(typeCombo);

        inputPanel.add(comboRow, BorderLayout.NORTH);
        inputPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(renderButton, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);

        renderButton.addActionListener(e -> {
            boolean directed = "Directed".equals(typeCombo.getSelectedItem());
            int[][] matrix = parseMatrix(inputArea.getText(), directed);
            // ensure canvas has setDirected method
            canvas.updateGraph(matrix, directed);
        });
    }

    // minimal parser: strictly expects [..],[..],[..] format without spaces
    private int[][] parseMatrix(String text, boolean directed) {

        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        text = text.trim();

        // Validate format: must match [num,num] or [num,num,num] patterns separated by commas
        // Pattern allows optional spaces around numbers and commas
        String pattern = "^\\s*\\[\\s*\\d+\\s*,\\s*\\d+\\s*(,\\s*\\d+\\s*)?\\]" +
                "(\\s*,\\s*\\[\\s*\\d+\\s*,\\s*\\d+\\s*(,\\s*\\d+\\s*)?\\])*\\s*$";

        if (!text.matches(pattern)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid format. Expected: [1,2],[2,3],... or [1,2,4],[2,3,5],...",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        try {
            List<List<Integer>> edges = new ArrayList<>();

            List<String> A = splitBracketGroups(text);
            for (String edge : A) {
                edge = edge.replace("[", "").replace("]", "");
                String[] nodes = edge.split(",");
                int from = Integer.parseInt(nodes[0].trim());
                int to = Integer.parseInt(nodes[1].trim());
                if (nodes.length == 3) {
                    int weight = Integer.parseInt(nodes[2].trim());
                    edges.add(List.of(from, to, weight));
                } else edges.add(List.of(from, to));
            }

            int maxNode = -1;
            for (List<Integer> edge : edges) {
                maxNode = Math.max(maxNode, Math.max(edge.get(0), edge.get(1)));
            }

            int[][] matrix = new int[maxNode + 1][maxNode + 1];
            for (List<Integer> edge : edges) {
                int from = edge.get(0);
                int to = edge.get(1);
                if (edge.size() == 3) {
                    int weight = edge.get(2);
                    matrix[from][to] = weight;
                    if (!directed) {
                        matrix[to][from] = weight;
                    }
                    continue;
                }
                matrix[from][to] = 1;
                if (!directed) {
                    matrix[to][from] = 1;
                }
            }
            return matrix;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error parsing input: " + e.getMessage(),
                    "Parsing Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static List<String> splitBracketGroups(String input) {
        List<String> result = new ArrayList<>();
        if (input == null || input.isEmpty()) return result;

        String s = input.trim();
        // remove outer wrapper if it's a single enclosing pair
        // [1,2],[2,3]


        StringBuilder sb = new StringBuilder("" + s.charAt(0));
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == ',' && s.charAt(i - 1) == ']') {
                String part = sb.toString();
                sb = new StringBuilder();
                result.add(part);
            } else {
                sb.append(s.charAt(i));
            }
        }

        if (!sb.isEmpty()) {
            result.add(sb.toString());
        }

        return result;
    }
}

