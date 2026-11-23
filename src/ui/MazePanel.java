
package ui;

import model.Maze;
import model.Cell;
import algorithm.Pathfinder;

import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.function.Consumer;

public class MazePanel extends JPanel {

    private Maze maze;

    private String selectionMode = "";

    private int cellSize;
    private int offsetX;
    private int offsetY;

    private final int padding = 35;

    private Consumer<String> statusListener;

    // Pathfinding visualization
    private boolean[][] visitedCells;
    private boolean[][] solutionPath;

    // Garden colours
    private static final Color WALL_DARK =
        new Color(45, 72, 49);

    private static final Color WALL_LIGHT =
        new Color(137, 158, 111);

    private static final Color MOSS =
        new Color(91, 127, 72);

    private static final Color PATH_LIGHT =
        new Color(250, 239, 208);

    private static final Color PATH_DARK =
        new Color(183, 160, 119);

    private static final Color VISITED_COLOR =
        new Color(151, 190, 126);

    private static final Color SOLUTION_COLOR =
        new Color(235, 184, 85);

    private static final Color FLOWER_PINK =
        new Color(222, 148, 158);

    private static final Color FLOWER_YELLOW =
        new Color(235, 205, 111);

    private static final Color FLOWER_WHITE =
        new Color(239, 231, 203);

    private static final Color GRASS_COLOR =
        new Color(113, 151, 91);

