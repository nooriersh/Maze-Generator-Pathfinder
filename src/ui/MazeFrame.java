
package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

import java.awt.*;
import java.awt.event.*;

import model.Maze;
import model.Difficulty;

import algorithm.MazeGenerator;
import algorithm.BFS;
import algorithm.DFS;
import algorithm.Pathfinder;

public class MazeFrame extends JFrame {

    private Maze maze;
    private MazeGenerator generator;
    private MazePanel mazePanel;
    private JScrollPane scrollPane;
    private JLabel statusLabel;

    private JTextField rowsField;
    private JTextField colsField;

    private JComboBox<Difficulty> difficultyBox;
    private JComboBox<String> algorithmBox;

    public MazeFrame() {

        setTitle("The Overgrown Maze");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Theme.BACKGROUND);

        // ================= INITIAL MAZE =================

        maze = new Maze(15, 15);

        generator = new MazeGenerator(maze);
        generator.generateMaze(Difficulty.MEDIUM);

        // ================= HEADER =================

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(Theme.BACKGROUND);

        headerPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 0, 2, 0, Theme.WALL
                ),
                BorderFactory.createEmptyBorder(
                    16, 20, 16, 20
                )
            )
        );

        JLabel titleLabel = new JLabel(
            "THE OVERGROWN MAZE",
            SwingConstants.CENTER
        );

        titleLabel.setFont(
            new Font("Serif", Font.BOLD, 30)
        );

        titleLabel.setForeground(Theme.TEXT);

        JLabel subtitleLabel = new JLabel(
            "A GARDEN OF TWISTING PATHS",
            SwingConstants.CENTER
        );

        subtitleLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        subtitleLabel.setForeground(Theme.STONE);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // ================= STATUS LABEL =================

        statusLabel = new JLabel(
            "Ready to explore the garden.",
            SwingConstants.CENTER
        );

        statusLabel.setFont(
            new Font("Monospaced", Font.BOLD, 13)
        );

        statusLabel.setForeground(Theme.TEXT);

        // ================= MAZE PANEL =================

        mazePanel = new MazePanel(maze);

        mazePanel.setStatusListener(
            message -> statusLabel.setText(message)
        );

        scrollPane = createMazeScrollPane();

        add(scrollPane, BorderLayout.CENTER);

        // ================= BOTTOM PANEL =================

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(Theme.BACKGROUND);

        // ================= CONTROL PANEL =================

        JPanel controlPanel = new JPanel();

        controlPanel.setLayout(
            new BoxLayout(
                controlPanel,
                BoxLayout.Y_AXIS
            )
        );

        controlPanel.setBackground(Theme.PATH);

        controlPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    3, 0, 0, 0, Theme.WALL
                ),
                BorderFactory.createEmptyBorder(
                    10, 12, 10, 12
                )
            )
        );

        // ================= INPUT FIELDS =================

        rowsField = createTextField("15");

        colsField = createTextField("15");

        // ================= DIFFICULTY =================

        difficultyBox = createDifficultyBox();

        // ================= ALGORITHM =================

        String[] algorithms = {
            "BFS",
            "DFS"
        };

        algorithmBox = createAlgorithmBox(algorithms);

        // ================= BUTTONS =================

        JButton generateButton =
            createButton("Generate Maze");

        JButton startButton =
            createButton("Set Start");

        JButton endButton =
            createButton("Set End");

        JButton runButton =
            createButton("Run Search");

        JButton clearButton =
            createButton("Clear Path");

        JButton instructionsButton =
            createButton("How It Works");

        // ================= SETTINGS ROW =================

        JPanel settingsRow = new JPanel(
            new FlowLayout(
                FlowLayout.CENTER,
                12,
                5
            )
        );

        settingsRow.setBackground(Theme.PATH);

        settingsRow.add(createLabel("ROWS"));
        settingsRow.add(rowsField);

        settingsRow.add(createLabel("COLUMNS"));
        settingsRow.add(colsField);

        settingsRow.add(createLabel("DIFFICULTY"));
        settingsRow.add(difficultyBox);

        settingsRow.add(createLabel("ALGORITHM"));
        settingsRow.add(algorithmBox);

        // ================= ACTIONS ROW =================

        JPanel actionsRow = new JPanel(
            new GridLayout(1, 6, 9, 0)
        );

        actionsRow.setBackground(Theme.PATH);

        actionsRow.add(generateButton);
        actionsRow.add(startButton);
        actionsRow.add(endButton);
        actionsRow.add(runButton);
        actionsRow.add(clearButton);
        actionsRow.add(instructionsButton);

        // ================= ADD CONTROL ROWS =================

        controlPanel.add(settingsRow);
        controlPanel.add(actionsRow);

        bottomPanel.add(
            controlPanel,
            BorderLayout.CENTER
        );

        // ================= STATUS BAR =================

        JPanel statusPanel = new JPanel(
            new BorderLayout()
        );

        statusPanel.setBackground(Theme.BACKGROUND);

        statusPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    2, 0, 0, 0, Theme.WALL
                ),
                BorderFactory.createEmptyBorder(
                    10, 15, 10, 15
                )
            )
        );

        statusPanel.add(
            statusLabel,
            BorderLayout.CENTER
        );

        bottomPanel.add(
            statusPanel,
            BorderLayout.SOUTH
        );

        add(bottomPanel, BorderLayout.SOUTH);

        // ================= GENERATE MAZE =================

        generateButton.addActionListener(e -> {

            try {

                int rows = Integer.parseInt(
                    rowsField.getText().trim()
                );

                int cols = Integer.parseInt(
                    colsField.getText().trim()
                );

                if (rows < 5 || cols < 5
                        || rows % 2 == 0
                        || cols % 2 == 0
                        || rows > 51
                        || cols > 51) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Enter odd dimensions between 5 and 51.",
                        "Invalid Maze Size",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                Difficulty selectedDifficulty =
                    (Difficulty) difficultyBox.getSelectedItem();

                maze = new Maze(rows, cols);

                generator = new MazeGenerator(maze);

                generator.generateMaze(selectedDifficulty);

                remove(scrollPane);

                mazePanel = new MazePanel(maze);

                mazePanel.setStatusListener(
                    message -> statusLabel.setText(message)
                );

                scrollPane = createMazeScrollPane();

                add(scrollPane, BorderLayout.CENTER);

                statusLabel.setText(
                    "A new garden maze awaits!"
                );

                revalidate();
                repaint();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numbers for rows and columns.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // ================= SET START =================

        startButton.addActionListener(e -> {

            mazePanel.selectStart();

        });

        // ================= SET END =================

        endButton.addActionListener(e -> {

            mazePanel.selectEnd();

        });

        // ================= RUN SEARCH =================

        runButton.addActionListener(e -> {

            String selectedAlgorithm =
                (String) algorithmBox.getSelectedItem();

            if ("BFS".equals(selectedAlgorithm)) {

                runBFS();

            } else if ("DFS".equals(selectedAlgorithm)) {

                runDFS();

            }
        });

        // ================= CLEAR PATH =================

        clearButton.addActionListener(e -> {

            mazePanel.clearPathfinding();

            statusLabel.setText(
                "Path cleared! Ready for a new search."
            );

        });

        // ================= HOW IT WORKS =================

        instructionsButton.addActionListener(
            e -> showInstructions()
        );

        // ================= WINDOW SETTINGS =================

        setSize(1200, 820);

        setMinimumSize(
            new Dimension(850, 650)
        );

        setLocationRelativeTo(null);

        setVisible(true);

    }

    // ==================================================
    // HOW IT WORKS DIALOG
    // ==================================================

    private void showInstructions() {

        JPanel content = new JPanel(
            new BorderLayout(12, 15)
        );

        content.setBackground(Theme.PATH);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                20, 24, 20, 24
            )
        );

        JLabel heading = new JLabel(
            "HOW THE GARDEN MAZE WORKS",
            SwingConstants.CENTER
        );

        heading.setFont(
            new Font("Serif", Font.BOLD, 22)
        );

        heading.setForeground(Theme.BACKGROUND);

        JTextArea instructions = new JTextArea();

        instructions.setText(
            "YOUR MISSION\n"
            + "Find a safe route through the overgrown garden maze.\n\n"

            + "STEP 1 - GENERATE YOUR MAZE\n"
            + "Choose the number of rows, columns and difficulty.\n"
            + "Click Generate Maze to create a new garden.\n\n"

            + "STEP 2 - SELECT YOUR POSITIONS\n"
            + "Click Set Start and select an open cell.\n"
            + "Click Set End and select your destination.\n\n"

            + "STEP 3 - CHOOSE YOUR ALGORITHM\n"
            + "Select BFS or DFS from the algorithm dropdown.\n\n"

            + "STEP 4 - EXPLORE THE GARDEN\n"
            + "Click Run Search to start the pathfinding process.\n"
            + "The algorithm explores available cells to find a route.\n\n"

            + "STEP 5 - REACH YOUR DESTINATION\n"
            + "The explored cells and final solution path are\n"
            + "displayed using different colours.\n\n"

            + "UNDERSTANDING THE ALGORITHMS\n\n"

            + "BFS - BREADTH FIRST SEARCH\n"
            + "Explores the maze level by level and finds the\n"
            + "shortest path in an unweighted maze.\n\n"

            + "DFS - DEPTH FIRST SEARCH\n"
            + "Explores one route deeply before backtracking\n"
            + "to explore other possible routes.\n\n"

            + "GARDEN EXPLORER TIP\n"
            + "Use Clear Path to remove previous search highlights.\n"
            + "Try both algorithms and compare their results!"
        );

        instructions.setFont(
            new Font("Monospaced", Font.PLAIN, 12)
        );

        instructions.setForeground(Theme.BACKGROUND);

        instructions.setBackground(Theme.PATH);

        instructions.setEditable(false);

        instructions.setFocusable(false);

        instructions.setLineWrap(true);

        instructions.setWrapStyleWord(true);

        JScrollPane instructionScroll =
            new JScrollPane(instructions);

        instructionScroll.setBorder(
            BorderFactory.createLineBorder(
                Theme.WALL, 2
            )
        );

        instructionScroll.setPreferredSize(
            new Dimension(490, 370)
        );

        JButton closeButton =
            createButton("Let's Explore!");

        closeButton.addActionListener(e -> {

            Window window =
                SwingUtilities.getWindowAncestor(content);

            if (window != null) {
                window.dispose();
            }
        });

        JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        footer.setBackground(Theme.PATH);

        footer.add(closeButton);

        content.add(heading, BorderLayout.NORTH);

        content.add(
            instructionScroll,
            BorderLayout.CENTER
        );

        content.add(footer, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(
            this,
            content,
            "Garden Explorer Guide",
            JOptionPane.PLAIN_MESSAGE
        );

    }

    // ==================================================
    // COMPLETION SCREEN
    // ==================================================

    private void showCompletionDialog(
        String algorithmName,
        int visitedCount,
        int pathLength
    ) {

        JPanel content = new JPanel(
            new BorderLayout(10, 15)
        );

        content.setBackground(Theme.PATH);

        content.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    Theme.WALL, 3
                ),
                BorderFactory.createEmptyBorder(
                    22, 24, 22, 24
                )
            )
        );

        JLabel title = new JLabel(
            "YOU FOUND THE GARDEN PATH!",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Serif", Font.BOLD, 23)
        );

        title.setForeground(Theme.BACKGROUND);

        JLabel subtitle = new JLabel(
            "The overgrown maze has been conquered.",
            SwingConstants.CENTER
        );

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );

        subtitle.setForeground(Theme.BACKGROUND);

        JPanel stats = new JPanel(
            new GridLayout(3, 1, 8, 8)
        );

        stats.setBackground(Theme.PATH);

        stats.add(
            createResultLabel(
                "Algorithm used: " + algorithmName
            )
        );

        stats.add(
            createResultLabel(
                "Cells explored: " + visitedCount
            )
        );

        stats.add(
            createResultLabel(
                "Path length: " + pathLength
            )
        );

        JPanel message = new JPanel(
            new BorderLayout(8, 15)
        );

        message.setBackground(Theme.PATH);

        message.add(title, BorderLayout.NORTH);

        message.add(subtitle, BorderLayout.CENTER);

        message.add(stats, BorderLayout.SOUTH);

        content.add(message, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
            this,
            content,
            "Garden Adventure Completed!",
            JOptionPane.PLAIN_MESSAGE
        );

    }

    private JLabel createResultLabel(String text) {

        JLabel label = new JLabel(
            text,
            SwingConstants.CENTER
        );

        label.setFont(
            new Font("Monospaced", Font.BOLD, 14)
        );

        label.setForeground(Theme.BACKGROUND);

        return label;

    }

    // ==================================================
    // RUN BFS
    // ==================================================

    private void runBFS() {

        mazePanel.clearPathfinding();

        statusLabel.setText(
            "BFS is exploring the garden..."
        );

        Pathfinder result = BFS.findPath(maze);

        displayResult(result, "BFS");

    }

    // ==================================================
    // RUN DFS
    // ==================================================

    private void runDFS() {

        mazePanel.clearPathfinding();

        statusLabel.setText(
            "DFS is exploring the garden..."
        );

        Pathfinder result = DFS.findPath(maze);

        displayResult(result, "DFS");

    }

    // ==================================================
    // DISPLAY RESULTS
    // ==================================================

    private void displayResult(
        Pathfinder result,
        String algorithmName
    ) {

        mazePanel.setPathfinderResult(result);

        if (result == null) {

            statusLabel.setText(
                algorithmName + ": No result returned."
            );

            return;

        }

        int visitedCount =
            result.getVisitedCells().size();

        if (result.isPathFound()) {

            int pathLength =
                result.getPath().size();

            statusLabel.setText(
                algorithmName
                + " | Path found! Visited: "
                + visitedCount
                + " | Path length: "
                + pathLength
            );

            showCompletionDialog(
                algorithmName,
                visitedCount,
                pathLength
            );

        } else {

            statusLabel.setText(
                algorithmName
                + " | No path found. Visited: "
                + visitedCount
            );

        }

    }

    // ==================================================
    // SCROLL PANE
    // ==================================================

    private JScrollPane createMazeScrollPane() {

        JScrollPane pane =
            new JScrollPane(mazePanel);

        pane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        pane.getViewport().setBackground(
            Theme.BACKGROUND
        );

        pane.getVerticalScrollBar().setUnitIncrement(20);

        pane.getHorizontalScrollBar().setUnitIncrement(20);

        return pane;

    }

    // ==================================================
    // LABEL STYLE
    // ==================================================

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        label.setForeground(Theme.BACKGROUND);

        return label;

    }

    // ==================================================
    // TEXT FIELD STYLE
    // ==================================================

    private JTextField createTextField(String text) {

        JTextField field =
            new JTextField(text, 3);

        field.setFont(
            new Font("Monospaced", Font.BOLD, 14)
        );

        field.setHorizontalAlignment(
            JTextField.CENTER
        );

        field.setBackground(Theme.TEXT);

        field.setForeground(Theme.BACKGROUND);

        field.setCaretColor(Theme.BACKGROUND);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    Theme.BACKGROUND, 3
                ),
                BorderFactory.createEmptyBorder(
                    7, 6, 7, 6
                )
            )
        );

        return field;

    }

    // ==================================================
    // DIFFICULTY DROPDOWN
    // ==================================================

    private JComboBox<Difficulty> createDifficultyBox() {

        JComboBox<Difficulty> box =
            new JComboBox<>(Difficulty.values());

        box.setSelectedItem(Difficulty.MEDIUM);

        box.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        box.setBackground(Theme.TEXT);

        box.setForeground(Theme.BACKGROUND);

        box.setFocusable(false);

        box.setPreferredSize(
            new Dimension(125, 42)
        );

        styleComboBox(box);

        return box;

    }

    // ==================================================
    // ALGORITHM DROPDOWN
    // ==================================================

    private JComboBox<String> createAlgorithmBox(
        String[] algorithms
    ) {

        JComboBox<String> box =
            new JComboBox<>(algorithms);

        box.setSelectedIndex(0);

        box.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        box.setBackground(Theme.TEXT);

        box.setForeground(Theme.BACKGROUND);

        box.setFocusable(false);

        box.setPreferredSize(
            new Dimension(105, 42)
        );

        styleComboBox(box);

        return box;

    }

    // ==================================================
    // COMBOBOX STYLE
    // ==================================================

    private void styleComboBox(JComboBox<?> box) {

        box.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton arrow =
                    new JButton("▼");

                arrow.setFont(
                    new Font("SansSerif", Font.BOLD, 10)
                );

                arrow.setForeground(Theme.TEXT);

                arrow.setBackground(Theme.WALL);

                arrow.setFocusPainted(false);

                arrow.setBorder(
                    BorderFactory.createMatteBorder(
                        0, 3, 0, 0,
                        Theme.BACKGROUND
                    )
                );

                return arrow;

            }

        });

        box.setBorder(
            BorderFactory.createLineBorder(
                Theme.BACKGROUND, 3
            )
        );

    }

    // ==================================================
    // BUTTON STYLE
    // ==================================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        button.setBackground(Theme.WALL);

        button.setForeground(Theme.TEXT);

        button.setFocusPainted(false);

        button.setContentAreaFilled(false);

        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    Theme.BACKGROUND, 3
                ),
                BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(
                        0, 0, 4, 4,
                        Theme.STONE
                    ),
                    BorderFactory.createEmptyBorder(
                        10, 8, 10, 8
                    )
                )
            )
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                button.setBackground(
                    Theme.BACKGROUND
                );

            }

            @Override
            public void mouseExited(MouseEvent e) {

                button.setBackground(
                    Theme.WALL
                );

            }

            @Override
            public void mousePressed(MouseEvent e) {

                button.setBackground(
                    Theme.STONE
                );

            }

            @Override
            public void mouseReleased(MouseEvent e) {

                button.setBackground(
                    button.contains(e.getPoint())
                    ? Theme.BACKGROUND
                    : Theme.WALL
                );

            }

        });

        return button;

    }

}

