public class Piece {
    public enum Type {
        KING("K", 1000),
        QUEEN("Q", 9),
        ROOK("R", 5),
        BISHOP("B", 3),
        KNIGHT("N", 3),
        PAWN("P", 1);

        public final String label;
        public final int value;

        Type(String label, int value) {
            this.label = label;
            this.value = value;
        }
    }

    public enum Color {
        WHITE, BLACK;

        public Color opposite() {
            return this == WHITE ? BLACK : WHITE;
        }
    }

    public final Type type;
    public final Color color;

    public Piece(Type type, Color color) {
        this.type = type;
        this.color = color;
    }
}
