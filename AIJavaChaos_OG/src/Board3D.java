import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board3D {
    public enum Variant {
        CLASSIC("Classic 4x4x4"),
        KNIGHTS_CHAOS("Knight's Chaos"),
        ROYAL_DUEL("Royal Duel"),
        HORDE("Pawn Horde");

        private final String displayName;
        Variant(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }

    public static final int SIZE = 4;
    private Piece[][][] grid = new Piece[SIZE][SIZE][SIZE];
    private Piece.Color currentTurn = Piece.Color.WHITE;
    private Piece.Color winner = null;
    private Variant currentVariant = Variant.CLASSIC;
    private Move lastMove = null;
    private final List<String> moveHistory = new ArrayList<>();
    private final Random random = new Random();

    public Board3D() {
        reset();
    }

    public void setVariant(Variant variant) {
        this.currentVariant = variant;
        reset();
    }

    public Variant getVariant() {
        return currentVariant;
    }

    public void reset() {
        grid = new Piece[SIZE][SIZE][SIZE];
        currentTurn = Piece.Color.WHITE;
        winner = null;
        lastMove = null;
        moveHistory.clear();

        switch (currentVariant) {
            case CLASSIC:
                setupClassic();
                break;
            case KNIGHTS_CHAOS:
                setupKnightsChaos();
                break;
            case ROYAL_DUEL:
                setupRoyalDuel();
                break;
            case HORDE:
                setupHorde();
                break;
        }
    }

    private void setupClassic() {
        grid[0][0][0] = new Piece(Piece.Type.ROOK, Piece.Color.WHITE);
        grid[1][0][0] = new Piece(Piece.Type.KNIGHT, Piece.Color.WHITE);
        grid[2][0][0] = new Piece(Piece.Type.QUEEN, Piece.Color.WHITE);
        grid[3][0][0] = new Piece(Piece.Type.KING, Piece.Color.WHITE);
        grid[0][1][0] = new Piece(Piece.Type.BISHOP, Piece.Color.WHITE);
        grid[1][1][0] = new Piece(Piece.Type.PAWN, Piece.Color.WHITE);
        grid[2][1][0] = new Piece(Piece.Type.PAWN, Piece.Color.WHITE);
        grid[3][1][0] = new Piece(Piece.Type.BISHOP, Piece.Color.WHITE);
        for (int x = 0; x < SIZE; x++) grid[x][0][1] = new Piece(Piece.Type.PAWN, Piece.Color.WHITE);

        grid[0][3][3] = new Piece(Piece.Type.KING, Piece.Color.BLACK);
        grid[1][3][3] = new Piece(Piece.Type.QUEEN, Piece.Color.BLACK);
        grid[2][3][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
        grid[3][3][3] = new Piece(Piece.Type.ROOK, Piece.Color.BLACK);
        grid[0][2][3] = new Piece(Piece.Type.BISHOP, Piece.Color.BLACK);
        grid[1][2][3] = new Piece(Piece.Type.PAWN, Piece.Color.BLACK);
        grid[2][2][3] = new Piece(Piece.Type.PAWN, Piece.Color.BLACK);
        grid[3][2][3] = new Piece(Piece.Type.BISHOP, Piece.Color.BLACK);
        for (int x = 0; x < SIZE; x++) grid[x][3][2] = new Piece(Piece.Type.PAWN, Piece.Color.BLACK);
    }

    private void setupKnightsChaos() {
        grid[3][0][0] = new Piece(Piece.Type.KING, Piece.Color.WHITE);
        grid[0][0][0] = new Piece(Piece.Type.KNIGHT, Piece.Color.WHITE);
        grid[1][0][0] = new Piece(Piece.Type.KNIGHT, Piece.Color.WHITE);
        grid[2][0][0] = new Piece(Piece.Type.KNIGHT, Piece.Color.WHITE);
        for (int x = 0; x < SIZE; x++) grid[x][1][0] = new Piece(Piece.Type.KNIGHT, Piece.Color.WHITE);

        grid[0][3][3] = new Piece(Piece.Type.KING, Piece.Color.BLACK);
        grid[1][3][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
        grid[2][3][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
        grid[3][3][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
        for (int x = 0; x < SIZE; x++) grid[x][2][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
    }

    private void setupRoyalDuel() {
        grid[0][0][0] = new Piece(Piece.Type.ROOK, Piece.Color.WHITE);
        grid[1][0][0] = new Piece(Piece.Type.QUEEN, Piece.Color.WHITE);
        grid[2][0][0] = new Piece(Piece.Type.QUEEN, Piece.Color.WHITE);
        grid[3][0][0] = new Piece(Piece.Type.KING, Piece.Color.WHITE);
        grid[1][0][1] = new Piece(Piece.Type.BISHOP, Piece.Color.WHITE);
        grid[2][0][1] = new Piece(Piece.Type.BISHOP, Piece.Color.WHITE);

        grid[0][3][3] = new Piece(Piece.Type.KING, Piece.Color.BLACK);
        grid[1][3][3] = new Piece(Piece.Type.QUEEN, Piece.Color.BLACK);
        grid[2][3][3] = new Piece(Piece.Type.QUEEN, Piece.Color.BLACK);
        grid[3][3][3] = new Piece(Piece.Type.ROOK, Piece.Color.BLACK);
        grid[1][3][2] = new Piece(Piece.Type.BISHOP, Piece.Color.BLACK);
        grid[2][3][2] = new Piece(Piece.Type.BISHOP, Piece.Color.BLACK);
    }

    private void setupHorde() {
        // White: King + massive swarm of Pawns
        grid[3][0][0] = new Piece(Piece.Type.KING, Piece.Color.WHITE);
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < 2; y++) {
                if (grid[x][y][0] == null) grid[x][y][0] = new Piece(Piece.Type.PAWN, Piece.Color.WHITE);
                grid[x][y][1] = new Piece(Piece.Type.PAWN, Piece.Color.WHITE);
            }
        }
        // Black: Elite heavy pieces
        grid[0][3][3] = new Piece(Piece.Type.KING, Piece.Color.BLACK);
        grid[1][3][3] = new Piece(Piece.Type.QUEEN, Piece.Color.BLACK);
        grid[2][3][3] = new Piece(Piece.Type.ROOK, Piece.Color.BLACK);
        grid[3][3][3] = new Piece(Piece.Type.ROOK, Piece.Color.BLACK);
        grid[0][2][3] = new Piece(Piece.Type.BISHOP, Piece.Color.BLACK);
        grid[3][2][3] = new Piece(Piece.Type.KNIGHT, Piece.Color.BLACK);
    }

    public boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE && z >= 0 && z < SIZE;
    }

    public Piece getPiece(int x, int y, int z) {
        return inBounds(x, y, z) ? grid[x][y][z] : null;
    }

    public Piece.Color getCurrentTurn() { return currentTurn; }
    public Piece.Color getWinner() { return winner; }
    public boolean isGameOver() { return winner != null; }
    public Move getLastMove() { return lastMove; }
    public List<String> getMoveHistory() { return moveHistory; }

    public void executeMove(Move m) {
        if (isGameOver()) return;
        Piece moving = grid[m.x1][m.y1][m.z1];
        Piece target = grid[m.x2][m.y2][m.z2];

        int moveNum = moveHistory.size() + 1;
        moveHistory.add(moveNum + ". " + m.toNotation(moving, target));
        lastMove = m;

        if (target != null && target.type == Piece.Type.KING) {
            winner = moving.color;
        }

        if (moving.type == Piece.Type.PAWN) {
            if (moving.color == Piece.Color.WHITE && m.y2 == SIZE - 1 && m.z2 == SIZE - 1) {
                moving = new Piece(Piece.Type.QUEEN, Piece.Color.WHITE);
            } else if (moving.color == Piece.Color.BLACK && m.y2 == 0 && m.z2 == 0) {
                moving = new Piece(Piece.Type.QUEEN, Piece.Color.BLACK);
            }
        }

        grid[m.x2][m.y2][m.z2] = moving;
        grid[m.x1][m.y1][m.z1] = null;

        if (!isGameOver()) {
            currentTurn = currentTurn.opposite();
        }
    }

    public boolean isKingInCheck(Piece.Color color) {
        int kx = -1, ky = -1, kz = -1;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                for (int z = 0; z < SIZE; z++) {
                    Piece p = grid[x][y][z];
                    if (p != null && p.color == color && p.type == Piece.Type.KING) {
                        kx = x; ky = y; kz = z;
                    }
                }
            }
        }
        if (kx == -1) return false;

        for (Move m : getAllMoves(color.opposite())) {
            if (m.x2 == kx && m.y2 == ky && m.z2 == kz) return true;
        }
        return false;
    }

    public List<Move> getAllMoves(Piece.Color color) {
        List<Move> moves = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                for (int z = 0; z < SIZE; z++) {
                    Piece p = grid[x][y][z];
                    if (p != null && p.color == color) {
                        moves.addAll(getValidMoves(x, y, z));
                    }
                }
            }
        }
        return moves;
    }

    public List<Move> getValidMoves(int x, int y, int z) {
        List<Move> moves = new ArrayList<>();
        Piece p = getPiece(x, y, z);
        if (p == null) return moves;

        switch (p.type) {
            case ROOK:
                addSlidingMoves(moves, x, y, z, p.color, new int[][]{
                    {1,0,0}, {-1,0,0}, {0,1,0}, {0,-1,0}, {0,0,1}, {0,0,-1}
                });
                break;
            case BISHOP:
                addSlidingMoves(moves, x, y, z, p.color, new int[][]{
                    {1,1,0}, {1,-1,0}, {-1,1,0}, {-1,-1,0},
                    {1,0,1}, {1,0,-1}, {-1,0,1}, {-1,0,-1},
                    {0,1,1}, {0,1,-1}, {0,-1,1}, {0,-1,-1}
                });
                break;
            case QUEEN:
                for (int dx = -1; dx <= 1; dx++)
                    for (int dy = -1; dy <= 1; dy++)
                        for (int dz = -1; dz <= 1; dz++)
                            if (dx != 0 || dy != 0 || dz != 0)
                                addSlidingMoves(moves, x, y, z, p.color, new int[][]{{dx, dy, dz}});
                break;
            case KING:
                for (int dx = -1; dx <= 1; dx++)
                    for (int dy = -1; dy <= 1; dy++)
                        for (int dz = -1; dz <= 1; dz++)
                            if (dx != 0 || dy != 0 || dz != 0)
                                addStepMove(moves, x, y, z, x + dx, y + dy, z + dz, p.color);
                break;
            case KNIGHT:
                int[][] knightOffsets = {
                    {2,1,0}, {2,-1,0}, {-2,1,0}, {-2,-1,0},
                    {1,2,0}, {1,-2,0}, {-1,2,0}, {-1,-2,0},
                    {2,0,1}, {2,0,-1}, {-2,0,1}, {-2,0,-1},
                    {1,0,2}, {1,0,-2}, {-1,0,2}, {-1,0,-2},
                    {0,2,1}, {0,2,-1}, {0,-2,1}, {0,-2,-1},
                    {0,1,2}, {0,1,-2}, {0,-1,2}, {0,-1,-2}
                };
                for (int[] d : knightOffsets)
                    addStepMove(moves, x, y, z, x + d[0], y + d[1], z + d[2], p.color);
                break;
            case PAWN:
                int dir = (p.color == Piece.Color.WHITE) ? 1 : -1;
                if (inBounds(x, y + dir, z) && grid[x][y + dir][z] == null)
                    moves.add(new Move(x, y, z, x, y + dir, z));
                if (inBounds(x, y, z + dir) && grid[x][y][z + dir] == null)
                    moves.add(new Move(x, y, z, x, y, z + dir));
                int[][] capOffsets = {{1, dir, 0}, {-1, dir, 0}, {1, 0, dir}, {-1, 0, dir}, {0, dir, dir}};
                for (int[] d : capOffsets) {
                    int nx = x + d[0], ny = y + d[1], nz = z + d[2];
                    Piece target = getPiece(nx, ny, nz);
                    if (target != null && target.color != p.color)
                        moves.add(new Move(x, y, z, nx, ny, nz));
                }
                break;
        }
        return moves;
    }

    private void addSlidingMoves(List<Move> moves, int x, int y, int z, Piece.Color color, int[][] dirs) {
        for (int[] d : dirs) {
            int nx = x + d[0], ny = y + d[1], nz = z + d[2];
            while (inBounds(nx, ny, nz)) {
                Piece target = grid[nx][ny][nz];
                if (target == null) {
                    moves.add(new Move(x, y, z, nx, ny, nz));
                } else {
                    if (target.color != color) moves.add(new Move(x, y, z, nx, ny, nz));
                    break;
                }
                nx += d[0]; ny += d[1]; nz += d[2];
            }
        }
    }

    private void addStepMove(List<Move> moves, int x1, int y1, int z1, int x2, int y2, int z2, Piece.Color color) {
        if (!inBounds(x2, y2, z2)) return;
        Piece target = grid[x2][y2][z2];
        if (target == null || target.color != color) moves.add(new Move(x1, y1, z1, x2, y2, z2));
    }

    public Move pickAIMove() {
        List<Move> all = getAllMoves(currentTurn);
        if (all.isEmpty()) return null;

        int bestScore = -1;
        List<Move> bestMoves = new ArrayList<>();
        for (Move m : all) {
            Piece target = getPiece(m.x2, m.y2, m.z2);
            int score = (target != null) ? target.type.value : 0;
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(m);
            } else if (score == bestScore) {
                bestMoves.add(m);
            }
        }
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }
}
