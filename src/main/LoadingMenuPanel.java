package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.imageio.ImageIO;

public class LoadingMenuPanel extends JPanel {
    private static final String GAME_TITLE = "La mansión de Oda";
    private static final String START_BUTTON_TEXT = "Comenzar";

    private static final Color TITLE_COLOR = new Color(255, 255, 255);
    private static final Color BUTTON_BG_COLOR = new Color(70, 130, 180);
    private static final Color BUTTON_FG_COLOR = Color.WHITE;
    private static final Color BUTTON_HOVER_COLOR = new Color(100, 149, 237);
    private static final Font TITLE_FONT = new Font("Serif", Font.BOLD, 48);
    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 24);

    private Image backgroundImage = null;
    private JFrame frame;
    private JButton startButton;

    public LoadingMenuPanel(JFrame frame) {
        this.frame = frame;
        setLayout(null);
        setPreferredSize(new Dimension(GamePanel.DEFAULT_WIDTH, GamePanel.DEFAULT_HEIGHT));

        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("images/Casa.jpeg"));
        } catch (IOException e) {
            System.err.println("⚠️ No se pudo cargar la imagen de fondo del menú: images/Casa.jpeg");
            e.printStackTrace();
        }

        startButton = new JButton(START_BUTTON_TEXT);
        styleButton(startButton);
        // 🔸 Cambio: ahora va a la historia, no directamente al juego
        startButton.addActionListener(e -> Main.startStory(frame));

        add(startButton);
        repositionComponents();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                repositionComponents();
            }
        });
    }

    private void styleButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_FG_COLOR);
        button.setBackground(BUTTON_BG_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(BUTTON_HOVER_COLOR);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(BUTTON_BG_COLOR);
            }
        });
    }

    private void repositionComponents() {
        int width = getWidth();
        int height = getHeight();

        FontMetrics fm = getFontMetrics(BUTTON_FONT);
        int textWidth = fm.stringWidth(START_BUTTON_TEXT);
        int buttonWidth = Math.max(textWidth + 40, 180);
        int buttonHeight = 60;
        int buttonX = (width - buttonWidth) / 2;
        int buttonY = (int) (height * 0.65) - buttonHeight / 2;

        startButton.setBounds(buttonX, buttonY, buttonWidth, buttonHeight);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(0, 0, 30));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        g.setFont(TITLE_FONT);
        g.setColor(TITLE_COLOR);

        FontMetrics fm = g.getFontMetrics();
        int titleWidth = fm.stringWidth(GAME_TITLE);
        int titleX = (getWidth() - titleWidth) / 2;
        int titleY = (int) (getHeight() * 0.4);

        g.drawString(GAME_TITLE, titleX, titleY);
    }
}
