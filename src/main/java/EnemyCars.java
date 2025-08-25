import java.awt.*;

class EnemyCars extends GameObject implements Runnable {
    private final GamePanel world;
    private int vy; // vertical speed (variable)
    private volatile boolean running = true;
    private final int sleepMs = 16; // ~60fps

    public EnemyCars(GamePanel world, int x, int y, int speed) {
        super(x, y, 50, 80);
        this.world = world;
        this.vy = speed;
    }

    public void stop() {
        running = false;
    }

    public void setSpeed(int speed) {
        this.vy = speed;
    }

    @Override
    public void run() {
        while (running) {
            if (!world.isPaused() && !world.isGameOver()) {
                y += vy;
                if (y > world.getHeight()) {
                    world.respawnInLane(this, true); // עבר → מעלה ניקוד
                }
            }
            try {
                Thread.sleep(sleepMs);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public void draw(Graphics2D g) {
        g.setColor(Color.CYAN.brighter());
        g.fillRect(x, y, w, h);
    }
}
