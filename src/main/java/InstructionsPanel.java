import javax.swing.*;
import java.awt.*;

class InstructionsPanel extends JPanel {
    public InstructionsPanel(GameWindow window) {
        setLayout(new BorderLayout());
        JTextArea instructions = new JTextArea(
                "ברוך הבא למשחק!\n\n" +
                        "מטרה: להתחמק ממכוניות הנוסעות מלמעלה למטה בתוך נתיבים.\n\n" +
                        "שליטה:\n" +
                        "חיצים = תנועה ימינה/שמאלה/קדימה/אחורה\n" +
                        "P = השהייה/המשך\n" +
                        "R = התחלת משחק חדש בסיום\n\n" +
                        "בחרו רמת קושי ולחצו 'התחל'."
        );
        instructions.setEditable(false);
        instructions.setFont(new Font("Rubik", Font.PLAIN, 16));
        instructions.setMargin(new Insets(16, 16, 16, 16));
        JPanel center = new JPanel(new BorderLayout());
        center.add(instructions, BorderLayout.CENTER);
        JPanel controls = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        controls.add(new JLabel("רמת קושי:"), gbc);
        JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
        difficultyBox.setSelectedItem(Difficulty.MEDIUM);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.LINE_START;
        controls.add(difficultyBox, gbc);
        JButton startButton = new JButton("התחל");
        startButton.addActionListener(e -> window.startGame((Difficulty) difficultyBox.getSelectedItem()));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        controls.add(startButton, gbc);
        center.add(controls, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }
}
