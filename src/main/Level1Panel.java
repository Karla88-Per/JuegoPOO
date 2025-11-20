// main/Level1Panel.java
package main;

import main.minijuego.QuizGUI;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Level1Panel extends JPanel implements KeyListener {
    public static final int DEFAULT_WIDTH = 500;
    public static final int DEFAULT_HEIGHT = 400;

    private Player player;
    private Image backgroundImage;
    private JLabel subtitle;
    private List<InventorySlot> inventory = new ArrayList<>();
    private Image inventoryBackground = null;

    // Nuevo: objeto temporal en el centro
    private GameObject tempObject;

    // Nuevo: objeto interactuable en el borde inferior derecho
    private GameObject exitObject;

    // Nuevo: control de narrativa y minijuego
    private boolean tempObjectUsed = false;
    private boolean minijuegoStarted = false;
    private boolean minijuegoCompleted = false;
    private boolean minijuegoCorrect = false;

    // Nuevo: control de narrativa
    private String[] narrativeTexts = {
        "Veo que has quedado atrapado en esta extraña mansión...",
        "Podría ayudarte a salir... pero para eso necesitas responder correctamente todas las preguntas que te haré a continuación.",
        "Parece que has respondido las preguntas correctamente...",
        "De acuerdo, te ayudaré a salir de aquí. Toma estas canicas, y desliza debajo de la puerta de abajo a la derecha, la puerta se abrirá",
        "Has fallado, lástima. Supongo que te quedarás aquí encerrado.",
        "Parece que te has equivocado..."
    };
    private int narrativeIndex = 0;
    private boolean showingNarrative = false;
    private String currentNarrativeText = "";
    private int charIndex = 0;
    private Timer typingTimer = null;

    // Nuevo: imagen de canicas
    private Image canicasImage = null;

    public Level1Panel(JLabel subtitle, List<InventorySlot> inventory) {
        this.subtitle = subtitle;
        this.inventory = inventory;
        this.setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);

        player = new Player();

        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("images/Inicio.JPG"));
            inventoryBackground = ImageIO.read(getClass().getResourceAsStream("images/Pergamino.png"));
            canicasImage = ImageIO.read(getClass().getResourceAsStream("images/Canicas.png"));
        } catch (IOException e) {
            System.err.println("⚠️ No se pudo cargar imagen del fondo: images/Inicio.JPG o Canicas.png");
            e.printStackTrace();
        }

        // Crear objeto temporal en el centro (un poco a la izquierda y abajo)
        int objSize = 50;
        int centerX = getWidth() / 2 - objSize / 2 - 50;
        int centerY = getHeight() / 2 - objSize / 2 + 160;

        tempObject = new GameObject(centerX, centerY, objSize, objSize, "Objeto temporal", GameObject.ObjectType.REGULAR);

        // Crear objeto interactuable en el borde inferior derecho
        int exitSize = 50;
        int exitX = getWidth() - exitSize - 10;
        int exitY = getHeight() - exitSize - 10;

        exitObject = new GameObject(exitX, exitY, exitSize, exitSize, "Salida", GameObject.ObjectType.LEVEL_GATEWAY);

        // Crear inventario si está vacío
        if (this.inventory.isEmpty()) {
            createInventory();
        }

        // Actualizar posiciones del inventario
        updateInventoryPositions();

        // Detectar clic para continuar narrativa o cerrar texto
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (showingNarrative) {
                    if (charIndex < currentNarrativeText.length()) {
                        charIndex = currentNarrativeText.length();
                        subtitle.setText(currentNarrativeText);
                        if (typingTimer != null) typingTimer.stop();
                    } else {
                        nextNarrativeText();
                    }
                }
            }
        });

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                player.onPanelResized(getWidth(), getHeight());

                // Recalcular posición del objeto temporal al redimensionar
                int objSize = 50;
                int centerX = getWidth() / 2 - objSize / 2 - 50;
                int centerY = getHeight() / 2 - objSize / 2 + 160;

                // Recalcular posición del objeto de salida al redimensionar
                int exitSize = 50;
                int exitX = getWidth() - exitSize - 10;
                int exitY = getHeight() - exitSize - 10;

                updateInventoryPositions();
            }
        });

        Timer timer = new Timer(16, e -> repaint());
        timer.start();
    }

    private void createInventory() {
        int slotSize = 30;
        int spacing = 5;
        int totalWidth = (slotSize + spacing) * 6 - spacing;
        int xStart = 30;
        int yStart = 30;

        inventory.clear();

        for (int i = 0; i < 6; i++) {
            int x = xStart + i * (slotSize + spacing);
            int y = yStart;

            InventorySlot.ShapeType shape = InventorySlot.ShapeType.values()[i % 3];
            inventory.add(new InventorySlot(x, y, slotSize, shape));
        }
    }

    private void updateInventoryPositions() {
        int slotSize = 30;
        int spacing = 5;
        int totalWidth = (slotSize + spacing) * 6 - spacing;
        int xStart = 30;
        int yStart = 30;

        for (int i = 0; i < inventory.size(); i++) {
            int x = xStart + i * (slotSize + spacing);
            int y = yStart;
            inventory.get(i).setPosition(x, y, slotSize); // ❌ setPosition no existe
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        Image playerImg = player.getCurrentImage();
        int size = player.getCurrentSize();
        if (playerImg != null) {
            g.drawImage(playerImg, player.getX(), player.getY(), size, size, this);
        } else {
            g.setColor(Color.BLUE);
            g.fillRect(player.getX(), player.getY(), size, size);
        }

        // Dibujar fondo del inventario (pergamino) detrás de los espacios
        if (inventoryBackground != null) {
            int totalWidth = (30 + 5) * 6 - 5;
            int bgWidth = totalWidth + 40;
            int bgHeight = 80;
            int bgX = 10;
            int bgY = 10;

            g.drawImage(inventoryBackground, bgX, bgY, bgWidth, bgHeight, this);
        }

        for (InventorySlot slot : inventory) {
            slot.draw(g);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (showingNarrative) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_W: player.moveUp(); break;
            case KeyEvent.VK_S: player.moveDown(); break;
            case KeyEvent.VK_A: player.moveLeft(); break;
            case KeyEvent.VK_D: player.moveRight(); break;
            case KeyEvent.VK_E:
                interactWithNearbyObject();
                break;
        }
    }

    // Método para interactuar con el objeto más cercano
    private void interactWithNearbyObject() {
        if (showingNarrative) return;

        int playerSize = player.getCurrentSize();
        int playerX = player.getX();
        int playerY = player.getY();

        GameObject nearest = null;
        double minDistance = Double.MAX_VALUE;

        // Buscar objeto temporal
        if (tempObject.isNear(playerX, playerY, playerSize)) {
            int centerX = tempObject.x + tempObject.w / 2;
            int centerY = tempObject.y + tempObject.h / 2;
            int playerCenterX = playerX + playerSize / 2;
            int playerCenterY = playerY + playerSize / 2;

            int dx = centerX - playerCenterX;
            int dy = centerY - playerCenterY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < minDistance) {
                minDistance = distance;
                nearest = tempObject;
            }
        }

        // Buscar objeto de salida
        if (exitObject.isNear(playerX, playerY, playerSize)) {
            int centerX = exitObject.x + exitObject.w / 2;
            int centerY = exitObject.y + exitObject.h / 2;
            int playerCenterX = playerX + playerSize / 2;
            int playerCenterY = playerY + playerSize / 2;

            int dx = centerX - playerCenterX;
            int dy = centerY - playerCenterY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < minDistance) {
                minDistance = distance;
                nearest = exitObject;
            }
        }

        if (nearest != null) {
            if (nearest.type == GameObject.ObjectType.REGULAR) {
                // Solo interactuar si no ha sido usado o si falló antes
                if (!tempObjectUsed || (tempObjectUsed && !minijuegoCorrect)) {
                    startNarrative();
                }
            }
            else if (nearest.type == GameObject.ObjectType.LEVEL_GATEWAY) {
                // Interactuar con objeto de salida
                if (minijuegoCorrect) {
                    // Abrir salida → ir a Level2Panel
                    Main.startLoadingScreen((JFrame) SwingUtilities.getWindowAncestor(this));
                    SwingUtilities.invokeLater(() -> {
                        Main.startLevel2((JFrame) SwingUtilities.getWindowAncestor(this), inventory, false); // No ganó aún
                    });
                } else {
                    // No se ha ganado → mostrar mensaje
                    subtitle.setText("Esta salida no se abrirá");
                }
            }
        }
    }

    // Nuevo: iniciar narrativa
    private void startNarrative() {
        showingNarrative = true;
        narrativeIndex = 0;
        showCurrentNarrativeText();
    }

    // Mostrar texto actual con animación
    private void showCurrentNarrativeText() {
        if (narrativeIndex >= narrativeTexts.length) {
            showingNarrative = false;
            if (narrativeIndex == 4) { // Si falló
                // No hacer nada, se puede volver a interactuar
            } else if (narrativeIndex == 3) { // Si acertó
                tempObjectUsed = true; // Bloquear interacción
                // Añadir imagen de canicas al inventario
                addToInventory(canicasImage);
            }
            return;
        }

        currentNarrativeText = narrativeTexts[narrativeIndex];
        charIndex = 0;

        if (typingTimer != null) typingTimer.stop();

        typingTimer = new Timer(60, e -> {
            if (charIndex < currentNarrativeText.length()) {
                subtitle.setText(currentNarrativeText.substring(0, charIndex + 1));
                charIndex++;
            } else {
                typingTimer.stop();
            }
        });
        typingTimer.start();
    }

    // Avanzar a siguiente texto
    private void nextNarrativeText() {
        if (narrativeIndex == 0) {
            narrativeIndex = 1;
            showCurrentNarrativeText();
        } else if (narrativeIndex == 1) {
            openMinijuego();
        } else if (narrativeIndex == 2) {
            narrativeIndex = 3;
            showCurrentNarrativeText();
        } else if (narrativeIndex == 3) {
            showingNarrative = false;
            tempObjectUsed = true;
            addToInventory(canicasImage);
        } else if (narrativeIndex == 4) {
            showingNarrative = false;
            // No bloquear, se puede volver a intentar
        } else if (narrativeIndex == 5) {
            showingNarrative = false;
            // No bloquear, se puede volver a intentar
        }
    }

    // Método para añadir imagen al primer espacio libre del inventario
    private void addToInventory(Image img) {
        for (InventorySlot slot : inventory) {
            if (!slot.hasItem()) {
                slot.setItemImage(img);
                break;
            }
        }
    }

    // Abrir minijuego
    private void openMinijuego() {
        minijuegoStarted = true;
        QuizGUI quiz = new QuizGUI();
        quiz.setVisible(true);

        quiz.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                minijuegoCompleted = true;
                minijuegoCorrect = quiz.isCorrect();
                if (minijuegoCorrect) {
                    narrativeIndex = 2;
                } else {
                    narrativeIndex = 5;
                }
                showCurrentNarrativeText();
            }
        });
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}