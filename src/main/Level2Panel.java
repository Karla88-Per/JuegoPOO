// main/Level2Panel.java
package main;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Level2Panel extends JPanel implements KeyListener {
    public static final int DEFAULT_WIDTH = 500;
    public static final int DEFAULT_HEIGHT = 400;

    private Player player;
    private Image backgroundImage;
    private JLabel subtitle;
    private List<InventorySlot> inventory = new ArrayList<>();
    private Image inventoryBackground = null;

    // Objetos interactivos
    private List<GameObject> objects = new ArrayList<>();
    private GameObject obj6; // Minijuego 2
    private GameObject obj7; // Regresar a Level1
    private GameObject obj8; // Nuevo: regresar a Level1 (inventado)

    // Estados
    private boolean miniGame2Won = false; // Recibido del nivel anterior
    private boolean obj6Used = false; // Para controlar si ya fue usado

    // 🔸 Variables para mostrar mensajes al ganar minijuego
    private boolean showMessage = false;
    private String[] messages = {
        "Muy bien. Te lo has ganado, aquí está la siguiente pista...",
        "En la sala principal, hay una puerta en la parte inferior izquierda que necesita un código... 4501"
    };
    private int currentMessageIndex = 0;
    private String currentMessage = "";
    private int charIndex = 0;
    private Timer typingTimer = null;

    public Level2Panel(JLabel subtitle, List<InventorySlot> inventory, boolean miniGame2Won) { // Recibe estado de victoria
        this.subtitle = subtitle;
        this.inventory = inventory;
        this.miniGame2Won = miniGame2Won;
        this.setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);

        player = new Player();

        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("images/Cuarto_2.jpeg"));
            inventoryBackground = ImageIO.read(getClass().getResourceAsStream("images/Pergamino.png"));
        } catch (IOException e) {
            System.err.println("⚠️ No se pudo cargar imagen del fondo: images/Cuarto_2");
            e.printStackTrace();
        }

        createInteractiveObjects();
        createInventory();

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (showingMessage) {
                    if (charIndex < currentMessage.length()) {
                        // Terminar texto instantáneamente
                        charIndex = currentMessage.length();
                        subtitle.setText(currentMessage);
                        if (typingTimer != null) typingTimer.stop();
                    } else {
                        // Avanzar a siguiente mensaje
                        nextMessage();
                    }
                }
            }
        });

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                player.onPanelResized(getWidth(), getHeight());
                createInteractiveObjects();
                createInventory();
            }
        });

        Timer timer = new Timer(16, e -> repaint());
        timer.start();
    }

    private void createInteractiveObjects() {
        int w = getWidth();
        int h = getHeight();

        int objSize = Math.max(40, Math.min(80, w / 10));

        // Objeto 6: Minijuego 2 (ya usado si ganó)
        int obj6X = (int) (w * 0.18) - objSize / 2;
        int obj6Y = (int) (h * 0.78) - objSize / 2;

        // Objeto 7: Regresar a Level1
        int obj7X = 10;
        int obj7Y = h - objSize - 10;

        // 🔸 Nuevo: Objeto 8 (Regresar a Level1)
        int obj8X = 100;
        int obj8Y = h - objSize - 10;

        obj6X = Math.max(0, Math.min(w - objSize, obj6X));
        obj6Y = Math.max(0, Math.min(h - objSize, obj6Y));
        obj7X = Math.max(0, Math.min(w - objSize, obj7X));
        obj7Y = Math.max(0, Math.min(h - objSize, obj7Y));
        obj8X = Math.max(0, Math.min(w - objSize, obj8X));
        obj8Y = Math.max(0, Math.min(h - objSize, obj8Y));

        objects.clear();
        objects.add(new GameObject(obj6X, obj6Y, objSize, objSize, "Minijuego 2", GameObject.ObjectType.MINIGAME_GATEWAY));
        objects.add(new GameObject(obj7X, obj7Y, objSize, objSize, "Regresar a Sala Principal", GameObject.ObjectType.RETURN_GATEWAY));
        objects.add(new GameObject(obj8X, obj8Y, objSize, objSize, "Regresar a Sala Principal", GameObject.ObjectType.RETURN_GATEWAY)); // Nuevo
    }

    private void createInventory() {
        int slotSize = 30;
        int spacing = 5;
        int totalWidth = (slotSize + spacing) * 6 - spacing;
        int xStart = 30; // ← pegado a la izquierda
        int yStart = 30; // ← pegado arriba

        inventory.clear();

        for (int i = 0; i < 6; i++) {
            int x = xStart + i * (slotSize + spacing);
            int y = yStart;

            InventorySlot.ShapeType shape = InventorySlot.ShapeType.values()[i % 3];
            inventory.add(new InventorySlot(x, y, slotSize, shape));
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
            int bgX = 10; // ← pegado a la izquierda
            int bgY = 10; // ← pegado arriba

            g.drawImage(inventoryBackground, bgX, bgY, bgWidth, bgHeight, this);
        }

        for (InventorySlot slot : inventory) {
            slot.draw(g);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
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
        int playerSize = player.getCurrentSize();
        int playerX = player.getX();
        int playerY = player.getY();

        GameObject nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (GameObject obj : objects) {
            if (obj.isNear(playerX, playerY, playerSize)) {
                int centerX = obj.x + obj.w / 2;
                int centerY = obj.y + obj.h / 2;
                int playerCenterX = playerX + playerSize / 2;
                int playerCenterY = playerY + playerSize / 2;

                int dx = centerX - playerCenterX;
                int dy = centerY - playerCenterY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = obj;
                }
            }
        }

        if (nearest != null) {
            if (nearest.type == GameObject.ObjectType.MINIGAME_GATEWAY) {
                // Solo si no ha sido usado o si perdió el minijuego
                if (!obj6Used || !miniGame2Won) {
                    obj6Used = true; // Marcar como usado
                    // Abrir minijuego
                    SwingUtilities.invokeLater(() -> {
                        MiniJuego2 miniGame = new MiniJuego2(this, inventory); // Pasa el panel y el inventario
                        miniGame.setVisible(true);
                    });
                } else {
                    subtitle.setText("Ya completaste este minijuego.");
                }
            }
            else if (nearest.type == GameObject.ObjectType.RETURN_GATEWAY) {
                // Regresar a Level1
                Main.startLoadingScreen((JFrame) SwingUtilities.getWindowAncestor(this), inventory);
                SwingUtilities.invokeLater(() -> {
                    Main.startLevel1((JFrame) SwingUtilities.getWindowAncestor(this), inventory);
                });
            }
        }
    }

    // 🔸 Método para mostrar mensaje al ganar minijuego
    public void showVictoryMessage() {
        if (miniGame2Won) {
            showingMessage = true;
            currentMessageIndex = 0;
            showMessagePart();
        }
    }

    private void showMessagePart() {
        if (currentMessageIndex >= messages.length) {
            showingMessage = false;
            return;
        }

        currentMessage = messages[currentMessageIndex];
        charIndex = 0;

        if (typingTimer != null) typingTimer.stop();

        typingTimer = new Timer(60, e -> {
            if (charIndex < currentMessage.length()) {
                subtitle.setText(currentMessage.substring(0, charIndex + 1));
                charIndex++;
            } else {
                typingTimer.stop();
            }
        });
        typingTimer.start();
    }

    private void nextMessage() {
        currentMessageIndex++;
        if (currentMessageIndex < messages.length) {
            showMessagePart();
        } else {
            showingMessage = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}