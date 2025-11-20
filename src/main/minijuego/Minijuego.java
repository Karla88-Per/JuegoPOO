// Minijuego.java
package main.minijuego;

import javax.swing.SwingUtilities;

public class Minijuego {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QuizGUI gui = new QuizGUI();
            gui.setVisible(true);
        });
    }
}
