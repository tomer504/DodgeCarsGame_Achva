import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameWindow::new);
    }
}

enum Difficulty {
    EASY(3, 3, 5),
    MEDIUM(5, 4, 7),
    HARD(7, 5, 9);

    public final int enemyCount;
    public final int enemyMinSpeed;
    public final int enemyMaxSpeed;

    Difficulty(int enemyCount, int enemyMinSpeed, int enemyMaxSpeed) {
        this.enemyCount = enemyCount;
        this.enemyMinSpeed = enemyMinSpeed;
        this.enemyMaxSpeed = enemyMaxSpeed;
    }
}
