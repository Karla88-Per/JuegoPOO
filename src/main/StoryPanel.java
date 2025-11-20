package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StoryPanel extends JPanel {
    // === TEXTOS PERSONALIZABLES ===
    private static final String TEXT_1 = "No sé como terminé aquí, estaba muy confundido, con un ligero dolor en la cabeza";
    private static final String TEXT_2 = "Tengo que encontrar la manera de salir de este lugar. Parece ser una casa, buscaré la puerta principal";
    private static final String CONTINUE_PROMPT = "Click para continuar";

    // === ESTILO ===
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color BACKGROUND_COLOR = Color.BLACK;
    private static final Font MAIN_FONT = new Font("Serif", Font.PLAIN, 20);
    private static final Font PROMPT_FONT = new Font("SansSerif", Font.BOLD, 18);

    // === MÁRGENES (responsive) ===
    private static final double HORIZONTAL_MARGIN_RATIO = 0.08; // 8% del ancho como margen izq/der
    private static final int VERTICAL_SPACING = 80; // espacio entre textos

    // === ANIMACIÓN ===
    private static final int CHAR_DELAY_MS = 5; // velocidad de escritura

    private JFrame frame;
    private String currentText = "";
    private String fullText = TEXT_1;
    private boolean promptVisible = false;
    private boolean secondTextActive = false;
    private int charIndex = 0;
    private Timer typingTimer;
    private FontMetrics mainFontMetrics;
    private FontMetrics promptFontMetrics;

    public StoryPanel(JFrame frame) {
        this.frame = frame;
        setBackground(BACKGROUND_COLOR);
        setOpaque(true);

        // Escuchar clics en toda la pantalla
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (promptVisible) {
                    if (!secondTextActive) {
                        // Pasar al segundo texto
                        secondTextActive = true;
                        fullText = TEXT_2;
                        currentText = "";
                        charIndex = 0;
                        promptVisible = false;
                        startTyping();
                    } else {
                        // Ir al juego
                        Main.startGame(frame);
                    }
                }
            }
        });

        setFocusable(true);
        requestFocusInWindow();

        // Iniciar animación del primer texto
        startTyping();
    }

    private void startTyping() {
        if (typingTimer != null) typingTimer.stop();

        charIndex = 0;
        currentText = "";
        promptVisible = false;

        // Usar una fuente temporal para medir
        Graphics2D g2 = (Graphics2D) getGraphics();
        if (g2 != null) {
            g2.setFont(MAIN_FONT);
            mainFontMetrics = g2.getFontMetrics();
            g2.setFont(PROMPT_FONT);
            promptFontMetrics = g2.getFontMetrics();
            g2.dispose();
        }

        typingTimer = new Timer(CHAR_DELAY_MS, e -> {
            if (charIndex < fullText.length()) {
                currentText = fullText.substring(0, charIndex + 1);
                charIndex++;
                repaint();
            } else {
                typingTimer.stop();
                promptVisible = true;
                repaint();
            }
        });
        typingTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(MAIN_FONT);
        g.setColor(TEXT_COLOR);

        int width = getWidth();
        int height = getHeight();

        // Calcular márgenes
        int margin = (int) (width * HORIZONTAL_MARGIN_RATIO);
        int textAreaWidth = width - 2 * margin;

        // Asegurar métricas
        if (mainFontMetrics == null) {
            mainFontMetrics = g.getFontMetrics(MAIN_FONT);
        }
        if (promptFontMetrics == null) {
            promptFontMetrics = g.getFontMetrics(PROMPT_FONT);
        }

        // Ajustar texto con saltos de línea si es necesario (básico)
        drawWrappedText(g, currentText, margin, height / 2 - 30, textAreaWidth, mainFontMetrics);

        // Dibujar "Click para continuar" si está listo
        if (promptVisible) {
            g.setFont(PROMPT_FONT);
            String prompt = CONTINUE_PROMPT;
            int promptWidth = promptFontMetrics.stringWidth(prompt);
            int promptX = (width - promptWidth) / 2;
            int promptY = height / 2 + VERTICAL_SPACING;

            g.drawString(prompt, promptX, promptY);
        }
    }

    // Dibuja texto envuelto manualmente (sin usar JTextArea)
    private void drawWrappedText(Graphics g, String text, int x, int y, int maxWidth, FontMetrics fm) {
        if (text.isEmpty()) return;

        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineHeight = fm.getHeight();

        for (String word : words) {
            String testLine = line.length() == 0 ? word : line + " " + word;
            int testWidth = fm.stringWidth(testLine);

            if (testWidth > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, y);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(testLine);
            }
        }

        if (line.length() > 0) {
            g.drawString(line.toString(), x, y);
        }
    }
}
