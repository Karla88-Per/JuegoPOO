// main/MiniJuego2.java
package main;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.lang.Math; // Importación explícita de Math

public class MiniJuego2 extends JFrame {
    private JLabel imageLabel;
    private JLabel textLabel;
    private JPanel leftPanel;
    private JPanel rightPanel;
    private JPanel mainPanel;

    // 🔸 Recibe el panel y el inventario para devolverlos al terminar
    private Level2Panel ownerPanel;
    private java.util.List<InventorySlot> ownerInventory;

    // Imágenes
    private Image imgEjemplo;
    private Image imgCuadrado;
    private Image imgTriangulo;
    private Image imgPerimetro;

    // Estados del minijuego
    private static final int STATE_INTRO1 = 0;
    private static final int STATE_INTRO2 = 1;
    private static final int STATE_QUESTIONS = 2;
    private int currentState = STATE_INTRO1;

    // 🔸 Variables para cálculos del triángulo (usando Math)
    private double base = 20.0;
    private double altura = 12.0;
    private double cateto1 = 14.0;
    private double cateto2 = 15.0;
    private double areaTriangulo;
    private double perimetroTriangulo;

    private String introText1;
    private String introText2;
    private int charIndex = 0;
    private Timer typingTimer = null;
    private boolean waitingForClick = false;

    // Para las preguntas
    private JTextField answerField;
    private JButton nextButton;
    private JPanel infoPanel;
    private JLabel questionLabel;

    private String[] questions = {
        "¿Cuál es el área de la figura?",
        "¿Cuál es el área de la figura?",
        "¿Cuál es el perímetro de la figura?"
    };
    private String[] units = {"cm", "m", "ft"};
    private String[] correctAnswers = {"25", "7.5", "40.1"};
    private int currentQuestion = 0;
    private int score = 0;

    // 🔸 Constructor que recibe el panel y el inventario
    public MiniJuego2(Level2Panel owner, java.util.List<InventorySlot> inventory) {
        this.ownerPanel = owner;
        this.ownerInventory = inventory;

        setTitle("Minijuego de Áreas y Perímetros");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        // 🔸 Cálculos usando Math
        areaTriangulo = Math.round((base * altura) / 2.0); // Área = (b × h)/2
        perimetroTriangulo = Math.round(base + cateto1 + cateto2); // P = b + c1 + c2

        // Formatear sin decimales
        String areaStr = String.valueOf((int)areaTriangulo);
        String perimetroStr = String.valueOf((int)perimetroTriangulo);

        // 🔸 Textos con valores calculados
        introText1 = "Veamos, ahora, tendrás que sacar el área y el perímetro de las siguientes figuras dependiendo de la situación.";
        introText2 = "Yo estoy programado para hacer estos cálculos en cuestión de segundos. Por ejemplo, este triángulo tiene, de área " + 
                     areaStr + " mm y de perímetro " + perimetroStr + " mm. Pero tú no puedes hacer eso, ¿verdad? Como sea, ahora es tu turno.";

        // 🔸 Cargar imágenes desde "main.images"
        try {
            imgEjemplo = ImageIO.read(getClass().getResourceAsStream("images/Ejemplo.jpg"));
            imgCuadrado = ImageIO.read(getClass().getResourceAsStream("images/Cuadrado.jpg"));
            imgTriangulo = ImageIO.read(getClass().getResourceAsStream("images/Triangulo.jpg"));
            imgPerimetro = ImageIO.read(getClass().getResourceAsStream("images/Perimetro.jpg"));
        } catch (IOException e) {
            System.err.println("❌ Error al cargar imágenes: " + e.getMessage());
        }

        initializeMainLayout();
        startIntro1();
    }

    private void initializeMainLayout() {
        setLayout(new BorderLayout());

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel izquierdo (imagen)
        leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(350, 400));
        leftPanel.setBackground(Color.WHITE);

        // 🔸 Mostrar imagen de ejemplo directamente
        if (imgEjemplo != null) {
            Image scaled = imgEjemplo.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            imageLabel = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
        } else {
            imageLabel = new JLabel("Imagen no encontrada", SwingConstants.CENTER);
            imageLabel.setForeground(Color.RED);
        }
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        leftPanel.add(imageLabel, BorderLayout.CENTER);

