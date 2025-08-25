import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GamePanel extends JPanel {
    private final PlayerCar playerCar;
    private final List<EnemyCars> enemies = new CopyOnWriteArrayList<>();
    private final List<Thread> enemyThreads = new ArrayList<>();

    private volatile boolean running = true;
    private volatile boolean paused = false;
    private volatile boolean gameOver = false;

    // ניקוד: רק מכוניות שנעקפו
    private long carsDodged = 0;

    private Thread gameLoop;
    private final Set<Integer> pressedKeys = new HashSet<>();

    // כביש/נתיבים
    private final int ROAD_MARGIN = 100;    // שוליים משמאל/ימין
    private final int LANE_COUNT = 4;
    private int roadLeft = ROAD_MARGIN, roadRight = ROAD_MARGIN, laneWidth = 0;

    private final Difficulty difficulty;
    private final Random rand = new Random();

    public GamePanel(Difficulty difficulty) {
        this.difficulty = difficulty;
        setBackground(Color.BLACK);
        setFocusable(true);
        // 1) שחקן בהתחלה ב-(0,0) — המיקום האמיתי ייקבע אחרי שה-UI מוכן
        playerCar = new PlayerCar(0, 0);
        setupKeyBindings();
        // 2) יצירת אויבים + התחלת ה-Threads שלהם (זה בסדר שיהיו כבר פעילים)
        for (int i = 0; i < difficulty.enemyCount; i++) {
            int x = 0;                       // זמני, לא משנה
            int y = -rand.nextInt(600) - 80; // מעל המסך
            int speed = difficulty.enemyMinSpeed + rand.nextInt(difficulty.enemyMaxSpeed - difficulty.enemyMinSpeed + 1);
            EnemyCars enemy = new EnemyCars(this, x, y, speed);
            enemies.add(enemy);
            respawnInLane(enemy, false); // למקם, בלי להעלות ניקוד
            Thread t = new Thread(enemy, "Enemy-" + i);
            t.start();
            enemyThreads.add(t);
        }

        gameLoop = new Thread(() -> {
            long last = System.nanoTime();
            final double nsPerTick = 1_000_000_000.0 / 60.0;
            double delta = 0;
            while (running) {
                long now = System.nanoTime();
                delta += (now - last) / nsPerTick;
                last = now;
                while (delta >= 1) {
                    if (!paused && !gameOver) tick();
                    delta -= 1;
                }
                repaint();
                try {
                    Thread.sleep(2);
                } catch (InterruptedException ignored) {
                }
            }
        }, "GameLoop");

        // 4) רק עכשיו - אחרי שבנינו את gameLoop - נרשום פעולה שתופעל כשיש גודל אמיתי
        SwingUtilities.invokeLater(() -> {
            // לחשב את הכביש לפי הגודל בפועל
            roadLeft = ROAD_MARGIN;
            roadRight = Math.max(roadLeft + 200, getWidth() - ROAD_MARGIN);
            laneWidth = Math.max(1, (roadRight - roadLeft) / Math.max(1, LANE_COUNT));
            // להציב את השחקן בתחתית-אמצע, מהודק לגבולות הכביש
            int centerX = getWidth() / 2 - playerCar.w / 2;
            playerCar.x = Math.max(roadLeft, Math.min(roadRight - playerCar.w, centerX));
            playerCar.y = Math.max(0, getHeight() - playerCar.h - 30);

            // להתחיל את לולאת המשחק עכשיו כשבטוח שהיא כבר נבנתה
            if (!gameLoop.isAlive()) {
                gameLoop.start();
            }
            requestFocusInWindow();
            repaint();
        });
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    private void tick() {
        // הגנה מפני מצב מוקדם בו הגודל עוד לא נקבע
        if (getWidth() <= 0 || getHeight() <= 0) return;
        // עדכון גאומטריית כביש
        roadLeft = ROAD_MARGIN;
        roadRight = Math.max(roadLeft + 200, getWidth() - ROAD_MARGIN);
        laneWidth = Math.max(1, (roadRight - roadLeft) / Math.max(1, LANE_COUNT));
        // תנועה מהמקלדת
        int dx = 0, dy = 0;
        if (pressedKeys.contains(KeyEvent.VK_LEFT)) dx -= 1;
        if (pressedKeys.contains(KeyEvent.VK_RIGHT)) dx += 1;
        if (pressedKeys.contains(KeyEvent.VK_UP)) dy -= 1;
        if (pressedKeys.contains(KeyEvent.VK_DOWN)) dy += 1;
        playerCar.move(dx, dy, getWidth(), getHeight());
        // תיחום השחקן לכביש
        playerCar.clamp(roadLeft, 0, roadRight, getHeight());
        // בדיקת התנגשויות
        Rectangle p = playerCar.getBounds();
        for (EnemyCars e : enemies) {
            if (p.intersects(e.getBounds())) {
                gameOver = true;
                paused = false;
                stopEnemyThreads();
                break;
            }
        }
    }

    private void stopEnemyThreads() {
        for (EnemyCars e : enemies) e.stop();
        for (Thread t : enemyThreads) {
            try {
                t.join(50);
            } catch (InterruptedException ignored) {
            }
        }
    }

    private void setupKeyBindings() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "left_pressed");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, true), "left_released");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "right_pressed");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, true), "right_released");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0, false), "up_pressed");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0, true), "up_released");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, false), "down_pressed");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, true), "down_released");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0, false), "pause_toggle");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0, false), "restart");

        actionMap.put("left_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.add(KeyEvent.VK_LEFT);
            }
        });
        actionMap.put("left_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.remove(KeyEvent.VK_LEFT);
            }
        });
        actionMap.put("right_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.add(KeyEvent.VK_RIGHT);
            }
        });
        actionMap.put("right_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.remove(KeyEvent.VK_RIGHT);
            }
        });
        actionMap.put("up_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.add(KeyEvent.VK_UP);
            }
        });
        actionMap.put("up_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.remove(KeyEvent.VK_UP);
            }
        });
        actionMap.put("down_pressed", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.add(KeyEvent.VK_DOWN);
            }
        });
        actionMap.put("down_released", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.remove(KeyEvent.VK_DOWN);
            }
        });
        actionMap.put("pause_toggle", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver) paused = !paused;
            }
        });
        actionMap.put("restart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameOver) {
                    Container top = SwingUtilities.getWindowAncestor(GamePanel.this);
                    if (top instanceof GameWindow gw) {
                        gw.startGame(difficulty);
                    }
                }
            }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // ציור כביש וקווי נתיב
        int roadLeftLocal = ROAD_MARGIN;
        int roadRightLocal = Math.max(roadLeftLocal + 200, getWidth() - ROAD_MARGIN);
        int roadWidth = Math.max(0, roadRightLocal - roadLeftLocal);
        int laneWidthLocal = Math.max(1, roadWidth / Math.max(1, LANE_COUNT));
        g2.setColor(new Color(40, 40, 40));
        g2.fillRect(roadLeftLocal, 0, roadWidth, getHeight());
        g2.setColor(new Color(241, 229, 5, 191));
        for (int i = 1; i < LANE_COUNT; i++) {
            int x = roadLeftLocal + i * laneWidthLocal;
            g2.drawLine(x, 0, x, getHeight());
        }
        playerCar.draw(g2);
        for (EnemyCars e : enemies) e.draw(g2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Rubik", Font.BOLD, 18));
        g2.drawString("Passed: " + carsDodged, 12, 24);
        if (paused) drawCenterBanner(g2, "PAUSED — press P to resume");
        if (gameOver) drawCenterBanner(g2, "GAME OVER — press R to restart");
        g2.dispose();
    }

    private void drawCenterBanner(Graphics2D g2, String text) {
        Font f = new Font("Rubik", Font.BOLD, 28);
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics(f);
        int textW = fm.stringWidth(text);
        int textH = fm.getHeight();
        int cx = getWidth() / 2 - textW / 2;
        int cy = getHeight() / 2 - textH / 2;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(cx - 20, cy - textH, textW + 40, textH + 24, 16, 16);
        g2.setColor(Color.ORANGE);
        g2.drawString(text, cx, cy);
    }

    // ריספאון אויב בנתיב אקראי ומניית "Passed"
    // ריספאון אויב בנתיב — עם אפשרות לבחור אם לספור כ"עבר"
    public void respawnInLane(EnemyCars e, boolean countAsPassed) {
        // חשב גאומטריית כביש עדכנית
        roadLeft  = ROAD_MARGIN;
        roadRight = Math.max(roadLeft + 200, getWidth() - ROAD_MARGIN);
        laneWidth = Math.max(1, (roadRight - roadLeft) / Math.max(1, LANE_COUNT));
        int lane = rand.nextInt(Math.max(1, LANE_COUNT));
        int laneStartX = roadLeft + lane * laneWidth;
        int laneEndX   = laneStartX + laneWidth;
        // מיקום ממורכז בנתיב
        int centeredX = laneStartX + (laneWidth - e.w) / 2;
        int clampedX  = Math.max(laneStartX, Math.min(laneEndX - e.w, centeredX));
        e.x = clampedX;
        e.y = -e.h - rand.nextInt(200);
        // עדכון מהירות לפי רמת קושי
        int speed = difficulty.enemyMinSpeed +
                rand.nextInt(difficulty.enemyMaxSpeed - difficulty.enemyMinSpeed + 1);
        e.setSpeed(speed);
        // העלאת ניקוד רק אם זה באמת "עבר" (ולא בספאון ראשוני)
        if (countAsPassed) {
            carsDodged++;
        }
    }


    @Override
    public void removeNotify() {
        running = false;
        stopEnemyThreads();
        super.removeNotify();
    }
}
