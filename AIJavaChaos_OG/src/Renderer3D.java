import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Renderer3D extends JPanel {
    private final Board3D board;
    private final Runnable onStateChange;

    private double yaw = 0.65;
    private double pitch = 0.45;
    private double cameraDist = 14.5;
    private final double fov = 680.0;
    private final double tileSize = 1.05;
    private final double layerGap = 2.0;

    private Point lastMouse;
    private boolean dragging = false;

    private int[] selected = null;
    private List<Move> highlightedMoves = new ArrayList<>();
    private List<TileRender> lastRenderedTiles = new ArrayList<>();
    private boolean aiEnabled = true;

    private static class TileRender {
        int x, y, z;
        double cx, wy, cz;
        double depth;
        Polygon poly;
    }

    private static class ProjectedFace {
        Polygon poly;
        double depth;
        Color color;
    }

    public Renderer3D(Board3D board, Runnable onStateChange) {
        this.board = board;
        this.onStateChange = onStateChange;
        setBackground(new Color(20, 24, 33));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMouse = e.getPoint();
                dragging = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastMouse != null) {
                    int dx = e.getX() - lastMouse.x;
                    int dy = e.getY() - lastMouse.y;
                    if (Math.abs(dx) > 2 || Math.abs(dy) > 2) dragging = true;
                    yaw += dx * 0.01;
                    pitch = Math.max(-1.2, Math.min(1.2, pitch + dy * 0.01));
                    lastMouse = e.getPoint();
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragging) handleClick(e.getPoint());
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                cameraDist = Math.max(8.0, Math.min(24.0, cameraDist + e.getWheelRotation() * 0.8));
                repaint();
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public void setAiEnabled(boolean enabled) { this.aiEnabled = enabled; }

    public void resetCamera() {
        yaw = 0.65; pitch = 0.45; cameraDist = 14.5;
        repaint();
    }

    public void clearSelection() {
        selected = null;
        highlightedMoves.clear();
        repaint();
    }

    private void handleClick(Point p) {
        if (board.isGameOver()) return;
        for (int i = lastRenderedTiles.size() - 1; i >= 0; i--) {
            TileRender tr = lastRenderedTiles.get(i);
            if (tr.poly.contains(p)) {
                onTileClicked(tr.x, tr.y, tr.z);
                return;
            }
        }
        clearSelection();
    }

    private void onTileClicked(int x, int y, int z) {
        if (selected != null) {
            for (Move m : highlightedMoves) {
                if (m.x2 == x && m.y2 == y && m.z2 == z) {
                    board.executeMove(m);
                    selected = null;
                    highlightedMoves.clear();
                    onStateChange.run();
                    repaint();

                    if (aiEnabled && !board.isGameOver() && board.getCurrentTurn() == Piece.Color.BLACK) {
                        Timer aiTimer = new Timer(450, evt -> {
                            Move aiMove = board.pickAIMove();
                            if (aiMove != null) {
                                board.executeMove(aiMove);
                                onStateChange.run();
                                repaint();
                            }
                        });
                        aiTimer.setRepeats(false);
                        aiTimer.start();
                    }
                    return;
                }
            }
        }

        Piece clicked = board.getPiece(x, y, z);
        if (clicked != null && clicked.color == board.getCurrentTurn()) {
            selected = new int[]{x, y, z};
            highlightedMoves = board.getValidMoves(x, y, z);
        } else {
            selected = null;
            highlightedMoves.clear();
        }
        repaint();
    }

    private Vec3 transform(double wx, double wy, double wz) {
        return new Vec3(wx, wy, wz).rotateY(yaw).rotateX(pitch);
    }

    private Vec3 tileCenterWorld(int x, int y, int z) {
        return new Vec3((x - 1.5) * tileSize, (z - 1.5) * layerGap, (y - 1.5) * tileSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Move last = board.getLastMove();

        List<TileRender> tiles = new ArrayList<>();
        for (int z = 0; z < Board3D.SIZE; z++) {
            double wy = (z - 1.5) * layerGap;
            for (int y = 0; y < Board3D.SIZE; y++) {
                for (int x = 0; x < Board3D.SIZE; x++) {
                    double cx = (x - 1.5) * tileSize;
                    double cz = (y - 1.5) * tileSize;
                    double half = tileSize / 2.0;

                    Vec3[] corners = {
                        transform(cx - half, wy, cz - half),
                        transform(cx + half, wy, cz - half),
                        transform(cx + half, wy, cz + half),
                        transform(cx - half, wy, cz + half)
                    };

                    Polygon poly = new Polygon();
                    for (Vec3 c : corners) {
                        Point pt = c.project(w, h, fov, cameraDist);
                        poly.addPoint(pt.x, pt.y);
                    }

                    Vec3 center3D = transform(cx, wy, cz);
                    TileRender tr = new TileRender();
                    tr.x = x; tr.y = y; tr.z = z;
                    tr.cx = cx; tr.wy = wy; tr.cz = cz;
                    tr.depth = center3D.z;
                    tr.poly = poly;
                    tiles.add(tr);
                }
            }
        }

        tiles.sort(Comparator.comparingDouble(t -> t.depth));
        lastRenderedTiles = tiles;

        for (TileRender tr : tiles) {
            boolean isLight = (tr.x + tr.y + tr.z) % 2 == 0;
            boolean isSelected = selected != null && selected[0] == tr.x && selected[1] == tr.y && selected[2] == tr.z;
            boolean isMoveTarget = highlightedMoves.stream().anyMatch(m -> m.x2 == tr.x && m.y2 == tr.y && m.z2 == tr.z);
            boolean isLastFrom = last != null && last.x1 == tr.x && last.y1 == tr.y && last.z1 == tr.z;
            boolean isLastTo = last != null && last.x2 == tr.x && last.y2 == tr.y && last.z2 == tr.z;

            Color fill;
            if (isSelected) {
                fill = new Color(255, 200, 60, 215);
            } else if (isMoveTarget) {
                fill = (board.getPiece(tr.x, tr.y, tr.z) != null)
                    ? new Color(235, 75, 75, 215)
                    : new Color(75, 210, 120, 195);
            } else if (isLastTo) {
                fill = new Color(80, 175, 255, 200);   // Last move destination
            } else if (isLastFrom) {
                fill = new Color(80, 175, 255, 115);   // Last move origin
            } else if (isLight) {
                fill = new Color(200, 210, 225, 120);
            } else {
                fill = new Color(75, 90, 115, 135);
            }

            g2.setColor(fill);
            g2.fillPolygon(tr.poly);
            g2.setColor(new Color(255, 255, 255, 65));
            g2.drawPolygon(tr.poly);

            Piece piece = board.getPiece(tr.x, tr.y, tr.z);
            if (piece != null) {
                drawPieceModel(g2, piece, tr.cx, tr.wy, tr.cz, w, h);
            }
        }

        // Draw subtle 3D trajectory line for the last move
        if (last != null) {
            Vec3 fromW = tileCenterWorld(last.x1, last.y1, last.z1);
            Vec3 toW = tileCenterWorld(last.x2, last.y2, last.z2);
            Point p1 = transform(fromW.x, fromW.y + 0.15, fromW.z).project(w, h, fov, cameraDist);
            Point p2 = transform(toW.x, toW.y + 0.15, toW.z).project(w, h, fov, cameraDist);

            g2.setColor(new Color(110, 215, 255, 190));
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            g2.fillOval(p2.x - 4, p2.y - 4, 8, 8);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    private void drawPieceModel(Graphics2D g2, Piece piece, double cx, double wy, double cz, int w, int h) {
        List<PieceModel3D.Face> model = PieceModel3D.getModel(piece.type);
        List<ProjectedFace> projected = new ArrayList<>();
        Vec3 lightDir = new Vec3(0.4, 0.8, 0.5).normalize();

        for (PieceModel3D.Face f : model) {
            Vec3[] tVerts = new Vec3[f.verts.length];
            double avgZ = 0;
            Polygon poly = new Polygon();

            for (int i = 0; i < f.verts.length; i++) {
                Vec3 lv = f.verts[i];
                tVerts[i] = transform(cx + lv.x, wy + lv.y, cz + lv.z);
                avgZ += tVerts[i].z;
                Point pt = tVerts[i].project(w, h, fov, cameraDist);
                poly.addPoint(pt.x, pt.y);
            }
            avgZ /= f.verts.length;

            // Flat directional shading
            Vec3 e1 = tVerts[1].sub(tVerts[0]);
            Vec3 e2 = tVerts[2].sub(tVerts[0]);
            Vec3 normal = e1.cross(e2).normalize();
            double shade = 0.55 + 0.45 * Math.abs(normal.dot(lightDir));

            Color base;
            if (f.isAccent) {
                base = new Color(245, 195, 55); // Gold accents for King/Queen/Bishop
            } else if (piece.color == Piece.Color.WHITE) {
                base = new Color(238, 242, 248);
            } else {
                base = new Color(58, 66, 82);
            }

            Color shaded = new Color(
                Math.min(255, (int) (base.getRed() * shade)),
                Math.min(255, (int) (base.getGreen() * shade)),
                Math.min(255, (int) (base.getBlue() * shade))
            );

            ProjectedFace pf = new ProjectedFace();
            pf.poly = poly;
            pf.depth = avgZ;
            pf.color = shaded;
            projected.add(pf);
        }

        projected.sort(Comparator.comparingDouble(pf -> pf.depth));

        for (ProjectedFace pf : projected) {
            g2.setColor(pf.color);
            g2.fillPolygon(pf.poly);
            g2.setColor(new Color(0, 0, 0, 75));
            g2.drawPolygon(pf.poly);
        }
    }
}