        // Panel derecho (texto)
        rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(350, 400));
        rightPanel.setBackground(Color.WHITE);

        textLabel = new JLabel("", SwingConstants.CENTER);
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        textLabel.setForeground(Color.BLACK);
        textLabel.setOpaque(false);
        rightPanel.add(textLabel);
        rightPanel.add(Box.createVerticalStrut(20)); // Espacio

        // Detección de clics
        rightPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (waitingForClick) {
                    proceedIntro();
                }
            }
        });

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.EAST);
        add(mainPanel, BorderLayout.CENTER);
    }

    // === INTRODUCCIÓN PARTE 1 ===
    private void startIntro1() {
        currentState = STATE_INTRO1;
        waitingForClick = false;
        currentText = introText1;
        charIndex = 0;
        showTypingEffect();
    }

    // === INTRODUCCIÓN PARTE 2 ===
    private void startIntro2() {
        currentState = STATE_INTRO2;
        waitingForClick = false;
        currentText = introText2;
        charIndex = 0;
        showTypingEffect();
    }

    // === EFECTO DE ESCRITURA CON MENOS CORTE DE LETRAS ===
    private String currentText = "";
    private void showTypingEffect() {
        if (typingTimer != null) {
            typingTimer.stop();
        }

        typingTimer = new Timer(30, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (charIndex < currentText.length()) {
                    // 🔸 Solo texto plano → evita flicker
                    textLabel.setText(currentText.substring(0, charIndex + 1));
                    charIndex++;
                } else {
                    typingTimer.stop();
                    // ✅ Mostrar completo + "click para continuar"
                    textLabel.setText("<html><div style='text-align:center;'>" + currentText + 
                        "<br><br><i>Click para continuar</i></div></html>");
                    waitingForClick = true;
                }
            }
        });
        typingTimer.start();
    }

    // === AVANZAR ENTRE PANTALLAS ===
    private void proceedIntro() {
        waitingForClick = false;
        if (currentState == STATE_INTRO1) {
            startIntro2();
        } else if (currentState == STATE_INTRO2) {
            startQuestions();
        }
    }

    // === PANTALLA DE PREGUNTAS ===
    private void startQuestions() {
        currentState = STATE_QUESTIONS;
        currentQuestion = 0;
        score = 0;

        rightPanel.removeAll();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        // Pregunta
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        questionLabel.setForeground(Color.BLACK);
        rightPanel.add(questionLabel);
        rightPanel.add(Box.createVerticalStrut(15));

        // Panel para mostrar "El área de la figura es _ cm"
        infoPanel = new JPanel(new FlowLayout());
        infoPanel.setOpaque(false);
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(infoPanel);
        rightPanel.add(Box.createVerticalStrut(8));

        // Campo de respuesta
        answerField = new JTextField(8);
        answerField.setMaximumSize(new Dimension(110, 26));
        answerField.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(answerField);
        rightPanel.add(Box.createVerticalStrut(15));

        // Botón Siguiente
        nextButton = new JButton("Siguiente");
        nextButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextButton.setFont(new Font("Arial", Font.PLAIN, 12));
        nextButton.addActionListener(e -> checkAnswerAndProceed());
        rightPanel.add(nextButton);

        rightPanel.revalidate();
        rightPanel.repaint();

        loadQuestion();
    }

    private void loadQuestion() {
        Image img = null;
        switch (currentQuestion) {
            case 0: img = imgCuadrado; break;
            case 1: img = imgTriangulo; break;
            case 2: img = imgPerimetro; break;
        }

        if (img != null) {
            Image scaled = img.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
            imageLabel.setText("");
        } else {
            imageLabel.setText("Imagen no encontrada");
            imageLabel.setIcon(null);
        }

        // Actualizar pregunta
        questionLabel.setText(questions[currentQuestion]);

        // Actualizar panel de texto
        infoPanel.removeAll();
        String unit = units[currentQuestion];
        String text = (currentQuestion < 2) ? 
            "El área de la figura es " : 
            "El perímetro de la figura es ";

        JLabel before = new JLabel(text);
        before.setFont(new Font("Arial", Font.PLAIN, 12));
        before.setForeground(Color.BLACK);

        JLabel after = new JLabel(" " + unit);
        after.setFont(new Font("Arial", Font.PLAIN, 12));
        after.setForeground(Color.BLACK);

        infoPanel.add(before);
        infoPanel.add(answerField);
        infoPanel.add(after);
        infoPanel.revalidate();
        infoPanel.repaint();

        answerField.setText("");
    }

    private void checkAnswerAndProceed() {
        String userAnswer = answerField.getText().trim();
        if (userAnswer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar un valor", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (userAnswer.equals(correctAnswers[currentQuestion])) {
            score++;
        }

        currentQuestion++;
        if (currentQuestion < 3) {
            loadQuestion();
        } else {
            boolean won = score == 3; // Si acertó todo
            SwingUtilities.invokeLater(() -> {
                Main.startLevel2((JFrame) SwingUtilities.getWindowAncestor(this), ownerInventory, won);
                if (won) {
                    ownerPanel.showVictoryMessage(); // Mostrar mensaje si ganó
                }
            });
            dispose(); // Cerrar ventana
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniJuego2(null, null).setVisible(true)); // Constructor vacío para testing
    }
}