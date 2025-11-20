// main/LoadingScreen.java
package main;

import javax.swing.*;
import java.awt.*;

public class LoadingScreen extends JPanel {
    private static final String LOADING_TEXT = "Cargando...";
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Font LOADING_FONT = new Font("Serif", Font.BOLD, 48);
    private static final Color BACKGROUND_COLOR = Color.BLACK;

    public LoadingScreen(JFrame frame, java.util.List<InventorySlot> inventory) { // 🔸 Recibe inventario
        setLayout(null);
        setBackground(BACKGROUND_COLOR);

        Timer timer = new Timer(3000, e -> {
            Main.startLevel1(frame, inventory); // 🔸 Pasa inventario
        });
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(BACKGROUND_COLOR);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(LOADING_FONT);
        g.setColor(TEXT_COLOR);

        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(LOADING_TEXT);
        int textX = (getWidth() - textWidth) / 2;
        int textY = getHeight() / 2;

        g.drawString(LOADING_TEXT, textX, textY);
    }
}