    public MazePanel(Maze maze) {

        this.maze = maze;

        visitedCells =
            new boolean[maze.getRows()][maze.getCols()];

        solutionPath =
            new boolean[maze.getRows()][maze.getCols()];

        setBackground(Theme.BACKGROUND);

        setPreferredSize(new Dimension(750, 550));

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (selectionMode.isEmpty()) {
                    return;
                }

                updateCellSize();

                int x = e.getX() - offsetX;
                int y = e.getY() - offsetY;

                if (x < 0 || y < 0) {
                    updateStatus(
                        "Please click inside the maze."
                    );
                    return;
                }

                int col = x / cellSize;
                int row = y / cellSize;

                if (row >= maze.getRows()
                        || col >= maze.getCols()) {

                    updateStatus(
                        "Please click inside the maze."
                    );
                    return;
                }

                if (maze.getCell(row, col).isWall()) {

                    updateStatus(
                        "Cannot select a wall. Choose an open cell."
                    );
                    return;
                }

                try {

                    if (selectionMode.equals("START")) {

                        maze.setStart(row, col);

                        clearPathfinding();

                        updateStatus(
                            "Start position updated!"
                        );

                    } else if (selectionMode.equals("END")) {

                        maze.setEnd(row, col);

                        clearPathfinding();

                        updateStatus(
                            "Destination updated!"
                        );
                    }

                    selectionMode = "";

                    repaint();

                } catch (IllegalArgumentException ex) {

                    updateStatus(ex.getMessage());

                }
            }
        });
    }

    // ==========================================
    // SELECT START
    // ==========================================

    public void selectStart() {

        selectionMode = "START";

        updateStatus(
            "Choose an open cell for START."
        );

    }

    // ==========================================
    // SELECT END
    // ==========================================

    public void selectEnd() {

        selectionMode = "END";

        updateStatus(
            "Choose an open cell for DESTINATION."
        );

    }

    // ==========================================
    // PATHFINDER RESULTS
    // ==========================================

    public void setPathfinderResult(Pathfinder result) {

        clearPathfinding();

        if (result == null) {

            repaint();

            return;

        }

        // Mark visited cells
        for (Cell cell : result.getVisitedCells()) {

            int row = cell.getRow();

            int col = cell.getCol();

            if (isValidCell(row, col)) {

                visitedCells[row][col] = true;

            }
        }

        // Mark solution path
        for (Cell cell : result.getPath()) {

            int row = cell.getRow();

            int col = cell.getCol();

            if (isValidCell(row, col)) {

                solutionPath[row][col] = true;

            }
        }

        repaint();

    }

    // ==========================================
    // CLEAR PATHFINDING
    // ==========================================

    public void clearPathfinding() {

        for (int row = 0; row < maze.getRows(); row++) {

            for (int col = 0; col < maze.getCols(); col++) {

                visitedCells[row][col] = false;

                solutionPath[row][col] = false;

            }
        }

        repaint();

    }

    // ==========================================
    // VALID CELL CHECK
    // ==========================================

    private boolean isValidCell(int row, int col) {

        return row >= 0
            && row < maze.getRows()
            && col >= 0
            && col < maze.getCols();

    }

    // ==========================================
    // STATUS LISTENER
    // ==========================================

    public void setStatusListener(
            Consumer<String> listener) {

        statusListener = listener;

    }

    private void updateStatus(String message) {

        if (statusListener != null) {

            statusListener.accept(message);

        }

    }

    // ==========================================
    // CELL SIZE CALCULATION
    // ==========================================

    private void updateCellSize() {

        int availableWidth =
            Math.max(1, getWidth() - 2 * padding);

        int availableHeight =
            Math.max(1, getHeight() - 2 * padding);

        int cellWidth =
            availableWidth / maze.getCols();

        int cellHeight =
            availableHeight / maze.getRows();

        cellSize = Math.max(
            1,
            Math.min(cellWidth, cellHeight)
        );

        int mazeWidth =
            maze.getCols() * cellSize;

        int mazeHeight =
            maze.getRows() * cellSize;

        offsetX =
            (getWidth() - mazeWidth) / 2;

        offsetY =
            (getHeight() - mazeHeight) / 2;

    }

    // ==========================================
    // MAIN PAINT METHOD
    // ==========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        updateCellSize();

        Graphics2D g2 =
            (Graphics2D) g.create();

        // Pixel-art rendering
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_OFF
        );

        g2.setRenderingHint(
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_SPEED
        );

        // Garden background decorations
        drawGardenBackground(g2);

        // Maze outer shadow
        g2.setColor(new Color(20, 38, 27));

        g2.fillRect(
            offsetX - 5,
            offsetY - 5,
            maze.getCols() * cellSize + 10,
            maze.getRows() * cellSize + 10
        );

        // Draw walls and pathways
        for (int row = 0; row < maze.getRows(); row++) {

            for (int col = 0; col < maze.getCols(); col++) {

                int x =
                    offsetX + col * cellSize;

                int y =
                    offsetY + row * cellSize;

                boolean isWall =
                    maze.getCell(row, col).isWall();

                if (isWall) {

                    drawWall(g2, x, y, row, col);

                } else {

                    drawPath(g2, x, y, row, col);

                }
            }
        }

        // Draw visited cells and solution
        for (int row = 0; row < maze.getRows(); row++) {

            for (int col = 0; col < maze.getCols(); col++) {

                int x =
                    offsetX + col * cellSize;

                int y =
                    offsetY + row * cellSize;

                if (maze.getCell(row, col).isWall()) {
                    continue;
                }

                if (visitedCells[row][col]) {

                    drawVisitedCell(g2, x, y);

                }

                if (solutionPath[row][col]) {

                    drawSolutionCell(g2, x, y);

                }
            }
        }

        // Draw Start and End markers last
        for (int row = 0; row < maze.getRows(); row++) {

            for (int col = 0; col < maze.getCols(); col++) {

                int x =
                    offsetX + col * cellSize;

                int y =
                    offsetY + row * cellSize;

                if (row == maze.getStartRow()
                        && col == maze.getStartCol()) {

                    drawMarker(
                        g2, x, y, "S", Theme.START
                    );

                } else if (row == maze.getEndRow()
                        && col == maze.getEndCol()) {

                    drawMarker(
                        g2, x, y, "E", Theme.END
                    );

                }
            }
        }

        // Selection instruction
        if (!selectionMode.isEmpty()) {

            drawSelectionMessage(g2);

        }

        g2.dispose();

    }

    // ==========================================
    // GARDEN BACKGROUND
    // ==========================================

    private void drawGardenBackground(Graphics2D g) {

        g.setColor(Theme.BACKGROUND);

        g.fillRect(
            0, 0,
            getWidth(),
            getHeight()
        );

        // Pixel grass decorations
        for (int i = 0; i < getWidth(); i += 65) {

            for (int j = 20; j < getHeight(); j += 85) {

                if ((i + j) % 3 == 0) {

                    drawGrass(
                        g,
                        i + 10,
                        j + 10
                    );

                }
            }
        }

        // Pixel flowers in background corners
        drawFlower(
            g,
            18,
            30,
            FLOWER_PINK
        );

        drawFlower(
            g,
            getWidth() - 38,
            40,
            FLOWER_YELLOW
        );

        drawFlower(
            g,
            35,
            getHeight() - 35,
            FLOWER_WHITE
        );

        drawFlower(
            g,
            getWidth() - 45,
            getHeight() - 45,
            FLOWER_PINK
        );

    }

    // ==========================================
    // PIXEL GRASS
    // ==========================================

    private void drawGrass(
            Graphics2D g,
            int x,
            int y) {

        g.setColor(GRASS_COLOR);

        g.fillRect(x, y, 3, 9);

        g.fillRect(x + 4, y - 4, 3, 10);

        g.fillRect(x + 8, y + 1, 3, 8);

        g.setColor(MOSS);

        g.fillRect(x + 3, y + 7, 7, 3);

    }

    // ==========================================
    // PIXEL FLOWERS
    // ==========================================

    private void drawFlower(
            Graphics2D g,
            int x,
            int y,
            Color flowerColor) {

        int p = 4;

        g.setColor(flowerColor);

        g.fillRect(
            x + p,
            y,
            p,
            p
        );

        g.fillRect(
            x,
            y + p,
            p,
            p
        );

        g.fillRect(
            x + p * 2,
            y + p,
            p,
            p
        );

        g.fillRect(
            x + p,
            y + p * 2,
            p,
            p
        );

        // Flower centre
        g.setColor(FLOWER_YELLOW);

        g.fillRect(
            x + p,
            y + p,
            p,
            p
        );

        // Stem
        g.setColor(GRASS_COLOR);

        g.fillRect(
            x + p + 1,
            y + p * 3,
            2,
            p * 2
        );

    }

    // ==========================================
    // VISITED CELLS
    // ==========================================

    private void drawVisitedCell(
            Graphics2D g,
            int x,
            int y) {

        g.setColor(VISITED_COLOR);

        g.fillRect(
            x, y,
            cellSize,
            cellSize
        );

        if (cellSize >= 12) {

            g.setColor(
                new Color(184, 211, 152)
            );

            g.fillRect(
                x + 2,
                y + 2,
                Math.max(1, cellSize / 4),
                Math.max(1, cellSize / 5)
            );

        }

        g.setColor(Theme.BORDER);

        g.drawRect(
            x, y,
            cellSize - 1,
            cellSize - 1
        );

    }

    // ==========================================
    // SOLUTION PATH
    // ==========================================

    private void drawSolutionCell(
            Graphics2D g,
            int x,
            int y) {

        g.setColor(SOLUTION_COLOR);

        g.fillRect(
            x, y,
            cellSize,
            cellSize
        );

        if (cellSize >= 12) {

            int pixel =
                Math.max(2, cellSize / 8);

            g.setColor(PATH_LIGHT);

            g.fillRect(
                x + pixel,
                y + pixel,
                pixel * 2,
                pixel
            );

            g.setColor(
                new Color(196, 143, 57)
            );

            g.fillRect(
                x + cellSize - 3 * pixel,
                y + cellSize - 3 * pixel,
                pixel,
                pixel
            );

        }

        g.setColor(Theme.BORDER);

        g.drawRect(
            x, y,
            cellSize - 1,
            cellSize - 1
        );

    }

    // ==========================================
    // MOSSY WALLS
    // ==========================================

    private void drawWall(
            Graphics2D g,
            int x,
            int y,
            int row,
            int col) {

        g.setColor(Theme.WALL);

        g.fillRect(
            x, y,
            cellSize,
            cellSize
        );

        if (cellSize >= 12) {

            int pixel =
                Math.max(2, cellSize / 8);

            // Top stone highlight
            g.setColor(WALL_LIGHT);

            g.fillRect(
                x + pixel,
                y + pixel,
                cellSize - 2 * pixel,
                pixel
            );

            // Bottom stone shadow
            g.setColor(WALL_DARK);

            g.fillRect(
                x + pixel,
                y + cellSize - 2 * pixel,
                cellSize - 2 * pixel,
                pixel
            );

            // Moss patches
            if ((row * 7 + col * 11) % 4 == 0) {

                g.setColor(MOSS);

                g.fillRect(
                    x + pixel,
                    y + 2 * pixel,
                    pixel * 2,
                    pixel
                );

                g.fillRect(
                    x + pixel * 2,
                    y + 3 * pixel,
                    pixel,
                    pixel
                );

            }

        }

        g.setColor(Theme.BORDER);

        g.drawRect(
            x, y,
            cellSize - 1,
            cellSize - 1
        );

    }

    // ==========================================
    // STONE PATHWAYS
    // ==========================================

    private void drawPath(
            Graphics2D g,
            int x,
            int y,
            int row,
            int col) {

        g.setColor(Theme.PATH);

        g.fillRect(
            x, y,
            cellSize,
            cellSize
        );

        if (cellSize >= 12) {

            int pixel =
                Math.max(2, cellSize / 9);

            // Light stone highlight
            g.setColor(PATH_LIGHT);

            g.fillRect(
                x + pixel,
                y + pixel,
                pixel * 2,
                pixel
            );

            // Weathered marks
            if ((row * 5 + col * 3) % 3 == 0) {

                g.setColor(PATH_DARK);

                g.fillRect(
                    x + cellSize - 3 * pixel,
                    y + cellSize - 3 * pixel,
                    pixel,
                    pixel
                );

            }

        }

        g.setColor(Theme.BORDER);

        g.drawRect(
            x, y,
            cellSize - 1,
            cellSize - 1
        );

    }

    // ==========================================
    // START AND END MARKERS
    // ==========================================

    private void drawMarker(
            Graphics2D g,
            int x,
            int y,
            String label,
            Color color) {

        int inset =
            cellSize >= 12
            ? Math.max(1, cellSize / 10)
            : 0;

        // Dark outer border
        g.setColor(Theme.BACKGROUND);

        g.fillRect(
            x + inset,
            y + inset,
            cellSize - 2 * inset,
            cellSize - 2 * inset
        );

        // Coloured inner marker
        int border =
            cellSize >= 12 ? 2 : 1;

        g.setColor(color);

        g.fillRect(
            x + inset + border,
            y + inset + border,
            Math.max(
                1,
                cellSize - 2 * inset - 2 * border
            ),
            Math.max(
                1,
                cellSize - 2 * inset - 2 * border
            )
        );

        // Marker text
        if (cellSize >= 10) {

            g.setColor(Theme.BACKGROUND);

            g.setFont(
                new Font(
                    "Monospaced",
                    Font.BOLD,
                    Math.max(9, cellSize / 2)
                )
            );

            FontMetrics fm =
                g.getFontMetrics();

            int textX =
                x + (cellSize - fm.stringWidth(label)) / 2;

            int textY =
                y + (cellSize + fm.getAscent()
                    - fm.getDescent()) / 2;

            g.drawString(
                label,
                textX,
                textY
            );

        }

    }

    // ==========================================
    // SELECTION MESSAGE
    // ==========================================

    private void drawSelectionMessage(
            Graphics2D g) {

        String message =
            selectionMode.equals("START")
            ? "SELECT START POSITION"
            : "SELECT DESTINATION";

        g.setFont(
            new Font(
                "Monospaced",
                Font.BOLD,
                13
            )
        );

        FontMetrics fm =
            g.getFontMetrics();

        int width =
            fm.stringWidth(message) + 24;

        int height = 32;

        int x =
            (getWidth() - width) / 2;

        int y = 10;

        // Message background
        g.setColor(Theme.WALL);

        g.fillRect(
            x, y,
            width,
            height
        );

        // Message border
        g.setColor(Theme.TEXT);

        g.drawRect(
            x, y,
            width,
            height
        );

        // Message text
        g.setColor(Theme.TEXT);

        g.drawString(
            message,
            x + 12,
            y + 21
        );

    }

}
