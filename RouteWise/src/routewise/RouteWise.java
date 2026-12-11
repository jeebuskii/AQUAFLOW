package routewise;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.imageio.ImageIO;
import java.awt.*;
import java.io.IOException;
import java.io.File;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

public class RouteWise extends JFrame {

    // PREMIUM DARK DASHBOARD COLORS
    private static final Color DARK = new Color(13, 18, 30);
    private static final Color PANEL = new Color(23, 31, 48);
    private static final Color CARD = new Color(29, 39, 58);
    private static final Color BLUE = new Color(45, 145, 245);
    private static final Color CYAN = new Color(48, 205, 210);
    private static final Color GREEN = new Color(93, 226, 170);
    private static final Color MUTED = new Color(155, 171, 194);
    private static final Color BORDER = new Color(54, 69, 91);

    private final ArrayList<String> locations = new ArrayList<>();
    private final ArrayList<Edge> roads = new ArrayList<>();

    private JComboBox<String> startBox, endBox, modeBox;
    private JTextArea output;
    private DefaultTableModel tableModel;

    public RouteWise(){
        setTitle("Water Delivery & Logistics Route Optimizer");
        setSize(1280, 820);
        setMinimumSize(new Dimension(1080, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new BorderLayout());
        setContentPane(background);

        initializeLocations();
        initializeRoads();
        initializeUI();
        setVisible(true);
    }

    private void initializeLocations() {
        locations.addAll(Arrays.asList(
                "Timalan", "Ibayo Estacion", "Tramo",
                "Latoria", "Malainen", "Ibayo Silangan"));
        locations.sort(String.CASE_INSENSITIVE_ORDER);
    }

    private void initializeRoads() {
        // Demonstration weights only; verify actual road times and costs.
        roads.add(new Edge("Timalan", "Ibayo Estacion", 8, 15));
        roads.add(new Edge("Timalan", "Latoria", 12, 20));
        roads.add(new Edge("Ibayo Estacion", "Tramo", 5, 10));
        roads.add(new Edge("Ibayo Estacion", "Malainen", 11, 18));
        roads.add(new Edge("Tramo", "Latoria", 7, 12));
        roads.add(new Edge("Tramo", "Ibayo Silangan", 14, 25));
        roads.add(new Edge("Latoria", "Malainen", 6, 11));
        roads.add(new Edge("Malainen", "Ibayo Silangan", 9, 16));
        sortEdges();
    }

    private void initializeUI() {
        // HEADER - no navigation bar
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(22, 28, 20, 28));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 6));
        brand.setOpaque(false);
        JLabel title = createLabel("AQUAFLOW  |  WATER DELIVERY & LOGISTICS", 23);
        title.setForeground(Color.WHITE);
        JLabel subtitle = createLabel(
                "PREMIUM ROUTE OPTIMIZATION  |  DIJKSTRA'S SHORTEST PATH", 12);
        subtitle.setForeground(MUTED);
        brand.add(title);
        brand.add(subtitle);
        header.add(brand, BorderLayout.WEST);

        JLabel status = new JLabel("  SYSTEM READY  ");
        status.setOpaque(true);
        status.setBackground(new Color(25, 75, 67));
        status.setForeground(GREEN);
        status.setFont(new Font("Segoe UI", Font.BOLD, 11));
        status.setBorder(new EmptyBorder(9, 12, 9, 12));
        header.add(status, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // MAIN CONTENT AREA
        JPanel left = new JPanel();
        left.setBackground(new Color(19, 29, 46, 218));
        left.setPreferredSize(new Dimension(365, 720));
        left.setMinimumSize(new Dimension(365, 500));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 1, BORDER),
                new EmptyBorder(22, 20, 20, 20)));

        startBox = new JComboBox<>();
        endBox = new JComboBox<>();
        refreshLocationBoxes();
        startBox.setSelectedItem("Timalan");
        endBox.setSelectedItem("Malainen");
        modeBox = new JComboBox<>(new String[]{
                "Travel Time (minutes)", "Delivery Cost (₱)"});

        styleCombo(startBox);
        styleCombo(endBox);
        styleCombo(modeBox);

        JButton findButton = createButton("FIND SHORTEST ROUTE");
        JButton addLocationButton = createButton("+  ADD LOCATION");
        JButton addRoadButton = createButton("+  ADD ROAD CONNECTION");
        JButton graphButton = createButton("DISPLAY GRAPH DETAILS");
        JButton mapButton = createButton("OPEN GOOGLE MAPS");
        JButton testButton = createButton("RUN SELF-CHECK");
        JButton clearButton = createButton("CLEAR OUTPUT");

        JLabel configTitle = createLabel("ROUTE CONFIGURATION", 14);
        configTitle.setForeground(Color.WHITE);
        configTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        configTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        left.add(configTitle);
        left.add(Box.createVerticalStrut(8));
        JLabel configSub = createLabel("Choose your delivery route", 11);
        configSub.setForeground(MUTED);
        left.add(configSub);
        left.add(Box.createVerticalStrut(25));

        left.add(fieldLabel("STARTING LOCATION"));
        left.add(startBox);
        left.add(Box.createVerticalStrut(18));
        left.add(fieldLabel("DESTINATION"));
        left.add(endBox);
        left.add(Box.createVerticalStrut(18));
        left.add(fieldLabel("OPTIMIZATION WEIGHT"));
        left.add(modeBox);
        left.add(Box.createVerticalStrut(25));

        addButton(left, findButton);
        left.add(Box.createVerticalStrut(8));
        addButton(left, addLocationButton);
        addButton(left, addRoadButton);
        left.add(Box.createVerticalStrut(8));
        addButton(left, graphButton);
        addButton(left, mapButton);
        addButton(left, testButton);
        left.add(Box.createVerticalStrut(8));
        addButton(left, clearButton);

        // Scrollable configuration panel keeps every control accessible on smaller screens.
        JScrollPane leftScroll = new JScrollPane(left);
        leftScroll.setPreferredSize(new Dimension(365, 0));
        leftScroll.setMinimumSize(new Dimension(365, 0));
        leftScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        leftScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 1, BORDER));
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(leftScroll, BorderLayout.WEST);

        // CENTER DASHBOARD
        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(18, 20, 20, 20));

        JPanel overview = new JPanel(new GridLayout(1, 3, 12, 0));
        overview.setOpaque(false);
        overview.add(createInfoCard("TOTAL LOCATIONS", String.valueOf(locations.size()), "GRAPH VERTICES", BLUE));
        overview.add(createInfoCard("ROAD CONNECTIONS", String.valueOf(roads.size()), "UNDIRECTED EDGES", CYAN));
        overview.add(createInfoCard("ALGORITHM", "DIJKSTRA", "SHORTEST PATH", GREEN));
        center.add(overview, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "STARTING POINT", "DESTINATION", "TRAVEL TIME (MIN)", "DELIVERY COST (₱)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable roadTable = new JTable(tableModel);
        roadTable.setRowHeight(32);
        roadTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roadTable.setForeground(new Color(224, 233, 245));
        roadTable.setBackground(new Color(23, 31, 48));
        roadTable.setSelectionBackground(new Color(38, 83, 130));
        roadTable.setSelectionForeground(Color.WHITE);
        roadTable.setGridColor(new Color(45, 58, 77));
        roadTable.setShowVerticalLines(false);
        roadTable.setShowHorizontalLines(true);
        roadTable.setFillsViewportHeight(true);
        roadTable.setIntercellSpacing(new Dimension(0, 1));
        roadTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        roadTable.getTableHeader().setBackground(new Color(36, 51, 73));
        roadTable.getTableHeader().setForeground(new Color(190, 211, 235));
        roadTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        roadTable.getTableHeader().setReorderingAllowed(false);
        refreshRoadTable();

        JScrollPane tableScroll = new JScrollPane(roadTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        tableScroll.getViewport().setBackground(PANEL);
        tableScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);
        JLabel tableTitle = createLabel("ROAD NETWORK / GRAPH EDGES", 16);
        tableTitle.setForeground(Color.WHITE);
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 13));
        output.setBackground(new Color(9, 14, 24));
        output.setForeground(GREEN);
        output.setCaretColor(Color.WHITE);
        output.setSelectionColor(new Color(35, 83, 76));
        output.setMargin(new Insets(15, 16, 15, 16));
        output.setText("AQUAFLOW ROUTE OPTIMIZER\n"
                + "==================================================\n\n"
                + "Welcome to the Water Delivery & Logistics Route Optimizer.\n"
                + "Select a starting location, destination, and optimization weight.\n"
                + "Click FIND SHORTEST ROUTE to execute Dijkstra's algorithm.\n\n"
                + "SYSTEM STATUS: READY");

        JScrollPane outputScroll = new JScrollPane(output);
        outputScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        outputScroll.getViewport().setBackground(new Color(9, 14, 24));
        outputScroll.setPreferredSize(new Dimension(0, 285));

        JPanel outputPanel = new JPanel(new BorderLayout(0, 9));
        outputPanel.setOpaque(false);
        JLabel outputTitle = createLabel("ALGORITHM OUTPUT  /  STEP-BY-STEP TRACE", 15);
        outputTitle.setForeground(Color.WHITE);
        outputPanel.add(outputTitle, BorderLayout.NORTH);
        outputPanel.add(outputScroll, BorderLayout.CENTER);

        JPanel centerStack = new JPanel(new BorderLayout(0, 15));
        centerStack.setOpaque(false);
        centerStack.add(tablePanel, BorderLayout.CENTER);
        centerStack.add(outputPanel, BorderLayout.SOUTH);
        center.add(centerStack, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        findButton.addActionListener(e -> findShortestRoute());
        addLocationButton.addActionListener(e -> addLocation());
        addRoadButton.addActionListener(e -> addRoad());
        graphButton.addActionListener(e -> displayGraph());
        mapButton.addActionListener(e -> openGoogleMaps());
        testButton.addActionListener(e -> runSelfCheck());
        clearButton.addActionListener(e -> output.setText(""));
    }

    // Full-window background image with a dark overlay to keep text readable.
    private static class BackgroundPanel extends JPanel {
        private BufferedImage backgroundImage;

        
    BackgroundPanel() {
        setBackground(DARK);

        try {
            java.net.URL imageURL = getClass().getResource(
                "/images/aquaflow_background.png"
            );

            if (imageURL != null) {
                backgroundImage = ImageIO.read(imageURL);
            } else {
                System.err.println(
                    "Background image not found in resources!"
                );
            }

        } catch (IOException ex) {
            System.err.println(
                "Could not load background image: " + ex.getMessage()
            );
        }
    }


        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            if (backgroundImage != null) {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                g.setColor(new Color(5, 11, 22, 145));
                g.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g.setColor(DARK);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            g.dispose();
        }
    }

    private JLabel fieldLabel(String text) {
        JLabel label = createLabel(text, 11);
        label.setForeground(MUTED);
        label.setBorder(new EmptyBorder(0, 0, 7, 0));
        return label;
    }

    private JPanel createInfoCard(String heading, String value, String note, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(13, 16, 13, 16)));
        JLabel top = createLabel(heading, 10);
        top.setForeground(MUTED);
        JLabel main = createLabel(value, value.length() > 10 ? 17 : 23);
        main.setForeground(accent);
        JLabel bottom = createLabel(note, 10);
        bottom.setForeground(MUTED);
        card.add(top);
        card.add(Box.createVerticalStrut(5));
        card.add(main);
        card.add(Box.createVerticalStrut(3));
        card.add(bottom);
        return card;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setForeground(Color.WHITE);
        combo.setBackground(new Color(37, 49, 69));
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        combo.setPreferredSize(new Dimension(300, 43));
        combo.setFocusable(false);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(7, 9, 7, 9));
                label.setBackground(isSelected ? new Color(43, 91, 143) : new Color(37, 49, 69));
                label.setForeground(Color.WHITE);
                return label;
            }
        });
    }

    private void addButton(JPanel panel, JButton button) {
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(300, 42));
        button.setBackground(button.getText().contains("FIND") ? BLUE : new Color(36, 51, 73));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(button.getText().contains("FIND") ? BLUE : BORDER),
                new EmptyBorder(9, 12, 9, 12)));
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
    }

    private JLabel createLabel(String text, int size) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createButton(String text) {
        return new JButton(text);
    }

    private void refreshLocationBoxes() {
        if (startBox == null || endBox == null) return;
        Object oldStart = startBox.getSelectedItem();
        Object oldEnd = endBox.getSelectedItem();
        startBox.removeAllItems();
        endBox.removeAllItems();
        for (String location : locations) {
            startBox.addItem(location);
            endBox.addItem(location);
        }
        if (oldStart != null && locations.contains(oldStart.toString()))
            startBox.setSelectedItem(oldStart);
        if (oldEnd != null && locations.contains(oldEnd.toString()))
            endBox.setSelectedItem(oldEnd);
    }

    // FEATURE 1: GRAPH INPUT - allow the user to add a new vertex/location.
    private void addLocation() {
        String name = JOptionPane.showInputDialog(this,
                "Enter the name of the new delivery location:",
                "Add Location", JOptionPane.PLAIN_MESSAGE);

        if (name == null) return; // User cancelled.

        name = name.trim().replaceAll("\\s+", " ");
        if (name.isEmpty()) {
            showError("Location name cannot be empty.");
            return;
        }

        for (String location : locations) {
            if (location.equalsIgnoreCase(name)) {
                showError("That location already exists.");
                return;
            }
        }

        locations.add(name);
        locations.sort(String.CASE_INSENSITIVE_ORDER);
        refreshLocationBoxes();
        refreshRoadTable();

        output.setText("GRAPH UPDATED\\n"
                + "New vertex added: " + name + "\\n"
                + "Graph order (vertices): " + locations.size() + "\\n"
                + "Graph size (edges): " + roads.size() + "\\n\\n"
                + "Add road connections to connect this location to the graph.");
        output.setCaretPosition(0);
    }

    // FEATURE 1: GRAPH INPUT - add an undirected weighted edge.
    private void addRoad() {
        if (locations.size() < 2) {
            showError("At least two vertices are required.");
            return;
        }

        JComboBox<String> from = new JComboBox<>(locations.toArray(String[]::new));
        JComboBox<String> to = new JComboBox<>(locations.toArray(String[]::new));
        to.setSelectedIndex(1);
        JTextField timeField = new JTextField();
        JTextField costField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Starting Location:"));
        form.add(from);
        form.add(new JLabel("Destination:"));
        form.add(to);
        form.add(new JLabel("Travel Time (minutes):"));
        form.add(timeField);
        form.add(new JLabel("Delivery Cost (₱):"));
        form.add(costField);

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Add Undirected Road Connection",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        try {
            String a = (String) from.getSelectedItem();
            String b = (String) to.getSelectedItem();
            if (a == null || b == null || !locations.contains(a) || !locations.contains(b))
                throw new IllegalArgumentException("Select two existing graph vertices.");
            if (a.equals(b))
                throw new IllegalArgumentException("A road cannot connect a location to itself.");

            double minutes = Double.parseDouble(timeField.getText().trim());
            double cost = Double.parseDouble(costField.getText().trim());

            if (!Double.isFinite(minutes) || !Double.isFinite(cost)
                    || minutes < 0 || cost < 0)
                throw new IllegalArgumentException(
                        "Weights must be finite, non-negative numbers.");
            if (findEdge(a, b) != null)
                throw new IllegalArgumentException(
                        "This undirected road connection already exists.");

            roads.add(new Edge(a, b, minutes, cost));
            sortEdges();
            refreshRoadTable();
            JOptionPane.showMessageDialog(this,
                    "Road connection successfully added.",
                    "Graph Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            showError("Travel time and cost must be numeric.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private Edge findEdge(String a, String b) {
        for (Edge edge : roads) {
            if ((edge.from.equals(a) && edge.to.equals(b))
                    || (edge.from.equals(b) && edge.to.equals(a)))
                return edge;
        }
        return null;
    }

    private void sortEdges() {
        roads.sort(Comparator
                .comparing((Edge e) -> smallerName(e.from, e.to),
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(e -> largerName(e.from, e.to),
                        String.CASE_INSENSITIVE_ORDER));
    }

    private String smallerName(String a, String b) {
        return a.compareToIgnoreCase(b) <= 0 ? a : b;
    }

    private String largerName(String a, String b) {
        return a.compareToIgnoreCase(b) <= 0 ? b : a;
    }

    private void refreshRoadTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        for (Edge edge : roads) {
            tableModel.addRow(new Object[]{
                    edge.from, edge.to, format(edge.time), format(edge.cost)});
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    // FEATURE 2: GRAPH DISPLAY - adjacency list, degrees, order, size, edge list.
    private void displayGraph() {
        StringBuilder text = new StringBuilder();
        Map<String, List<Edge>> adjacency = buildAdjacency();

        text.append("WATER DELIVERY GRAPH\n");
        text.append("==================================================\n");
        text.append("GRAPH TYPE: Weighted, Undirected Graph\n");
        text.append("ORDER (number of vertices): ").append(locations.size()).append("\n");
        text.append("SIZE (number of edges): ").append(roads.size()).append("\n\n");
        text.append("DEGREE OF EVERY VERTEX\n");
        text.append("--------------------------------------------------\n");
        text.append(String.format("%-25s %s%n", "VERTEX", "DEGREE"));

        for (String vertex : sortedLocations()) {
            text.append(String.format("%-25s %d%n",
                    vertex, adjacency.get(vertex).size()));
        }

        text.append("\nADJACENCY LIST\n");
        text.append("--------------------------------------------------\n");
        for (String vertex : sortedLocations()) {
            List<Edge> incident = adjacency.get(vertex);
            text.append(vertex).append(" (degree ").append(incident.size()).append("):\n");
            if (incident.isEmpty()) text.append("   (no adjacent vertices)\n");
            for (Edge edge : incident) {
                text.append("   -> ").append(edge.other(vertex))
                        .append(" | Time: ").append(format(edge.time))
                        .append(" min | Cost: ₱").append(format(edge.cost)).append("\n");
            }
            text.append("\n");
        }

        text.append("EDGE LIST\n--------------------------------------------------\n");
        for (Edge edge : roads) {
            text.append(edge.from).append(" <--> ").append(edge.to)
                    .append(" | Time: ").append(format(edge.time))
                    .append(" | Cost: ₱").append(format(edge.cost)).append("\n");
        }

        output.setText(text.toString());
        output.setCaretPosition(0);
        showGraphVisualization(text.toString());
    }

    private Map<String, List<Edge>> buildAdjacency() {
        Map<String, List<Edge>> graph = new LinkedHashMap<>();
        for (String location : sortedLocations())
            graph.put(location, new ArrayList<>());

        for (Edge edge : roads) {
            if (graph.containsKey(edge.from) && graph.containsKey(edge.to)) {
                graph.get(edge.from).add(edge);
                graph.get(edge.to).add(edge);
            }
        }

        for (Map.Entry<String, List<Edge>> entry : graph.entrySet()) {
            String vertex = entry.getKey();
            entry.getValue().sort(Comparator.comparing(
                    edge -> edge.other(vertex), String.CASE_INSENSITIVE_ORDER));
        }
        return graph;
    }

    private List<String> sortedLocations() {
        ArrayList<String> sorted = new ArrayList<>(locations);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        return sorted;
    }

    // FEATURE 3 & 4: DIJKSTRA SHORTEST PATH AND STEP-BY-STEP TRACE.
    private void findShortestRoute() {
        String start = (String) startBox.getSelectedItem();
        String destination = (String) endBox.getSelectedItem();

        if (start == null || destination == null
                || !locations.contains(start) || !locations.contains(destination)) {
            showError("Please select a valid starting vertex and destination.");
            return;
        }

        boolean useTime = modeBox.getSelectedIndex() == 0;
        DijkstraResult result = runDijkstra(locations, roads, start, useTime);
        if (result.error != null) {
            showError(result.error);
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("DIJKSTRA'S SHORTEST PATH ALGORITHM\n");
        report.append("==================================================\n");
        report.append("Graph: Weighted and Undirected\n");
        report.append("Start Vertex: ").append(start).append("\n");
        report.append("End Vertex: ").append(destination).append("\n");
        report.append("Selected Weight: ")
                .append(useTime ? "Travel Time (minutes)" : "Delivery Cost (₱)")
                .append("\n\n");
        report.append("HOW TO READ THE TRACE\n");
        report.append("1. INF means no route has been discovered yet.\n");
        report.append("2. Candidate = current distance + road weight.\n");
        report.append("3. UPDATE means a shorter distance was found.\n");
        report.append("4. NO UPDATE means the existing distance is shorter or equal.\n");
        report.append("5. The smallest unfinalized distance is selected next.\n\n");
        report.append(result.trace);

        if (start.equals(destination)) {
            report.append("\nTHEME ANSWER\n");
            report.append("The starting location and destination are the same.\n");
            report.append("No road travel is required. Shortest weight = 0.\n");
            output.setText(report.toString());
            output.setCaretPosition(0);
            showRouteMap(start, destination,
                    Collections.singletonList(start), useTime, 0, 0);
            return;
        }

        if (!result.distance.containsKey(destination)
                || Double.isInfinite(result.distance.get(destination))) {
            report.append("\nNO AVAILABLE ROUTE\n");
            report.append("The destination is disconnected from the starting vertex.\n");
            report.append("Please add a road connection or choose another destination.\n");
            output.setText(report.toString());
            output.setCaretPosition(0);
            return;
        }

        List<String> path = reconstructPath(start, destination, result.previous);
        if (path.isEmpty()) {
            report.append("\nERROR: Could not reconstruct the shortest path.\n");
            output.setText(report.toString());
            return;
        }

        double totalTime = 0, totalCost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Edge edge = findEdge(path.get(i), path.get(i + 1));
            if (edge == null) {
                report.append("\nERROR: A road in the reconstructed path is missing.\n");
                output.setText(report.toString());
                return;
            }
            totalTime += edge.time;
            totalCost += edge.cost;
        }

        report.append("\nFINAL RESULT\n");
        report.append("==================================================\n");
        report.append("Shortest Path: ").append(String.join(" -> ", path)).append("\n");
        report.append("Minimum ")
                .append(useTime ? "Travel Time: " : "Delivery Cost: ₱")
                .append(format(result.distance.get(destination)))
                .append(useTime ? " minutes\n" : "\n");
        report.append("Total Travel Time on selected path: ")
                .append(format(totalTime)).append(" minutes\n");
        report.append("Total Delivery Cost on selected path: ₱")
                .append(format(totalCost)).append("\n\n");
        report.append("THEME ANSWER\n");
        report.append("==================================================\n");
        report.append("The most efficient delivery route from ")
                .append(start).append(" to ").append(destination)
                .append(" based on ")
                .append(useTime ? "travel time" : "delivery cost").append(" is:\n");
        report.append(String.join(" -> ", path)).append("\n");
        report.append("The total optimized ")
                .append(useTime ? "travel time is " : "delivery cost is ₱")
                .append(format(result.distance.get(destination)))
                .append(useTime ? " minutes.\n" : ".\n");
        report.append("The other metric for this selected path is ")
                .append(useTime ? "₱" + format(totalCost) + " delivery cost.\n"
                        : format(totalTime) + " minutes travel time.\n");

        output.setText(report.toString());
        output.setCaretPosition(0);
        showRouteMap(start, destination, path, useTime, totalTime, totalCost);
    }

    private static DijkstraResult runDijkstra(
            List<String> vertices, List<Edge> edges, String start, boolean useTime) {

        DijkstraResult result = new DijkstraResult();
        if (start == null || !vertices.contains(start)) {
            result.error = "Start vertex does not exist.";
            return result;
        }

        Map<String, List<Edge>> graph = new LinkedHashMap<>();
        ArrayList<String> ordered = new ArrayList<>(vertices);
        ordered.sort(String.CASE_INSENSITIVE_ORDER);

        for (String vertex : ordered) {
            graph.put(vertex, new ArrayList<>());
            result.distance.put(vertex, Double.POSITIVE_INFINITY);
        }

        for (Edge edge : edges) {
            if (edge == null || !graph.containsKey(edge.from)
                    || !graph.containsKey(edge.to)) {
                result.error = "An edge references a vertex that does not exist.";
                return result;
            }
            double weight = useTime ? edge.time : edge.cost;
            if (!Double.isFinite(weight) || weight < 0) {
                result.error = "Dijkstra requires finite, non-negative weights.";
                return result;
            }
            graph.get(edge.from).add(edge);
            graph.get(edge.to).add(edge);
        }

        Comparator<Node> comparator = Comparator
                .comparingDouble((Node n) -> n.distance)
                .thenComparing(n -> n.name, String.CASE_INSENSITIVE_ORDER);
        PriorityQueue<Node> queue = new PriorityQueue<>(comparator);
        Set<String> finalized = new HashSet<>();

        result.distance.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        StringBuilder trace = new StringBuilder();
        trace.append("INITIAL DISTANCE TABLE\n");
        appendDistanceTable(trace, ordered, result.distance);
        trace.append("\n");

        int step = 1;
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            double best = result.distance.get(current.name);
            if (Double.compare(current.distance, best) != 0) continue;
            if (!finalized.add(current.name)) continue;

            result.finalizedOrder.add(current.name);
            trace.append("STEP ").append(step++).append("\n");
            trace.append("Finalize vertex: ").append(current.name).append("\n");
            trace.append("Final distance: ").append(format(current.distance)).append("\n");
            trace.append("Check adjacent vertices:\n");

            List<Edge> incident = graph.get(current.name);
            incident.sort(Comparator.comparing(
                    edge -> edge.other(current.name), String.CASE_INSENSITIVE_ORDER));
            if (incident.isEmpty()) trace.append("  No adjacent vertices.\n");

            for (Edge edge : incident) {
                String neighbor = edge.other(current.name);
                if (finalized.contains(neighbor)) {
                    trace.append("  ").append(neighbor)
                            .append(": already finalized; skip.\n");
                    continue;
                }

                double weight = useTime ? edge.time : edge.cost;
                double candidate = current.distance + weight;
                double old = result.distance.get(neighbor);

                trace.append("  ").append(current.name).append(" -> ").append(neighbor)
                        .append(" | edge weight = ").append(format(weight))
                        .append(" | candidate = ").append(format(candidate))
                        .append(" | old = ").append(formatDistance(old));

                int comparison = Double.compare(candidate, old);
                if (comparison < 0) {
                    result.distance.put(neighbor, candidate);
                    result.previous.put(neighbor, current.name);
                    queue.add(new Node(neighbor, candidate));
                    trace.append(" | UPDATE\n");
                } else if (comparison == 0) {
                    String oldParent = result.previous.get(neighbor);
                    if (oldParent == null
                            || current.name.compareToIgnoreCase(oldParent) < 0) {
                        result.previous.put(neighbor, current.name);
                        trace.append(" | EQUAL distance; choose alphabetical predecessor\n");
                    } else {
                        trace.append(" | EQUAL distance; keep existing predecessor\n");
                    }
                } else {
                    trace.append(" | NO UPDATE\n");
                }
            }

            trace.append("\nDISTANCE TABLE AFTER FINALIZING ")
                    .append(current.name).append("\n");
            appendDistanceTable(trace, ordered, result.distance);
            trace.append("\n");
        }

        result.trace = trace.toString();
        return result;
    }

    private static void appendDistanceTable(
            StringBuilder text, List<String> vertices, Map<String, Double> distances) {
        text.append(String.format("%-25s %s%n",
                "VERTEX", "TENTATIVE / FINAL DISTANCE"));
        text.append("-----------------------------------------------\n");
        for (String vertex : vertices) {
            text.append(String.format("%-25s %s%n",
                    vertex, formatDistance(distances.get(vertex))));
        }
    }

    private static List<String> reconstructPath(
            String start, String destination, Map<String, String> previous) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;
        Set<String> guard = new HashSet<>();
        while (current != null && guard.add(current)) {
            path.addFirst(current);
            if (current.equals(start)) return path;
            current = previous.get(current);
        }
        return Collections.emptyList();
    }

    // FEATURE 5: OPEN GOOGLE MAPS USING THE DIJKSTRA-SELECTED STOP ORDER.
    private void openGoogleMaps() {
        String start = (String) startBox.getSelectedItem();
        String destination = (String) endBox.getSelectedItem();
        if (start == null || destination == null) {
            showError("Please select a valid starting point and destination.");
            return;
        }

        boolean useTime = modeBox.getSelectedIndex() == 0;
        DijkstraResult result = runDijkstra(locations, roads, start, useTime);
        if (result.error != null) {
            showError(result.error);
            return;
        }
        if (Double.isInfinite(result.distance.get(destination))) {
            showError("No route exists between the selected locations.");
            return;
        }

        List<String> path = reconstructPath(start, destination, result.previous);
        if (path.isEmpty()) {
            showError("Unable to reconstruct the selected route.");
            return;
        }

        try {
            StringBuilder url = new StringBuilder(
                    "https://www.google.com/maps/dir/?api=1");
            String origin = path.get(0) + ", Naic, Cavite, Philippines";
            String end = path.get(path.size() - 1)
                    + ", Naic, Cavite, Philippines";
            url.append("&origin=").append(encode(origin));
            url.append("&destination=").append(encode(end));

            if (path.size() > 2) {
                url.append("&waypoints=");
                for (int i = 1; i < path.size() - 1; i++) {
                    if (i > 1) url.append("%7C");
                    url.append(encode(path.get(i)
                            + ", Naic, Cavite, Philippines"));
                }
            }
            url.append("&travelmode=driving");

            if (!Desktop.isDesktopSupported()) {
                showError("This computer does not support opening a browser.");
                return;
            }
            Desktop.getDesktop().browse(URI.create(url.toString()));
            output.setText("""
                           GOOGLE MAPS DIRECTIONS
                           ==================================================
                           Dijkstra-selected stop order:
                           """
                    + String.join(" -> ", path) + "\n\n"
                    + "Google Maps is opening the driving directions.\n"
                    + "The graph weights determine the Dijkstra stop sequence.\n"
                    + "Sample weights are not live traffic data.");
            output.setCaretPosition(0);
        } catch (IOException ex) {
            showError("Unable to open Google Maps: " + ex.getMessage());
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // FEATURE 6: SELF-CHECK WITH BUILT-IN TEST GRAPHS.
    private void runSelfCheck() {
        StringBuilder report = new StringBuilder();
        int passed = 0, failed = 0;
        report.append("DIJKSTRA SELF-CHECK AND BUILT-IN TEST GRAPHS\n");
        report.append("==================================================\n\n");

        List<String> v1 = Arrays.asList("A", "B", "C", "D");
        List<Edge> e1 = Arrays.asList(
                new Edge("A", "B", 4, 4), new Edge("A", "C", 1, 1),
                new Edge("C", "B", 2, 2), new Edge("B", "D", 1, 1),
                new Edge("C", "D", 5, 5));
        DijkstraResult t1 = runDijkstra(v1, e1, "A", true);
        List<String> p1 = reconstructPath("A", "D", t1.previous);
        boolean ok1 = t1.error == null
                && p1.equals(Arrays.asList("A", "C", "B", "D"))
                && Double.compare(t1.distance.get("D"), 4.0) == 0;
        passed += ok1 ? 1 : 0;
        failed += ok1 ? 0 : 1;
        appendTest(report, "TEST 1: Shortest path calculation",
                "Expected A -> C -> B -> D, weight 4",
                "Actual " + p1 + ", weight " + formatDistance(t1.distance.get("D")), ok1);

        List<String> v2 = Arrays.asList("P", "Q", "R", "S");
        List<Edge> e2 = Arrays.asList(
                new Edge("P", "Q", 1, 1), new Edge("P", "R", 1, 1),
                new Edge("Q", "S", 2, 2), new Edge("R", "S", 2, 2));
        DijkstraResult t2 = runDijkstra(v2, e2, "P", true);
        List<String> p2 = reconstructPath("P", "S", t2.previous);
        boolean ok2 = t2.error == null
                && p2.equals(Arrays.asList("P", "Q", "S"))
                && Double.compare(t2.distance.get("S"), 3.0) == 0;
        passed += ok2 ? 1 : 0;
        failed += ok2 ? 0 : 1;
        appendTest(report, "TEST 2: Equal-weight tie-breaking",
                "Expected P -> Q -> S, weight 3",
                "Actual " + p2 + ", weight " + formatDistance(t2.distance.get("S")), ok2);

        List<String> v3 = Arrays.asList("North", "South", "Island");
        List<Edge> e3 = Collections.singletonList(new Edge("North", "South", 3, 3));
        DijkstraResult t3 = runDijkstra(v3, e3, "North", true);
        boolean ok3 = t3.error == null && Double.isInfinite(t3.distance.get("Island"));
        passed += ok3 ? 1 : 0;
        failed += ok3 ? 0 : 1;
        appendTest(report, "TEST 3: Disconnected graph",
                "Expected Island unreachable from North",
                ok3 ? "Island is unreachable" : "Unexpected reachable result", ok3);

        DijkstraResult t4 = runDijkstra(v1, e1, "A", true);
        boolean ok4 = t4.error == null
                && Double.compare(t4.distance.get("A"), 0.0) == 0
                && reconstructPath("A", "A", t4.previous)
                        .equals(Collections.singletonList("A"));
        passed += ok4 ? 1 : 0;
        failed += ok4 ? 0 : 1;
        appendTest(report, "TEST 4: Same start and destination",
                "Expected A -> A, weight 0",
                "Actual distance " + formatDistance(t4.distance.get("A")), ok4);

        List<Edge> invalid = Collections.singletonList(new Edge("A", "B", -2, 1));
        DijkstraResult t5 = runDijkstra(Arrays.asList("A", "B"), invalid, "A", true);
        boolean ok5 = t5.error != null;
        passed += ok5 ? 1 : 0;
        failed += ok5 ? 0 : 1;
        appendTest(report, "TEST 5: Negative weight validation",
                "Expected negative weight rejected",
                ok5 ? "Rejected" : "Not rejected", ok5);

        boolean valid = validateCurrentGraph();
        report.append("\nCURRENT NAIC GRAPH VALIDATION\n");
        report.append("Vertices (order): ").append(locations.size()).append("\n");
        report.append("Edges (size): ").append(roads.size()).append("\n");
        report.append("No invalid endpoints, negative weights, or duplicate edges: ")
                .append(valid ? "YES" : "NO").append("\n");
        report.append("CURRENT GRAPH: ").append(valid ? "VALID" : "INVALID").append("\n");
        report.append("\nSELF-CHECK SUMMARY\n");
        report.append("Passed: ").append(passed).append("\n");
        report.append("Failed: ").append(failed).append("\n");
        report.append("Overall: ")
                .append(failed == 0 && valid ? "ALL TESTS PASSED" : "CHECK FAILED TESTS")
                .append("\n");

        output.setText(report.toString());
        output.setCaretPosition(0);
    }

    private void appendTest(StringBuilder report, String name,
                            String expected, String actual, boolean passed) {
        report.append(name).append("\n");
        report.append(expected).append("\n");
        report.append(actual).append("\n");
        report.append("RESULT: ").append(passed ? "PASSED" : "FAILED").append("\n\n");
    }

    private boolean validateCurrentGraph() {
        Set<String> known = new HashSet<>(locations);
        Set<String> unique = new HashSet<>();
        for (Edge edge : roads) {
            if (!known.contains(edge.from) || !known.contains(edge.to)
                    || edge.from.equals(edge.to)
                    || !Double.isFinite(edge.time) || !Double.isFinite(edge.cost)
                    || edge.time < 0 || edge.cost < 0) return false;
            String first = smallerName(edge.from, edge.to).toLowerCase(Locale.ROOT);
            String second = largerName(edge.from, edge.to).toLowerCase(Locale.ROOT);
            if (!unique.add(first + "|" + second)) return false;
        }
        return true;
    }

    // VISUAL ROUTE MAP: schematic diagram, not real geographic road geometry.
    private void showRouteMap(String start, String destination,
                              List<String> path, boolean useTime,
                              double totalTime, double totalCost) {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(DARK);
        container.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel heading = new JLabel("OPTIMIZED DELIVERY ROUTE  |  GREEN = SHORTEST PATH");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        double optimizedWeight = useTime ? totalTime : totalCost;
        String optimizedValue = useTime
                ? format(optimizedWeight) + " minutes"
                : "₱" + format(optimizedWeight);
        JLabel summary = new JLabel("Start: " + start
                + "     Destination: " + destination
                + "     Optimized by: "
                + (useTime ? "Travel Time" : "Delivery Cost")
                + "     Minimum: " + optimizedValue);
        summary.setForeground(Color.LIGHT_GRAY);

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 5));
        top.setBackground(DARK);
        top.add(heading);
        top.add(summary);

        MapDrawingPanel map = new MapDrawingPanel(locations, roads, path, false);

        JTextArea directions = new JTextArea();
        directions.setEditable(false);
        directions.setFont(new Font("Consolas", Font.PLAIN, 13));
        directions.setBackground(new Color(12, 19, 31));
        directions.setForeground(GREEN);
        directions.setMargin(new Insets(10, 12, 10, 12));

        StringBuilder steps = new StringBuilder();
        steps.append("DELIVERY DIRECTIONS\n");
        steps.append("========================================\n");
        for (int i = 0; i < path.size(); i++) {
            steps.append(i + 1).append(". ");
            if (i == 0) steps.append("START at ");
            else if (i == path.size() - 1) steps.append("ARRIVE at ");
            else steps.append("Proceed to ");
            steps.append(path.get(i)).append("\n");
            if (i < path.size() - 1) {
                steps.append("   Next connection: ")
                        .append(path.get(i)).append(" -> ")
                        .append(path.get(i + 1)).append("\n");
            }
        }
        steps.append("\nROUTE SUMMARY\n");
        steps.append("----------------------------------------\n");
        steps.append("Shortest route: ").append(String.join(" -> ", path)).append("\n");
        steps.append("Total travel time: ").append(format(totalTime)).append(" minutes\n");
        steps.append("Total delivery cost: ₱").append(format(totalCost)).append("\n");
        directions.setText(steps.toString());

        JScrollPane directionScroll = new JScrollPane(directions);
        directionScroll.setPreferredSize(new Dimension(850, 150));
        container.add(top, BorderLayout.NORTH);
        container.add(map, BorderLayout.CENTER);
        container.add(directionScroll, BorderLayout.SOUTH);
        showVisualDialog("Shortest Delivery Route", container);
    }

    // VISUAL GRAPH: displays all vertices and every weighted edge.
    private void showGraphVisualization(String graphDetails) {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(DARK);
        container.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel heading = new JLabel("WEIGHTED UNDIRECTED GRAPH");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 19));

        MapDrawingPanel graph = new MapDrawingPanel(
                locations, roads, Collections.emptyList(), true);

        JTextArea details = new JTextArea(graphDetails);
        details.setEditable(false);
        details.setFont(new Font("Consolas", Font.PLAIN, 12));
        details.setBackground(new Color(12, 19, 31));
        details.setForeground(GREEN);
        details.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane detailScroll = new JScrollPane(details);
        detailScroll.setPreferredSize(new Dimension(850, 200));
        container.add(heading, BorderLayout.NORTH);
        container.add(graph, BorderLayout.CENTER);
        container.add(detailScroll, BorderLayout.SOUTH);
        showVisualDialog("Graph Visualization and Details", container);
    }

    private void showVisualDialog(String title, JPanel content) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        dialog.setSize(1000, 760);
        dialog.setMinimumSize(new Dimension(850, 650));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Java Graphics2D drawing panel for both map and graph.
    private static class MapDrawingPanel extends JPanel {
        private final List<String> vertices;
        private final List<Edge> edges;
        private final List<String> selectedPath;
        private final boolean graphMode;
        private Map<String, Point> positions;

        private final Color bg = new Color(13, 18, 30);
        private final Color road = new Color(95, 110, 130);
        private final Color route = new Color(45, 205, 125);
        private final Color startColor = new Color(50, 210, 120);
        private final Color endColor = new Color(240, 75, 75);
        private final Color nodeColor = new Color(45, 125, 220);

        MapDrawingPanel(List<String> vertices, List<Edge> edges,
                        List<String> selectedPath, boolean graphMode) {
            this.vertices = new ArrayList<>(vertices);
            this.edges = new ArrayList<>(edges);
            this.selectedPath = new ArrayList<>(selectedPath);
            this.graphMode = graphMode;
            setBackground(bg);
            setPreferredSize(new Dimension(900, 500));
        }

        private void calculatePositions(int width, int height) {
            positions = new LinkedHashMap<>();
            int count = vertices.size();
            if (count == 0) return;
            int centerX = width / 2, centerY = height / 2;
            int radiusX = Math.max(100, width / 2 - 145);
            int radiusY = Math.max(80, height / 2 - 105);

            for (int i = 0; i < count; i++) {
                double angle = -Math.PI / 2 + 2 * Math.PI * i / count;
                int x = centerX + (int) (radiusX * Math.cos(angle));
                int y = centerY + (int) (radiusY * Math.sin(angle));
                positions.put(vertices.get(i), new Point(x, y));
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            calculatePositions(getWidth(), getHeight());

            // Draw edges before nodes so node circles cover line endpoints.
            for (Edge edge : edges) {
                Point a = positions.get(edge.from), b = positions.get(edge.to);
                if (a == null || b == null) continue;
                boolean highlighted = !graphMode && isInSelectedPath(edge.from, edge.to);
                g.setColor(highlighted ? route : road);
                g.setStroke(new BasicStroke(highlighted ? 5f : 2f));
                g.drawLine(a.x, a.y, b.x, b.y);
                if (highlighted) drawArrow(g, a, b);

                String weight = "T:" + format(edge.time)
                        + " | ₱" + format(edge.cost);
                int midX = (a.x + b.x) / 2, midY = (a.y + b.y) / 2;
                g.setFont(new Font("Arial", Font.BOLD, 11));
                FontMetrics fm = g.getFontMetrics();
                int tw = fm.stringWidth(weight);
                g.setColor(new Color(12, 19, 31));
                g.fillRoundRect(midX - tw / 2 - 5, midY - 10, tw + 10, 20, 8, 8);
                g.setColor(Color.WHITE);
                g.drawString(weight, midX - tw / 2, midY + 4);
            }

            // Draw vertices.
            for (String vertex : vertices) {
                Point p = positions.get(vertex);
                if (p == null) continue;
                Color color = nodeColor;
                if (!graphMode && !selectedPath.isEmpty()) {
                    if (vertex.equals(selectedPath.get(0))) color = startColor;
                    else if (vertex.equals(selectedPath.get(selectedPath.size() - 1)))
                        color = endColor;
                    else if (selectedPath.contains(vertex)) color = route;
                }

                g.setColor(color);
                g.fillOval(p.x - 18, p.y - 18, 36, 36);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawOval(p.x - 18, p.y - 18, 36, 36);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                FontMetrics fm = g.getFontMetrics();
                int labelWidth = fm.stringWidth(vertex);
                g.drawString(vertex, p.x - labelWidth / 2, p.y + 39);
            }

            drawLegend(g);
            g.dispose();
        }

        private boolean isInSelectedPath(String a, String b) {
            for (int i = 0; i < selectedPath.size() - 1; i++) {
                String first = selectedPath.get(i);
                String second = selectedPath.get(i + 1);
                if ((first.equals(a) && second.equals(b))
                        || (first.equals(b) && second.equals(a))) return true;
            }
            return false;
        }

        private void drawArrow(Graphics2D g, Point a, Point b) {
            // Arrow indicates the selected path's travel direction.
            double dx = b.x - a.x, dy = b.y - a.y;
            double length = Math.sqrt(dx * dx + dy * dy);
            if (length == 0) return;
            double ux = dx / length, uy = dy / length;
            int midX = (a.x + b.x) / 2, midY = (a.y + b.y) / 2;
            int tipX = midX + (int) (ux * 8);
            int tipY = midY + (int) (uy * 8);
            int baseX = midX - (int) (ux * 8);
            int baseY = midY - (int) (uy * 8);
            int sideX = (int) (-uy * 7), sideY = (int) (ux * 7);
            Polygon arrow = new Polygon(
                    new int[]{tipX, baseX + sideX, baseX - sideX},
                    new int[]{tipY, baseY + sideY, baseY - sideY}, 3);
            g.setColor(route);
            g.fillPolygon(arrow);
        }

        private void drawLegend(Graphics2D g) {
            int x = 20, y = 25;
            g.setFont(new Font("Arial", Font.BOLD, 12));
            if (graphMode) {
                g.setColor(nodeColor);
                g.fillOval(x, y, 13, 13);
                g.setColor(Color.WHITE);
                g.drawString("Vertex / Location", x + 20, y + 12);
                g.setColor(road);
                g.drawLine(x + 160, y + 7, x + 195, y + 7);
                g.setColor(Color.WHITE);
                g.drawString("Undirected Road", x + 205, y + 12);
            } else {
                g.setColor(startColor);
                g.fillOval(x, y, 13, 13);
                g.setColor(Color.WHITE);
                g.drawString("Start", x + 20, y + 12);
                g.setColor(endColor);
                g.fillOval(x + 85, y, 13, 13);
                g.setColor(Color.WHITE);
                g.drawString("Destination", x + 105, y + 12);
                g.setColor(route);
                g.setStroke(new BasicStroke(4));
                g.drawLine(x + 220, y + 7, x + 255, y + 7);
                g.setColor(Color.WHITE);
                g.drawString("Shortest Route", x + 265, y + 12);
            }
        }
    }

    // FORMATTING HELPERS.
    private static String formatDistance(Double value) {
        if (value == null || Double.isInfinite(value)) return "INF";
        return format(value);
    }

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000000001)
            return String.format(Locale.US, "%.0f", value);
        return String.format(Locale.US, "%.2f", value);
    }

    // EDGE CLASS.
    private static class Edge {
        final String from, to;
        final double time, cost;

        Edge(String from, String to, double time, double cost) {
            this.from = from;
            this.to = to;
            this.time = time;
            this.cost = cost;
        }

        String other(String vertex) {
            if (from.equals(vertex)) return to;
            if (to.equals(vertex)) return from;
            return null;
        }
    }

    // PRIORITY QUEUE NODE.
    private static class Node {
        final String name;
        final double distance;

        Node(String name, double distance) {
            this.name = name;
            this.distance = distance;
        }
    }

    // DIJKSTRA RESULT.
    private static class DijkstraResult {
        final Map<String, Double> distance = new LinkedHashMap<>();
        final Map<String, String> previous = new HashMap<>();
        final List<String> finalizedOrder = new ArrayList<>();
        String trace = "";
        String error;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RouteWise::new);
    }
}

