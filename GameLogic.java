
public class GameLogic {

    public static final int TILE_SIZE = 22;

    private final String[] maze = {
        "###############",
        "#.............#",
        "#.###.###.###.#",
        "#.............#",
        "#.###.#.#.###.#",
        "#.....#.#.....#",
        "#####.#.#.#####",
        "#.............#",
        "#.###.###.###.#",
        "#...#.....#...#",
        "###.#.###.#.###",
        "#.....#.#.....#",
        "#.###.#.#.###.#",
        "#.............#",
        "###############"
    };

    private char[][] board;

    private int playerX;
    private int playerY;
    private int score;
    private int dotsRemaining;
    private int lives;

    private boolean won;
    private boolean gameOver;

    public GameLogic() {
        restart();
    }

    public void restart() {
        board = new char[maze.length][maze[0].length()];
        score = 0;
        dotsRemaining = 0;
        lives = 3;
        won = false;
        gameOver = false;

        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length(); col++) {
                board[row][col] = maze[row].charAt(col);

                if (board[row][col] == '.') {
                    dotsRemaining++;
                }
            }
        }

        playerX = 1;
        playerY = 1;

        collectDot();
    }

    public boolean movePlayer(int dx, int dy) {
        if (won || gameOver) {
            return false;
        }

        int nextX = playerX + dx;
        int nextY = playerY + dy;

        if (!isInside(nextX, nextY)) {
            return false;
        }

        if (board[nextY][nextX] == '#') {
            return false;
        }

        playerX = nextX;
        playerY = nextY;

        collectDot();
        return true;
    }

    private void collectDot() {
        if (board[playerY][playerX] == '.') {
            board[playerY][playerX] = ' ';
            score += 10;
            dotsRemaining--;
        }

        if (dotsRemaining == 0) {
            won = true;
        }
    }

    public void loseLife() {
        if (won || gameOver) {
            return;
        }

        lives--;

        if (lives <= 0) {
            lives = 0;
            gameOver = true;
        } else {
            playerX = 1;
            playerY = 1;
        }
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < getCols()
                && y >= 0 && y < getRows();
    }

    public char getCell(int row, int col) {
        return board[row][col];
    }

    public int getCols() {
        return board[0].length;
    }

    public int getRows() {
        return board.length;
    }

    public int getPlayerX() {
        return playerX;
    }

    public int getPlayerY() {
        return playerY;
    }

    public int getScore() {
        return score;
    }

    public int getDotsRemaining() {
        return dotsRemaining;
    }

    public int getLives() {
        return lives;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
