import java.awt.*;

class PlayerCar extends GameObject {
    private final int speed = 10;

    public PlayerCar(int x, int y) {
        super(x, y, 50, 50);
    }

    public void move(int dx, int dy, int maxW, int maxH) {
        x = Math.max(0, Math.min(maxW - w, x + dx * speed));
        y = Math.max(0, Math.min(maxH - h, y + dy * speed));
    }

    public void clamp(int minX, int minY, int maxX, int maxY) {
        x = Math.max(minX, Math.min(maxX - w, x));
        y = Math.max(minY, Math.min(maxY - h, y));
    }

    public void draw(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect(x, y, w, h);
    }
}
