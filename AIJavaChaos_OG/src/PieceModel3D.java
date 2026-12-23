import java.util.ArrayList;
import java.util.List;

public class PieceModel3D {
    public static class Face {
        public final Vec3[] verts;
        public final boolean isAccent; // e.g., gold crown/cross

        public Face(Vec3[] verts, boolean isAccent) {
            this.verts = verts;
            this.isAccent = isAccent;
        }
    }

    public static List<Face> getModel(Piece.Type type) {
        List<Face> faces = new ArrayList<>();
        // Every piece starts with a sturdy 3D pedestal base
        addBox(faces, 0, 0.05, 0, 0.28, 0.05, 0.28, false);

        switch (type) {
            case PAWN:
                addBox(faces, 0, 0.22, 0, 0.14, 0.14, 0.14, false);
                addBox(faces, 0, 0.44, 0, 0.17, 0.11, 0.17, false);
                break;

            case ROOK:
                addBox(faces, 0, 0.32, 0, 0.18, 0.24, 0.18, false);
                // 4 corner battlements on top
                double b = 0.13;
                addBox(faces, -b, 0.62, -b, 0.06, 0.08, 0.06, false);
                addBox(faces,  b, 0.62, -b, 0.06, 0.08, 0.06, false);
                addBox(faces, -b, 0.62,  b, 0.06, 0.08, 0.06, false);
                addBox(faces,  b, 0.62,  b, 0.06, 0.08, 0.06, false);
                break;

            case KNIGHT:
                // Neck + protruding snout
                addBox(faces, 0, 0.26, -0.04, 0.15, 0.18, 0.15, false);
                addBox(faces, 0, 0.48,  0.05, 0.13, 0.10, 0.22, false);
                // Ears
                addPyramid(faces, -0.08, 0.58, -0.08, 0.05, 0.12, false);
                addPyramid(faces,  0.08, 0.58, -0.08, 0.05, 0.12, false);
                break;

            case BISHOP:
                addBox(faces, 0, 0.28, 0, 0.15, 0.20, 0.15, false);
                addPyramid(faces, 0, 0.48, 0, 0.17, 0.30, false);
                addBox(faces, 0, 0.80, 0, 0.05, 0.05, 0.05, true);
                break;

            case QUEEN:
                addBox(faces, 0, 0.34, 0, 0.16, 0.26, 0.16, false);
                addBox(faces, 0, 0.64, 0, 0.21, 0.06, 0.21, true);
                // 4 crown spikes
                addPyramid(faces, -0.14, 0.70, -0.14, 0.06, 0.18, true);
                addPyramid(faces,  0.14, 0.70, -0.14, 0.06, 0.18, true);
                addPyramid(faces, -0.14, 0.70,  0.14, 0.06, 0.18, true);
                addPyramid(faces,  0.14, 0.70,  0.14, 0.06, 0.18, true);
                break;

            case KING:
                addBox(faces, 0, 0.36, 0, 0.18, 0.28, 0.18, false);
                addBox(faces, 0, 0.68, 0, 0.22, 0.06, 0.22, true);
                // 3D Cross on top
                addBox(faces, 0, 0.84, 0, 0.05, 0.14, 0.05, true);
                addBox(faces, 0, 0.87, 0, 0.14, 0.04, 0.05, true);
                break;
        }
        return faces;
    }

    private static void addBox(List<Face> faces, double cx, double cy, double cz,
                               double hx, double hy, double hz, boolean accent) {
        Vec3[] v = {
            new Vec3(cx - hx, cy - hy, cz - hz),
            new Vec3(cx + hx, cy - hy, cz - hz),
            new Vec3(cx + hx, cy + hy, cz - hz),
            new Vec3(cx - hx, cy + hy, cz - hz),
            new Vec3(cx - hx, cy - hy, cz + hz),
            new Vec3(cx + hx, cy - hy, cz + hz),
            new Vec3(cx + hx, cy + hy, cz + hz),
            new Vec3(cx - hx, cy + hy, cz + hz)
        };
        faces.add(new Face(new Vec3[]{v[0], v[1], v[2], v[3]}, accent)); // back
        faces.add(new Face(new Vec3[]{v[4], v[5], v[6], v[7]}, accent)); // front
        faces.add(new Face(new Vec3[]{v[0], v[4], v[7], v[3]}, accent)); // left
        faces.add(new Face(new Vec3[]{v[1], v[5], v[6], v[2]}, accent)); // right
        faces.add(new Face(new Vec3[]{v[3], v[2], v[6], v[7]}, accent)); // top
        faces.add(new Face(new Vec3[]{v[0], v[1], v[5], v[4]}, accent)); // bottom
    }

    private static void addPyramid(List<Face> faces, double cx, double baseY, double cz,
                                   double r, double h, boolean accent) {
        Vec3 b0 = new Vec3(cx - r, baseY, cz - r);
        Vec3 b1 = new Vec3(cx + r, baseY, cz - r);
        Vec3 b2 = new Vec3(cx + r, baseY, cz + r);
        Vec3 b3 = new Vec3(cx - r, baseY, cz + r);
        Vec3 tip = new Vec3(cx, baseY + h, cz);

        faces.add(new Face(new Vec3[]{b0, b1, tip}, accent));
        faces.add(new Face(new Vec3[]{b1, b2, tip}, accent));
        faces.add(new Face(new Vec3[]{b2, b3, tip}, accent));
        faces.add(new Face(new Vec3[]{b3, b0, tip}, accent));
        faces.add(new Face(new Vec3[]{b0, b1, b2, b3}, accent));
    }
}
