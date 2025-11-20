// main/minijuego/QuizGUI.java
package main.minijuego;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizGUI extends JFrame {
    private List<Pregunta> preguntas;
    private int indicePregunta = 0;
    private int puntaje = 0;
    private JLabel lblPregunta;
    private JRadioButton[] opciones;
    private ButtonGroup grupoOpciones;
    private JButton btnSiguiente;

    // 🔸 Panel con imagen de fondo
    private Image backgroundImage;

    public QuizGUI() {
        setTitle("Minijuego Preguntas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        // 🔸 Cargar imagen de fondo desde src/main/resources/imagenes/
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/imagenes/fondominijuego1.png"));
            if (icon.getImage() == null) {
                System.err.println("⚠️ No se pudo cargar la imagen de fondo: /imagenes/fondominijuego1.png");
                System.err.println("Cargando fallback negro...");
            } else {
                backgroundImage = icon.getImage();
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error al cargar imagen: " + e.getMessage());
        }

        // 🔸 Panel principal con fondo de imagen
        JPanel panelPrincipal = new ImagePanel(backgroundImage);
        panelPrincipal.setLayout(new BorderLayout(20, 20));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Color colorTexto = Color.WHITE;
        Color colorBoton = new Color(85, 170, 255);
        Color colorSeleccion = new Color(114, 96, 33);
        Font fuentePregunta = new Font("SansSerif", Font.BOLD, 18);
        Font fuenteOpcion = new Font("SansSerif", Font.PLAIN, 16);
        Font fuenteBoton = new Font("SansSerif", Font.BOLD, 16);

        preguntas = generarPreguntas();

        // 🔸 Pregunta
        lblPregunta = new JLabel("Pregunta", SwingConstants.CENTER);
        lblPregunta.setForeground(colorTexto);
        lblPregunta.setFont(fuentePregunta);
        lblPregunta.setOpaque(false);
        lblPregunta.setVerticalAlignment(SwingConstants.TOP);
        panelPrincipal.add(lblPregunta, BorderLayout.NORTH);

        // 🔸 Opciones
        JPanel panelOpciones = new JPanel(new GridLayout(4, 1, 10, 10));
        panelOpciones.setOpaque(false); // 🔸 Transparente para ver la imagen
        grupoOpciones = new ButtonGroup();
        opciones = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            opciones[i] = new JRadioButton();
            opciones[i].setForeground(colorTexto);
            opciones[i].setOpaque(false); // 🔸 Transparente
            opciones[i].setContentAreaFilled(false);
            opciones[i].setFocusPainted(false);
            opciones[i].setFont(fuenteOpcion);

            // Solo cambiar fondo al seleccionar, no al pasar el mouse
            int idx = i;
            opciones[i].addItemListener(e -> {
                if (opciones[idx].isSelected()) {
                    opciones[idx].setOpaque(true);
                    opciones[idx].setBackground(colorSeleccion);
                } else {
                    opciones[idx].setOpaque(false);
                }
            });

            grupoOpciones.add(opciones[i]);
            panelOpciones.add(opciones[i]);
        }
        panelPrincipal.add(panelOpciones, BorderLayout.CENTER);

        // 🔸 Botón
        btnSiguiente = new JButton("Siguiente →");
        btnSiguiente.setBackground(colorBoton);
        btnSiguiente.setForeground(Color.WHITE);
        btnSiguiente.setFont(fuenteBoton);
        btnSiguiente.setFocusPainted(false);
        btnSiguiente.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnSiguiente.addActionListener(this::accionSiguiente);

        JPanel panelBoton = new JPanel();
        panelBoton.setOpaque(false); // 🔸 Transparente
        panelBoton.add(btnSiguiente);
        panelPrincipal.add(panelBoton, BorderLayout.SOUTH);

        add(panelPrincipal);
        mostrarPregunta();
    }

    private void accionSiguiente(ActionEvent e) {
        int seleccion = -1;
        for (int i = 0; i < 4; i++) {
            if (opciones[i].isSelected()) {
                seleccion = i;
                break;
            }
        }
        if (seleccion == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una respuesta", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (preguntas.get(indicePregunta).getIndiceCorrecto() == seleccion)
            puntaje++;

        indicePregunta++;
        if (indicePregunta < preguntas.size())
            mostrarPregunta();
        else
            terminarJuego();
    }

    private void mostrarPregunta() {
        grupoOpciones.clearSelection();
        Pregunta p = preguntas.get(indicePregunta);
        lblPregunta.setText("<html><div style='text-align:center;'>" + p.getTexto() + "</div></html>");
        for (int i = 0; i < 4; i++) {
            opciones[i].setText(p.getOpciones()[i]);
            opciones[i].setSelected(false);
            opciones[i].setOpaque(false); // reset
        }
    }

    private void terminarJuego() {
        JOptionPane.showMessageDialog(this, "Puntaje: " + puntaje + "/5", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        // System.exit(0); ← QUITADO
        this.dispose(); // Cerrar ventana sin salir del programa
    }

    private List<Pregunta> generarPreguntas() {
        List<Pregunta> l = new ArrayList<>();

        // 🔸 Pregunta 1
        String[] ops1 = {"Una estructura que almacena datos de forma secuencial",
                         "Un molde o plantilla a partir del cual se crean objetos",
                         "Un tipo especial de variable que cambia dinámicamente",
                         "Un método que se ejecuta automáticamente"};
        Collections.shuffle(java.util.Arrays.asList(ops1)); // 🔸 Mezclar opciones
        int correct1 = java.util.Arrays.asList(ops1).indexOf("Un molde o plantilla a partir del cual se crean objetos");
        l.add(new Pregunta("¿Qué es una clase en POO?", ops1, correct1));

        // 🔸 Pregunta 2
        String[] ops2 = {"Una función que se invoca dentro de otra clase",
                         "Un archivo que guarda datos permanentes",
                         "Una instancia concreta de una clase",
                         "Un método que inicializa variables internas"};
        Collections.shuffle(java.util.Arrays.asList(ops2)); // 🔸 Mezclar opciones
        int correct2 = java.util.Arrays.asList(ops2).indexOf("Una instancia concreta de una clase");
        l.add(new Pregunta("¿Qué es un objeto?", ops2, correct2));

        // 🔸 Pregunta 3
        String[] ops3 = {"Encapsulación",
                         "Polimorfismo",
                         "Herencia",
                         "Recursividad"};
        Collections.shuffle(java.util.Arrays.asList(ops3)); // 🔸 Mezclar opciones
        int correct3 = java.util.Arrays.asList(ops3).indexOf("Recursividad");
        l.add(new Pregunta("¿Cuál de los siguientes NO es un principio de POO?", ops3, correct3));

        // 🔸 Pregunta 4
        String[] ops4 = {"Crear múltiples métodos con el mismo nombre",
                         "Ocultar los datos internos y controlar el acceso a ellos",
                         "Dividir un programa en módulos pequeños",
                         "Convertir una clase en abstracta"};
        Collections.shuffle(java.util.Arrays.asList(ops4)); // 🔸 Mezclar opciones
        int correct4 = java.util.Arrays.asList(ops4).indexOf("Ocultar los datos internos y controlar el acceso a ellos");
        l.add(new Pregunta("¿Qué es el encapsulamiento?", ops4, correct4));

        // 🔸 Pregunta 5
        String[] ops5 = {"La capacidad de heredar atributos de una clase padre",
                         "La capacidad de que un objeto cambie de tipo durante la ejecución",
                         "La capacidad de definir varios métodos con el mismo nombre pero diferente comportamiento",
                         "La forma de proteger atributos usando private"};
        Collections.shuffle(java.util.Arrays.asList(ops5)); // 🔸 Mezclar opciones
        int correct5 = java.util.Arrays.asList(ops5).indexOf("La capacidad de definir varios métodos con el mismo nombre pero diferente comportamiento");
        l.add(new Pregunta("¿Qué es el polimorfismo en POO?", ops5, correct5));

        return l;
    }

    // 🔸 Nuevo: método para saber si se ganó
    public boolean isCorrect() {
        return puntaje == preguntas.size(); // Verdadero si acertó todas
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuizGUI().setVisible(true));
    }

    // 🔸 Clase interna para panel con imagen de fondo
    class ImagePanel extends JPanel {
        private Image backgroundImage;

        public ImagePanel(Image img) {
            this.backgroundImage = img;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                // 🔸 Fallback: fondo negro
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}
