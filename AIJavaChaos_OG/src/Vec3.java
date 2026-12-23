import java.awt.Point;

public class Vec3 {
    public double x, y, z;

    public Vec3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3 add(Vec3 o) {
        return new Vec3(x + o.x, y + o.y, z + o.z);
    }

    public Vec3 sub(Vec3 o) {
        return new Vec3(x - o.x, y - o.y, z - o.z);
    }

    public Vec3 scale(double s) {
        return new Vec3(x * s, y * s, z * s);
    }

    public double dot(Vec3 o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public Vec3 cross(Vec3 o) {
        return new Vec3(
            y * o.z - z * o.y,
            z * o.x - x * o.z,
            x * o.y - y * o.x
        );
    }

    public Vec3 normalize() {
        double len = Math.sqrt(x * x + y * y + z * z);
        return (len == 0) ? new Vec3(0, 1, 0) : new Vec3(x / len, y / len, z / len);
    }

    public Vec3 rotateY(double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec3(
            x * cos + z * sin,
            y,
            -x * sin + z * cos
        );
    }

    public Vec3 rotateX(double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec3(
            x,
            y * cos - z * sin,
            y * sin + z * cos
        );
    }

    public Point project(int width, int height, double fov, double cameraDist) {
        double dist = cameraDist - this.z;
        if (dist < 0.1) dist = 0.1;
        double scale = fov / dist;
        int sx = (int) Math.round(width / 2.0 + this.x * scale);
        int sy = (int) Math.round(height / 2.0 - this.y * scale);
        return new Point(sx, sy);
    }
}
