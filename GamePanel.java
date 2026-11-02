
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Queue;

public class GamePanel extends JPanel {

    private final GameLogic game;
    private final Timer animationTimer;

    private boolean mouthOpen = true;
    private boolean gameStarted = false;
    private int animationCount = 0;
    private Rectangle startButton;

    private final Color space = new Color(15, 10, 35);
    private final Color wall = new Color(91, 58, 155);
    private final Color wallGlow = new Color(180, 140, 255);
    private final Color star = new Color(225, 210, 255);
    private final Color pink = new Color(255, 160, 220);
    private final Color yellow = new Color(255, 225, 100);

    private final Color[] ghostColors = {
        new Color(205, 155, 255),
        new Color(130, 215, 255)
    };

    private final int[] ghostX = {13, 13};
    private final int[] ghostY = {13, 1};

    private final int[] initialGhostX = {13, 13, 1};
    private final int[] initialGhostY = {13, 1, 13};

    private final int[] starX = {
        18, 85, 150, 230, 340, 365, 45, 300, 175, 260
    };

    private final int[] starY = {
        15, 55, 22, 47, 15, 60, 490, 505, 500, 18
    };

    public GamePanel() {
        game = new GameLogic();

        setPreferredSize(new Dimension(390, 520));
        setBackground(space);
        setFocusable(true);

        setupControls();

        animationTimer = new Timer(180, e -> {
            mouthOpen = !mouthOpen;
            animationCount++;

            if (animationCount % 2 == 0) {
                moveGhosts();
                checkCollision();
            }

            repaint();
        });

        // Wait for the start button to be clicked.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!gameStarted && startButton != null
                        && startButton.contains(e.getPoint())) {

                    gameStarted = true;
                    animationTimer.start();
                    requestFocusInWindow();
                    repaint();
                }
            }
        });
    }

    private void setupControls() {
        bindKey("UP", "up", 0, -1);
        bindKey("DOWN", "down", 0, 1);
        bindKey("LEFT", "left", -1, 0);
        bindKey("RIGHT", "right", 1, 0);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("R"), "restart");

        getActionMap().put("restart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameStarted) {
                    restartGame();
                }
            }
        });
    }

    private void bindKey(
            String key, String name, int dx, int dy) {

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);

        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameStarted || game.isWon() || game.isGameOver()) {
                    return;
                }

                game.movePlayer(dx, dy);
                checkCollision();
                repaint();
            }
        });
    }

    private void restartGame() {
        game.restart();

        for (int i = 0; i < ghostX.length; i++) {
            ghostX[i] = initialGhostX[i];
            ghostY[i] = initialGhostY[i];
        }

        animationCount = 0;
        mouthOpen = true;
        repaint();
        requestFocusInWindow();
    }

    // Move ghosts toward Pac-Man using BFS.
    private void moveGhosts() {
        if (game.isWon() || game.isGameOver()) {
            return;
        }

        for (int i = 0; i < ghostX.length; i++) {
            moveGhostTowardPlayer(i);
        }
    }

    private void moveGhostTowardPlayer(int ghost) {
        int rows = game.getRows();
        int cols = game.getCols();

        boolean[][] visited = new boolean[rows][cols];
        int[][] parentX = new int[rows][cols];
        int[][] parentY = new int[rows][cols];

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                parentX[y][x] = -1;
                parentY[y][x] = -1;
            }
        }

        Queue<Point> queue = new LinkedList<>();

        Point start = new Point(ghostX[ghost], ghostY[ghost]);
        Point target = new Point(
                game.getPlayerX(), game.getPlayerY());

        queue.add(start);
        visited[start.y][start.x] = true;

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            Point current = queue.remove();

            if (current.equals(target)) {
                break;
            }

            for (int direction = 0; direction < 4; direction++) {
                int nx = current.x + dx[direction];
                int ny = current.y + dy[direction];

                if (nx < 0 || nx >= cols || ny < 0 || ny >= rows) {
                    continue;
                }

                if (visited[ny][nx]) {
                    continue;
                }

                if (game.getCell(ny, nx) == '#') {
                    continue;
                }

                visited[ny][nx] = true;
                parentX[ny][nx] = current.x;
                parentY[ny][nx] = current.y;

                queue.add(new Point(nx, ny));
            }
        }

        if (!visited[target.y][target.x]) {
            return;
        }

        int nextX = target.x;
        int nextY = target.y;

        while (parentX[nextY][nextX] != ghostX[ghost]
                || parentY[nextY][nextX] != ghostY[ghost]) {

            int previousX = parentX[nextY][nextX];
            int previousY = parentY[nextY][nextX];

            if (previousX == -1 || previousY == -1) {
                return;
            }

            nextX = previousX;
            nextY = previousY;
        }

        ghostX[ghost] = nextX;
        ghostY[ghost] = nextY;
    }

    private void checkCollision() {
        if (game.isWon() || game.isGameOver()) {
            return;
        }

        for (int i = 0; i < ghostX.length; i++) {
            if (ghostX[i] == game.getPlayerX()
                    && ghostY[i] == game.getPlayerY()) {

                game.loseLife();

                for (int j = 0; j < ghostX.length; j++) {
                    ghostX[j] = initialGhostX[j];
                    ghostY[j] = initialGhostY[j];
                }

                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawStars(g2);
        drawHeader(g2);
        drawMaze(g2);
        drawGhosts(g2);
        drawPlayer(g2);
        drawFooter(g2);

        // Show the translucent start overlay over the maze.
        if (!gameStarted) {
            drawStartOverlay(g2);
        }

        g2.dispose();
    }

    // Draw the hazy overlay and start button.
    private void drawStartOverlay(Graphics2D g2) {
        Graphics2D overlay = (Graphics2D) g2.create();

        // Dark translucent haze over the entire maze.
        overlay.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, 0.48f));

        overlay.setColor(new Color(20, 10, 45));
        overlay.fillRect(0, 0, getWidth(), getHeight());

        overlay.setComposite(AlphaComposite.SrcOver);

        // Center panel.
        int panelWidth = 270;
        int panelHeight = 155;

        int panelX = (getWidth() - panelWidth) / 2;
        int panelY = (getHeight() - panelHeight) / 2;

        overlay.setColor(new Color(185, 145, 225, 205));

        overlay.fillRoundRect(
                panelX, panelY,
                panelWidth, panelHeight, 30, 30
        );

        overlay.setColor(new Color(235, 210, 255, 230));
        overlay.setStroke(new BasicStroke(2f));

        overlay.drawRoundRect(
                panelX, panelY,
                panelWidth, panelHeight, 30, 30
        );

        // Heading.
        overlay.setFont(new Font("SansSerif", Font.BOLD, 21));
        overlay.setColor(Color.WHITE);

        String heading = "READY TO PLAY?";
        FontMetrics fm = overlay.getFontMetrics();

        overlay.drawString(
                heading,
                (getWidth() - fm.stringWidth(heading)) / 2,
                panelY + 43
        );

        // Subtitle.
        overlay.setFont(new Font("SansSerif", Font.PLAIN, 12));
        overlay.setColor(new Color(250, 238, 255));

        String subtitle = "Collect the stars. Avoid the ghosts.";
        fm = overlay.getFontMetrics();

        overlay.drawString(
                subtitle,
                (getWidth() - fm.stringWidth(subtitle)) / 2,
                panelY + 67
        );

        // Start button.
        int buttonWidth = 190;
        int buttonHeight = 43;

        int buttonX = (getWidth() - buttonWidth) / 2;
        int buttonY = panelY + 88;

        startButton = new Rectangle(
                buttonX, buttonY,
                buttonWidth, buttonHeight
        );

        overlay.setColor(new Color(105, 70, 165));

        overlay.fillRoundRect(
                buttonX, buttonY,
                buttonWidth, buttonHeight, 24, 24
        );

        overlay.setColor(new Color(255, 225, 255));

        overlay.drawRoundRect(
                buttonX, buttonY,
                buttonWidth, buttonHeight, 24, 24
        );

        overlay.setFont(new Font("SansSerif", Font.BOLD, 14));
        overlay.setColor(Color.WHITE);

        String buttonText = "★  START GAME  ★";
        fm = overlay.getFontMetrics();

        overlay.drawString(
                buttonText,
                buttonX + (buttonWidth - fm.stringWidth(buttonText)) / 2,
                buttonY + 27
        );

        overlay.dispose();
    }

    private void drawStars(Graphics2D g2) {
        g2.setColor(star);

        for (int i = 0; i < starX.length; i++) {
            int size = (i % 3 == 0) ? 4 : 2;
            g2.fillOval(starX[i], starY[i], size, size);
        }

        g2.setColor(new Color(255, 239, 180));
        g2.fillOval(345, 23, 22, 22);

        g2.setColor(space);
        g2.fillOval(353, 17, 20, 20);
    }

    private void drawHeader(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 19));
        g2.setColor(new Color(225, 205, 255));
        g2.drawString("STAR PAC-MAN", 16, 29);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(190, 170, 225));
        g2.drawString("a little cosmic adventure", 17, 46);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(yellow);
        g2.drawString("SCORE " + game.getScore(), 270, 61);

        g2.setColor(pink);
        g2.drawString("LIVES " + game.getLives(), 190, 61);
    }

    private void drawMaze(Graphics2D g2) {
        int tile = GameLogic.TILE_SIZE;
        int startX = (getWidth() - game.getCols() * tile) / 2;
        int startY = 78;

        for (int row = 0; row < game.getRows(); row++) {
            for (int col = 0; col < game.getCols(); col++) {

                int x = startX + col * tile;
                int y = startY + row * tile;
                char cell = game.getCell(row, col);

                if (cell == '#') {
                    g2.setColor(wall);

                    g2.fillRoundRect(
                        x + 1, y + 1,
                        tile - 2, tile - 2, 7, 7
                    );

                    g2.setColor(wallGlow);

                    g2.drawRoundRect(
                        x + 3, y + 3,
                        tile - 6, tile - 6, 5, 5
                    );

                } else if (cell == '.') {
                    g2.setColor(pink);

                    g2.fillOval(
                        x + tile / 2 - 3,
                        y + tile / 2 - 3,
                        6, 6
                    );
                }
            }
        }
    }

    private void drawGhosts(Graphics2D g2) {
        int tile = GameLogic.TILE_SIZE;
        int startX = (getWidth() - game.getCols() * tile) / 2;
        int startY = 78;

        for (int i = 0; i < ghostX.length; i++) {
            int x = startX + ghostX[i] * tile;
            int y = startY + ghostY[i] * tile;
            int size = tile - 4;

            g2.setColor(ghostColors[i]);
            g2.fillOval(x + 2, y + 2, size, size);
            g2.fillRect(x + 2, y + size / 2, size, size / 2);

            int waveY = y + size - 5;

            for (int j = 0; j < 3; j++) {
                int waveX = x + 2 + j * (size / 3);
                g2.fillOval(waveX, waveY, size / 3 + 2, 9);
            }

            g2.setColor(Color.WHITE);
            g2.fillOval(x + 6, y + 9, 7, 9);
            g2.fillOval(x + 15, y + 9, 7, 9);

            g2.setColor(new Color(65, 45, 100));
            g2.fillOval(x + 9, y + 12, 3, 4);
            g2.fillOval(x + 18, y + 12, 3, 4);
        }
    }

    private void drawPlayer(Graphics2D g2) {
        int tile = GameLogic.TILE_SIZE;
        int startX = (getWidth() - game.getCols() * tile) / 2;
        int startY = 78;

        int x = startX + game.getPlayerX() * tile;
        int y = startY + game.getPlayerY() * tile;

        g2.setColor(yellow);

        if (mouthOpen) {
            g2.fillArc(
                    x + 2, y + 2,
                    tile - 4, tile - 4, 35, 290
            );
        } else {
            g2.fillOval(
                    x + 2, y + 2,
                    tile - 4, tile - 4
            );
        }

        g2.setColor(space);
        g2.fillOval(x + 13, y + 6, 3, 3);
    }

    private void drawFooter(Graphics2D g2) {
        int y = 78 + game.getRows() * GameLogic.TILE_SIZE;

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));

        if (game.isWon()) {
            g2.setColor(yellow);
            g2.drawString("YOU'RE A STAR! YOU WON!", 88, y + 20);

            g2.setColor(star);
            g2.drawString("Press R to play again", 112, y + 38);

        } else if (game.isGameOver()) {
            g2.setColor(pink);
            g2.drawString("GAME OVER!", 145, y + 20);

            g2.setColor(star);
            g2.drawString("Press R to try again", 120, y + 38);

        } else {
            g2.setColor(star);
            g2.drawString(
                    "Dots left: " + game.getDotsRemaining(),
                    18, y + 17
            );

            g2.setColor(pink);
            g2.drawString("Arrow keys: Move", 18, y + 35);

            g2.setColor(new Color(190, 170, 225));
            g2.drawString("R: Restart", 270, y + 35);
        }
    }
}
