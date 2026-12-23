public class Move {
    public final int x1, y1, z1;
    public final int x2, y2, z2;

    public Move(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.x2 = x2;
        this.y2 = y2;
        this.z2 = z2;
    }

    public String toNotation(Piece moved, Piece captured) {
        String side = (moved.color == Piece.Color.WHITE) ? "W" : "B";
        String from = coord(x1, y1, z1);
        String to = coord(x2, y2, z2);
        String sep = (captured != null) ? " × " : " → ";
        return side + ": " + moved.type.label + " " + from + sep + to;
    }

    private String coord(int x, int y, int z) {
        char file = (char) ('a' + x);
        return "" + file + (y + 1) + "·L" + (z + 1);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move)) return false;
        Move m = (Move) o;
        return x1 == m.x1 && y1 == m.y1 && z1 == m.z1 &&
               x2 == m.x2 && y2 == m.y2 && z2 == m.z2;
    }
}
