import java.awt.*;

abstract class GameObject {
    protected int x, y, w, h;

    public GameObject(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, w, h);
    }
}
