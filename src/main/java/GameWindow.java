import javax.swing.*;

class GameWindow extends JFrame {
    public GameWindow() {
        setTitle("Dodge Cars Game");
        setSize(600, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new InstructionsPanel(this));
        setVisible(true);
    }

    public void startGame(Difficulty difficulty) {
        setContentPane(new GamePanel(difficulty));
        revalidate();
    }
}