import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.RowFilter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class CampusGUI extends JFrame {

    private static final Color PAGE_BACKGROUND = new Color(7, 17, 33);
    private static final Color SIDEBAR_BACKGROUND = new Color(14, 30, 53);
    private static final Color CARD_BACKGROUND = new Color(19, 41, 70);
    private static final Color CARD_EDGE = new Color(85, 141, 190, 70);
    private static final Color ACCENT = new Color(255, 193, 72);
    private static final Color PRIMARY = new Color(81, 195, 166);

    private final Graph graph;
    private final CampusMapPanel mapPanel;
    private final ComparisonChartPanel chartPanel;
    private final JTable floydTable;
    private final JTextArea stepsArea;
    private final JTextArea summaryArea;
    private String fullSummaryText = "";
    private boolean summaryExpanded = false;
    private final JTabbedPane infoTabs;
    private final JLabel algorithmLabel;
    private final JLabel sourceLabel;
    private final JLabel destinationLabel;
    private final JLabel distanceLabel;
    private final javax.swing.JList<String> sourcesList;
    private final JComboBox<String> destinationBox;
    private final JComboBox<String> algorithmBox;
    private FloydResult lastFloydResult;

    public CampusGUI() {
        graph = new Graph();
        loadGraph();

        mapPanel = new CampusMapPanel(graph);
        chartPanel = new ComparisonChartPanel();
        floydTable = new JTable();
        stepsArea = new JTextArea();
        summaryArea = new JTextArea();
        infoTabs = new JTabbedPane();
        algorithmLabel = new JLabel("Ready");
        sourceLabel = new JLabel("-");
        destinationLabel = new JLabel("-");
        distanceLabel = new JLabel("-");
        sourcesList = new javax.swing.JList<String>(buildBuildingNames());
        sourcesList.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        sourcesList.setVisibleRowCount(4);
        if (sourcesList.getModel().getSize() > 0) {
            sourcesList.setSelectedIndex(0);
        }
        destinationBox = new JComboBox<String>(buildBuildingNames());
        if (destinationBox.getItemCount() > 1) {
            destinationBox.setSelectedIndex(1);
        }
        algorithmBox = new JComboBox<String>(new String[] { "Dijkstra", "Floyd-Warshall" });

        configureFrame();
        setContentPane(buildContent());
        updateSummaryPane("Select a source and destination, then run an algorithm.");
        setVisible(true);
    }

    private void configureFrame() {
        setTitle("RVCE Campus Navigation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1380, 860));
        setLocationRelativeTo(null);
        getContentPane().setBackground(PAGE_BACKGROUND);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mapPanel, buildSidebar());
        splitPane.setResizeWeight(0.66);
        splitPane.setDividerLocation(920);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setContinuousLayout(true);

        root.add(splitPane, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        header.setBackground(new Color(9, 20, 39));

        JLabel title = new JLabel("RVCE Campus Navigation");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel subtitle = new JLabel("Interactive map plotting, animated routes, Floyd matrix, runtime chart, and step-by-step calculations.");
        subtitle.setForeground(new Color(220, 231, 245));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel titleBox = new JPanel(new BorderLayout(0, 5));
        titleBox.setOpaque(false);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(subtitle, BorderLayout.SOUTH);

        JLabel status = new JLabel("Shortest Path Visualizer");
        status.setForeground(ACCENT);
        status.setFont(new Font("SansSerif", Font.BOLD, 16));
        status.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titleBox, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(520, 0));
        sidebar.setBackground(SIDEBAR_BACKGROUND);
        sidebar.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel controlCard = buildControlCard();
        controlCard.setPreferredSize(new Dimension(460, 360));

        JSplitPane sidebarSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, controlCard, buildInfoTabs());
        sidebarSplit.setResizeWeight(0.32);
        sidebarSplit.setDividerLocation(380);
        sidebarSplit.setBorder(BorderFactory.createEmptyBorder());
        sidebarSplit.setContinuousLayout(true);

        sidebar.add(sidebarSplit, BorderLayout.CENTER);
        return sidebar;
    }

    private JPanel buildControlCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(CARD_EDGE, 1, true), new EmptyBorder(16, 16, 16, 16)));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;

        JLabel sectionTitle = new JLabel("Route Controls");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        sectionTitle.setForeground(Color.WHITE);
        card.add(sectionTitle, constraints);

        constraints.gridy++;
        JLabel instruction = new JLabel("Select one or more sources, choose a destination, then run an algorithm.");
        instruction.setForeground(new Color(198, 212, 228));
        instruction.setFont(new Font("SansSerif", Font.PLAIN, 12));
        card.add(instruction, constraints);

        constraints.gridy++;
        card.add(buildFieldLabel("Sources"), constraints);
        constraints.gridy++;
        card.add(styledList(sourcesList), constraints);

        constraints.gridy++;
        card.add(buildFieldLabel("Destination"), constraints);
        constraints.gridy++;
        card.add(styledComboBox(destinationBox), constraints);

        constraints.gridy++;
        card.add(buildFieldLabel("Algorithm"), constraints);
        constraints.gridy++;
        card.add(styledComboBox(algorithmBox), constraints);
        // tooltips for clarity
        algorithmBox.setToolTipText("Choose the algorithm used by 'Find Path' and 'Animate' (Dijkstra or Floyd-Warshall)");

        // Update the Algorithm tab whenever the selected algorithm or source/destination changes
        algorithmBox.addActionListener(e -> updateAlgorithmTab());
        // sources list selection should update Algorithm tab
        sourcesList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) updateAlgorithmTab(); });
        destinationBox.addActionListener(e -> updateAlgorithmTab());

        JPanel buttonRow = new JPanel(new GridBagLayout());
        buttonRow.setOpaque(false);
        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.insets = new Insets(4, 4, 4, 4);
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;

        JButton runButton = createAccentButton("Find Path", PRIMARY);
        JButton animateButton = createAccentButton("Animate", ACCENT);
        JButton compareButton = createAccentButton("Compare", new Color(109, 141, 255));
        JButton clearButton = createAccentButton("Reset", new Color(120, 128, 145));

        runButton.setToolTipText("Compute and display the shortest path using the selected algorithm");
        animateButton.setToolTipText("Animate the path traversal using the selected algorithm");
        compareButton.setToolTipText("Compare average runtimes of Dijkstra and Floyd-Warshall (multiple iterations)");
        clearButton.setToolTipText("Reset the map, results and charts");

        runButton.addActionListener(e -> runSelectedAlgorithm(false));
        animateButton.addActionListener(e -> runSelectedAlgorithm(true));
        compareButton.addActionListener(e -> compareRuntime());
        clearButton.addActionListener(e -> resetView());

        buttonConstraints.gridx = 0;
        buttonConstraints.gridy = 0;
        buttonConstraints.weightx = 0.5;
        buttonRow.add(runButton, buttonConstraints);

        buttonConstraints.gridx = 1;
        buttonRow.add(animateButton, buttonConstraints);

        buttonConstraints.gridy = 1;
        buttonConstraints.gridx = 0;
        buttonRow.add(compareButton, buttonConstraints);

        buttonConstraints.gridx = 1;
        // transparent spacer to keep layout aligned
        JLabel spacer = new JLabel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(8, 32));
        buttonRow.add(spacer, buttonConstraints);

        buttonConstraints.gridy = 2;
        buttonConstraints.gridx = 0;
        buttonConstraints.gridwidth = 2;
        buttonRow.add(clearButton, buttonConstraints);

        constraints.gridy++;
        card.add(buttonRow, constraints);

        constraints.gridy++;
        card.add(buildStatusPanel(), constraints);

        constraints.gridy++;
        card.add(buildSummaryCard(), constraints);
        return card;
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;

        JLabel algLabel = new JLabel("Algorithm:");
        algLabel.setForeground(new Color(210, 225, 240));
        algLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(algLabel, c);

        c.gridx = 1;
        algorithmLabel.setForeground(new Color(235, 241, 248));
        algorithmLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(algorithmLabel, c);

        c.gridx = 0;
        c.gridy = 1;
        JLabel src = new JLabel("Source:");
        src.setForeground(new Color(210, 225, 240));
        src.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(src, c);

        c.gridx = 1;
        sourceLabel.setForeground(new Color(235, 241, 248));
        panel.add(sourceLabel, c);

        c.gridx = 0;
        c.gridy = 2;
        JLabel dst = new JLabel("Destination:");
        dst.setForeground(new Color(210, 225, 240));
        dst.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(dst, c);

        c.gridx = 1;
        destinationLabel.setForeground(new Color(235, 241, 248));
        panel.add(destinationLabel, c);

        c.gridx = 0;
        c.gridy = 3;
        JLabel dist = new JLabel("Distance:");
        dist.setForeground(new Color(210, 225, 240));
        dist.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(dist, c);

        c.gridx = 1;
        distanceLabel.setForeground(new Color(235, 241, 248));
        panel.add(distanceLabel, c);

        return panel;
    }

    private JPanel buildSummaryCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setOpaque(false);

        JLabel title = new JLabel("Current Result");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        // action row: Show more / Export
        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setOpaque(false);
        JPanel leftActions = new JPanel(new GridBagLayout());
        leftActions.setOpaque(false);

        JButton toggleButton = new JButton("Show more");
        toggleButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        toggleButton.setToolTipText("Expand to show full steps or collapse to show a summary");
        toggleButton.addActionListener(e -> {
            summaryExpanded = !summaryExpanded;
            toggleButton.setText(summaryExpanded ? "Show less" : "Show more");
            // refresh the visible content
            if (fullSummaryText != null) {
                summaryArea.setText(summaryExpanded ? fullSummaryText : getTruncatedSummary(fullSummaryText));
                summaryArea.setCaretPosition(0);
            }
        });

        JButton exportButton = new JButton("Export");
        exportButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
        exportButton.setToolTipText("Export the current result text to a file");
        exportButton.addActionListener(e -> exportSummaryToFile());

        GridBagConstraints ac = new GridBagConstraints();
        ac.insets = new Insets(0, 0, 0, 6);
        ac.gridx = 0;
        leftActions.add(toggleButton, ac);
        ac.gridx = 1;
        leftActions.add(exportButton, ac);
        actions.add(leftActions, BorderLayout.WEST);

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(new Color(8, 18, 34));
        summaryArea.setForeground(new Color(237, 241, 246));
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        summaryArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        card.add(title, BorderLayout.NORTH);
        card.add(actions, BorderLayout.SOUTH);
        card.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        return card;
    }

    private String getTruncatedSummary(String full) {
        if (full == null || full.isEmpty()) return full;
        final int MAX_STEPS = 10;
        String[] parts = full.split("\n");
        StringBuilder sb = new StringBuilder();
        int stepsIndex = -1;
        for (int i = 0; i < parts.length; i++) {
            sb.append(parts[i]).append('\n');
            if (parts[i].startsWith("Steps:")) {
                stepsIndex = i + 1;
                break;
            }
        }
        if (stepsIndex == -1) return full; // no steps section

        int shown = 0;
        for (int i = stepsIndex; i < parts.length && shown < MAX_STEPS; i++, shown++) {
            sb.append(parts[i]).append('\n');
        }
        int remaining = Math.max(0, parts.length - stepsIndex - shown);
        if (remaining > 0) {
            sb.append("... (" + remaining + " more steps). Click 'Show more' to expand.\n");
        }
        return sb.toString();
    }

    private void exportSummaryToFile() {
        SwingUtilities.invokeLater(() -> {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Save Current Result");
            int choice = chooser.showSaveDialog(this);
            if (choice == javax.swing.JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                try (java.io.FileWriter fw = new java.io.FileWriter(file)) {
                    fw.write(fullSummaryText == null ? summaryArea.getText() : fullSummaryText);
                    javax.swing.JOptionPane.showMessageDialog(this, "Exported to " + file.getAbsolutePath());
                } catch (java.io.IOException ex) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Failed to write file: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private JTabbedPane buildInfoTabs() {
        infoTabs.addTab("Steps", wrapPanel(stepsArea));
        infoTabs.addTab("Algorithm", buildAlgorithmPane());
        infoTabs.addTab("Runtime Chart", wrapChartPanel());
        infoTabs.setBackground(new Color(14, 28, 49));
        infoTabs.setForeground(Color.WHITE);
        infoTabs.setPreferredSize(new Dimension(460, 420));
        return infoTabs;
    }

    private JPanel wrapPanel(JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BACKGROUND);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(9, 20, 38));
        area.setForeground(new Color(235, 241, 248));
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMatrixPane() {
        floydTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        floydTable.setRowHeight(26);
        floydTable.setDefaultEditor(Object.class, null);
        floydTable.setShowGrid(true);
        floydTable.setGridColor(new Color(204, 214, 225));
        floydTable.setBackground(new Color(248, 249, 251));
        floydTable.setForeground(new Color(34, 42, 53));
        floydTable.setFillsViewportHeight(true);
        floydTable.setDefaultRenderer(Object.class, new MatrixRenderer());
        floydTable.setPreferredScrollableViewportSize(new Dimension(420, 300));

        JScrollPane scrollPane = new JScrollPane(floydTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(460, 360));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BACKGROUND);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel wrapChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BACKGROUND);
        chartPanel.setPreferredSize(new Dimension(460, 360));
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private JLabel buildFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(235, 243, 252));
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private JComboBox<String> styledComboBox(JComboBox<String> box) {
        box.setBackground(new Color(244, 247, 250));
        box.setForeground(new Color(28, 35, 45));
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
        box.setMaximumRowCount(8);
        return box;
    }

    private JScrollPane styledList(javax.swing.JList<String> list) {
        list.setBackground(new Color(244, 247, 250));
        list.setForeground(new Color(28, 35, 45));
        list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        list.setVisibleRowCount(6);
        list.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane sp = new JScrollPane(list);
        sp.setPreferredSize(new Dimension(0, 96));
        return sp;
    }

    private JButton createAccentButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setOpaque(true);
        return button;
    }

    private void loadGraph() {
        graph.addNode(1, "Main Stage", 120, 250);
        graph.addNode(2, "Civil Dept", 240, 145);
        graph.addNode(3, "Admin Block", 320, 240);
        graph.addNode(4, "IEM Dept", 430, 130);
        graph.addNode(5, "EEE Dept", 535, 215);
        graph.addNode(6, "CSE Dept", 650, 135);
        graph.addNode(7, "ETE Dept", 755, 245);
        graph.addNode(8, "Chemical Dept", 870, 135);
        graph.addNode(9, "Food Court", 535, 385);
        graph.addNode(10, "Boys Hostel", 345, 505);
        graph.addNode(11, "Library", 225, 392);
        graph.addNode(12, "ECE Dept", 720, 402);
        graph.addNode(13, "RV University", 900, 340);
        graph.addNode(14, "Workshops", 990, 210);

        connect(1, 2);
        connect(1, 3);
        connect(1, 11);
        connect(2, 3);
        connect(2, 11);
        connect(3, 4);
        connect(3, 5);
        connect(3, 9);
        connect(4, 5);
        connect(4, 6);
        connect(5, 6);
        connect(5, 7);
        connect(5, 9);
        connect(6, 7);
        connect(6, 8);
        connect(6, 12);
        connect(7, 8);
        connect(7, 12);
        connect(7, 14);
        connect(8, 13);
        connect(8, 14);
        connect(9, 10);
        connect(9, 11);
        connect(9, 12);
        connect(10, 11);
        connect(10, 12);
        connect(11, 12);
        connect(12, 13);
        connect(13, 14);
    }

    private void connect(int source, int destination) {
        CampusNode sourceNode = graph.getNode(source);
        CampusNode destinationNode = graph.getNode(destination);
        int weight = Math.max(4, (int) Math.round(Math.hypot(sourceNode.getX() - destinationNode.getX(), sourceNode.getY() - destinationNode.getY()) / 18.0));
        graph.addUndirectedEdge(source, destination, weight);
    }

    private String[] buildBuildingNames() {
        List<String> names = new ArrayList<String>();
        for (CampusNode node : graph.getNodes()) {
            names.add(node.getName());
        }
        return names.toArray(new String[0]);
    }

    private int getSelectedNodeId(JComboBox<String> box) {
        String selectedName = (String) box.getSelectedItem();
        for (CampusNode node : graph.getNodes()) {
            if (node.getName().equals(selectedName)) {
                return node.getId();
            }
        }
        return 1;
    }

    private List<Integer> getSelectedSourceIds() {
        List<Integer> ids = new ArrayList<Integer>();
        List<String> selected = sourcesList.getSelectedValuesList();
        for (String name : selected) {
            for (CampusNode node : graph.getNodes()) {
                if (node.getName().equals(name)) {
                    ids.add(node.getId());
                    break;
                }
            }
        }
        return ids;
    }

    private int getFirstSelectedSourceId() {
        List<Integer> ids = getSelectedSourceIds();
        return ids.isEmpty() ? 1 : ids.get(0);
    }

    private void runSelectedAlgorithm(boolean animate) {
        List<Integer> sources = getSelectedSourceIds();
        int destination = getSelectedNodeId(destinationBox);
        String algorithm = (String) algorithmBox.getSelectedItem();

        if (sources.isEmpty()) {
            updateSummaryPane("Select at least one source to compute routes.");
            mapPanel.clearPath();
            stepsArea.setText("");
            algorithmLabel.setText("No source selected");
            destinationLabel.setText(graph.getNode(destination).getName());
            distanceLabel.setText("-");
            return;
        }

        if (sources.size() == 1) {
            int source = sources.get(0);
            if (source == destination) {
                updateSummaryPane("Choose two different locations to see a route.");
                mapPanel.clearPath();
                stepsArea.setText("Source and destination are the same node.");
                algorithmLabel.setText("No route needed");
                sourceLabel.setText(graph.getNode(source).getName());
                destinationLabel.setText(graph.getNode(destination).getName());
                distanceLabel.setText("0");
                return;
            }
        }

        if ("Dijkstra".equals(algorithm)) {
            PathResult best = null;
            int bestSource = -1;
            StringBuilder perSource = new StringBuilder();
            for (int s : sources) {
                PathResult r = DijkstraAlgorithm.shortestPath(graph, s, destination);
                perSource.append(graph.getNode(s).getName()).append(": ");
                perSource.append(r.getDistance() < 0 ? "No path" : r.getDistance()).append(", ");
                perSource.append("runtime=").append(formatNanos(r.getRuntimeNanos())).append('\n');
                if (r.getDistance() >= 0 && (best == null || r.getDistance() < best.getDistance() || (r.getDistance() == best.getDistance() && r.getRuntimeNanos() < best.getRuntimeNanos()))) {
                    best = r;
                    bestSource = s;
                }
            }

            if (best == null) {
                updateSummaryPane("No path found from any selected source to destination.");
                mapPanel.clearPath();
                stepsArea.setText("No route found for the selected sources.");
                algorithmLabel.setText("Dijkstra (no path)");
                sourceLabel.setText("-");
                destinationLabel.setText(graph.getNode(destination).getName());
                distanceLabel.setText("No path");
                return;
            }

            showPathResult("Dijkstra (best)", bestSource, destination, best, animate);
            // append per-source summary to the current summary text
            String combined = buildSummaryText("Dijkstra (best)", graph.getNode(bestSource).getName(), graph.getNode(destination).getName(), best)
                    + "\nPer-source results:\n" + perSource.toString();
            fullSummaryText = combined;
            summaryArea.setText(summaryExpanded ? fullSummaryText : getTruncatedSummary(fullSummaryText));
            summaryArea.setCaretPosition(0);

        } else {
            FloydResult floydResult = FloydWarshall.shortestPaths(graph);
            lastFloydResult = floydResult;
            updateFloydMatrix(floydResult);

            PathResult best = null;
            int bestSource = -1;
            StringBuilder perSource = new StringBuilder();
            for (int s : sources) {
                List<Integer> path = floydResult.reconstructPath(s, destination);
                int dist = floydResult.getDistanceBetween(s, destination);
                PathResult r = new PathResult(path, dist, floydResult.getSteps(), floydResult.getRuntimeNanos());
                perSource.append(graph.getNode(s).getName()).append(": ");
                perSource.append(dist < 0 ? "No path" : dist).append(", runtime=").append(formatNanos(r.getRuntimeNanos())).append('\n');
                if (dist >= 0 && (best == null || dist < best.getDistance() || (dist == best.getDistance() && r.getRuntimeNanos() < best.getRuntimeNanos()))) {
                    best = r;
                    bestSource = s;
                }
            }

            if (best == null) {
                updateSummaryPane("No path found from any selected source to destination (Floyd).");
                mapPanel.clearPath();
                stepsArea.setText("No route found for the selected sources.");
                algorithmLabel.setText("Floyd (no path)");
                sourceLabel.setText("-");
                destinationLabel.setText(graph.getNode(destination).getName());
                distanceLabel.setText("No path");
                return;
            }

            showPathResult("Floyd-Warshall (best)", bestSource, destination, best, animate);
            String combined = buildSummaryText("Floyd-Warshall (best)", graph.getNode(bestSource).getName(), graph.getNode(destination).getName(), best)
                    + "\nPer-source results:\n" + perSource.toString();
            fullSummaryText = combined;
            summaryArea.setText(summaryExpanded ? fullSummaryText : getTruncatedSummary(fullSummaryText));
            summaryArea.setCaretPosition(0);
        }
    }

    private void showPathResult(String algorithm, int source, int destination, PathResult result, boolean animate) {
        String sourceName = graph.getNode(source).getName();
        String destinationName = graph.getNode(destination).getName();

        mapPanel.setHighlightedPath(result.getPath(), animate);
        stepsArea.setText(joinSteps(result.getSteps()));
        stepsArea.setCaretPosition(0);

        algorithmLabel.setText(algorithm);
        sourceLabel.setText(sourceName);
        destinationLabel.setText(destinationName);
        distanceLabel.setText(result.getDistance() < 0 ? "No path" : String.valueOf(result.getDistance()));

        infoTabs.setSelectedIndex(0);

        updateSummaryPane(buildSummaryText(algorithm, sourceName, destinationName, result));
    }

    private void compareRuntime() {
        int source = getFirstSelectedSourceId();
        int destination = getSelectedNodeId(destinationBox);

        long dijkstraStart = System.nanoTime();
        PathResult dijkstraResult = null;
        int iterations = 60;
        for (int index = 0; index < iterations; index++) {
            dijkstraResult = DijkstraAlgorithm.shortestPath(graph, source, destination);
        }
        long dijkstraAverage = (System.nanoTime() - dijkstraStart) / iterations;

        long floydStart = System.nanoTime();
        FloydResult floydResult = null;
        for (int index = 0; index < iterations; index++) {
            floydResult = FloydWarshall.shortestPaths(graph);
        }
        long floydAverage = (System.nanoTime() - floydStart) / iterations;

        chartPanel.setResults(dijkstraAverage / 1_000_000.0, floydAverage / 1_000_000.0, iterations);
        lastFloydResult = floydResult;
        if (floydResult != null) {
            updateFloydMatrix(floydResult);
        }

        String summary = "Runtime comparison completed.\n\n"
                + "Dijkstra average: " + formatMillis(dijkstraAverage) + "\n"
                + "Floyd-Warshall average: " + formatMillis(floydAverage) + "\n\n"
                + "Selected path distance: " + (dijkstraResult == null ? "-" : dijkstraResult.getDistance());
        updateSummaryPane(summary);
        algorithmLabel.setText("Comparison");
        sourceLabel.setText(graph.getNode(source).getName());
        destinationLabel.setText(graph.getNode(destination).getName());
        distanceLabel.setText(dijkstraResult == null || dijkstraResult.getDistance() < 0 ? "No path" : String.valueOf(dijkstraResult.getDistance()));
        infoTabs.setSelectedIndex(2);

        if (dijkstraResult != null) {
            mapPanel.setHighlightedPath(dijkstraResult.getPath(), false);
            stepsArea.setText(joinSteps(dijkstraResult.getSteps()));
            stepsArea.setCaretPosition(0);
        }
    }

    private void showFloydMatrix() {
        FloydResult floydResult = FloydWarshall.shortestPaths(graph);
        lastFloydResult = floydResult;
        updateFloydMatrix(floydResult);
        updateSummaryPane("Floyd-Warshall matrix generated for all buildings.");
        algorithmLabel.setText("Floyd matrix ready");
        stepsArea.setText(joinSteps(floydResult.getSteps()));
        stepsArea.setCaretPosition(0);
        distanceLabel.setText("Matrix computed");
        chartPanel.repaint();
        updateAlgorithmTab();
        infoTabs.setSelectedIndex(1);
    }

    private void resetView() {
        mapPanel.clearPath();
        stepsArea.setText("");
        summaryArea.setText("");
        algorithmLabel.setText("Ready");
        sourceLabel.setText("-");
        destinationLabel.setText("-");
        distanceLabel.setText("-");
        floydTable.setModel(new DefaultTableModel());
        chartPanel.setResults(0, 0, 0);
        lastFloydResult = null;
        updateSummaryPane("View cleared. Choose a source and destination to start again.");
    }

    private void updateFloydMatrix(FloydResult result) {
        List<Integer> nodeOrder = result.getNodeOrder();
        int[][] matrix = result.getDistanceMatrix();

        String[] columnNames = new String[nodeOrder.size() + 1];
        columnNames[0] = "From / To";
        for (int index = 0; index < nodeOrder.size(); index++) {
            columnNames[index + 1] = graph.getNode(nodeOrder.get(index)).getName();
        }

        Object[][] data = new Object[nodeOrder.size()][nodeOrder.size() + 1];
        for (int row = 0; row < nodeOrder.size(); row++) {
            data[row][0] = graph.getNode(nodeOrder.get(row)).getName();
            for (int column = 0; column < nodeOrder.size(); column++) {
                int value = matrix[row][column];
                data[row][column + 1] = value >= 1_000_000_000 ? "∞" : String.valueOf(value);
            }
        }

        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        floydTable.setModel(model);
        floydTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        for (int index = 1; index < floydTable.getColumnCount(); index++) {
            floydTable.getColumnModel().getColumn(index).setPreferredWidth(110);
        }
        floydTable.setDefaultRenderer(Object.class, new MatrixRenderer());
    }

    private void updateSummaryPane(String text) {
        summaryArea.setText(text);
        summaryArea.setCaretPosition(0);
    }

    private String buildSummaryText(String algorithm, String sourceName, String destinationName, PathResult result) {
        StringBuilder builder = new StringBuilder();
        builder.append("Algorithm: ").append(algorithm).append('\n');
        builder.append("Source: ").append(sourceName).append('\n');
        builder.append("Destination: ").append(destinationName).append('\n');
        builder.append("Distance: ").append(result.getDistance() < 0 ? "No path" : result.getDistance()).append('\n');
        builder.append("Route: ").append(formatRoute(result.getPath())).append('\n');
        builder.append("Runtime: ").append(formatNanos(result.getRuntimeNanos())).append('\n');
        builder.append('\n');
        builder.append("Steps:\n");
        for (String step : result.getSteps()) {
            builder.append("- ").append(step).append('\n');
        }
        return builder.toString();
    }

    private String formatRoute(List<Integer> path) {
        if (path == null || path.isEmpty()) {
            return "No path found";
        }

        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < path.size(); index++) {
            if (index > 0) {
                builder.append(" -> ");
            }
            builder.append(graph.getNode(path.get(index)).getName());
        }
        return builder.toString();
    }

    private String joinSteps(List<String> steps) {
        StringBuilder builder = new StringBuilder();
        for (String step : steps) {
            builder.append(step).append('\n');
        }
        return builder.toString();
    }

    private String formatMillis(long nanos) {
        return String.format("%.4f ms", nanos / 1_000_000.0);
    }

    private String formatNanos(long nanos) {
        return nanos / 1_000_000.0 < 1.0 ? String.format("%.2f µs", nanos / 1000.0) : String.format("%.4f ms", nanos / 1_000_000.0);
    }

    private class MatrixRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            component.setFont(new Font("SansSerif", Font.PLAIN, 12));
            if (column == 0) {
                component.setBackground(new Color(228, 237, 246));
            } else if (row == column - 1) {
                component.setBackground(new Color(210, 242, 232));
            } else {
                component.setBackground(row % 2 == 0 ? new Color(250, 251, 252) : new Color(241, 245, 248));
            }
            setHorizontalAlignment(SwingConstants.CENTER);
            return component;
        }
    }

    private JPanel buildAlgorithmPane() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BACKGROUND);

        String alg = (String) algorithmBox.getSelectedItem();
        // Top: filter field for quick searching
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setForeground(new Color(210, 225, 240));
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        JTextField filterField = new JTextField();
        filterField.setToolTipText("Type to filter locations by name (applies to Dijkstra view)");
        top.add(filterLabel, BorderLayout.WEST);
        top.add(filterField, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        if ("Floyd-Warshall".equals(alg)) {
            if (lastFloydResult == null) {
                lastFloydResult = FloydWarshall.shortestPaths(graph);
                updateFloydMatrix(lastFloydResult);
            }
            // improve header font and column widths
            floydTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            floydTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < floydTable.getColumnCount(); i++) {
                floydTable.getColumnModel().getColumn(i).setPreferredWidth(i == 0 ? 140 : 90);
            }
            JScrollPane scrollPane = new JScrollPane(floydTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            panel.add(scrollPane, BorderLayout.CENTER);
        } else {
            int source = getFirstSelectedSourceId();
            List<CampusNode> nodes = graph.getNodes();
            String[] columnNames = new String[] { "Location", "Distance from " + graph.getNode(source).getName() };
            Object[][] data = new Object[nodes.size()][2];
            for (int i = 0; i < nodes.size(); i++) {
                int nodeId = nodes.get(i).getId();
                PathResult pr = DijkstraAlgorithm.shortestPath(graph, source, nodeId);
                data[i][0] = nodes.get(i).getName();
                data[i][1] = pr.getDistance() < 0 ? "∞" : String.valueOf(pr.getDistance());
            }
            DefaultTableModel model = new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            JTable table = new JTable(model);
            table.setFillsViewportHeight(true);
            table.setRowHeight(24);
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            table.getColumnModel().getColumn(0).setPreferredWidth(220);
            table.getColumnModel().getColumn(1).setPreferredWidth(120);

            // add filtering support
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);
            filterField.getDocument().addDocumentListener(new DocumentListener() {
                private void update() {
                    String text = filterField.getText();
                    if (text == null || text.trim().isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 0));
                    }
                }

                @Override
                public void insertUpdate(DocumentEvent e) { update(); }

                @Override
                public void removeUpdate(DocumentEvent e) { update(); }

                @Override
                public void changedUpdate(DocumentEvent e) { update(); }
            });

            JScrollPane sp = new JScrollPane(table);
            sp.setBorder(BorderFactory.createEmptyBorder());
            panel.add(sp, BorderLayout.CENTER);
        }

        return panel;
    }

    private void updateAlgorithmTab() {
        SwingUtilities.invokeLater(() -> {
            try {
                infoTabs.setComponentAt(1, buildAlgorithmPane());
                infoTabs.setTitleAt(1, "Algorithm");
            } catch (Exception ex) {
                // ignore UI update errors
            }
        });
    }
}