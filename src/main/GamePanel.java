// main/GamePanel.java
package main;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements KeyListener {
    public static final int DEFAULT_WIDTH = 500;
    public static final int DEFAULT_HEIGHT = 400;

    private Player player;
    private Image backgroundImage;
    private JLabel subtitle;
    private List<GameObject> objects = new ArrayList<>();
    private List<InventorySlot> inventory = new ArrayList<>();
    private Image inventoryBackground = null;

    // 🔸 Imágenes de los objetos
    private Image codigoImage = null;
    private Image libroImage = null;
    private Image llaveImage = null;

    // 🔸 Control de interacción con objeto 3 y 5
    private boolean hasInteractedWithObj3 = false;
    private boolean cartaShown = false;
    private Image cartaImage = null;

    public GamePanel(JLabel subtitle) {
        this.subtitle = subtitle;
        this.setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);

        player = new Player();

        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("images/Inicio.JPG"));
            inventoryBackground = ImageIO.read(getClass().getResourceAsStream("images/Pergamino.png"));
            cartaImage = ImageIO.read(getClass().getResourceAsStream("images/Carta_1.png"));

            // 🔸 Cargar imágenes de los objetos
            codigoImage = ImageIO.read(getClass().getResourceAsStream("images/Codigo.png"));
            libroImage = ImageIO.read(getClass().getResourceAsStream("images/Libro.png"));
            llaveImage = ImageIO.read(getClass().getResourceAsStream("images/Llave.png"));
        } catch (IOException e) {
            System.err.println("⚠️ No se pudo cargar imagen del fondo del inventario: images/Pergamino.png, Carta_1.png o imágenes de objetos");
            e.printStackTrace();
        }

        createInteractiveObjects();
        createInventory();

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (cartaShown) {
                    cartaShown = false;
                    repaint();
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

    private void createInventory() {
        int slotSize = 35;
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

    private void createInteractiveObjects() {
        int w = getWidth();
        int h = getHeight();

        int objSize = Math.max(40, Math.min(80, w / 10));

        int obj1X = (int) (w * 0.18) - objSize / 2;
        int obj1Y = (int) (h * 0.78) - objSize / 2;

        int obj2X = (int) (w * 0.80) - objSize / 2;
        int obj2Y = (int) (h * 0.70) - objSize / 2;

        int obj3X = (int) (w * 0.80) - objSize / 2;
        int obj3Y = (int) (h * 0.55) - objSize / 2;

        int obj4X = 10;
        int obj4Y = h - objSize - 10;

        int obj5X = obj1X + 100;
        int obj5Y = obj1Y;

        obj1X = Math.max(0, Math.min(w - objSize, obj1X));
        obj1Y = Math.max(0, Math.min(h - objSize, obj1Y));
        obj2X = Math.max(0, Math.min(w - objSize, obj2X));
        obj2Y = Math.max(0, Math.min(h - objSize, obj2Y));
        obj3X = Math.max(0, Math.min(w - objSize, obj3X));
        obj3Y = Math.max(0, Math.min(h - objSize, obj3Y));
        obj4X = Math.max(0, Math.min(w - objSize, obj4X));
        obj4Y = Math.max(0, Math.min(h - objSize, obj4Y));
        obj5X = Math.max(0, Math.min(w - objSize, obj5X));
        obj5Y = Math.max(0, Math.min(h - objSize, obj5Y));

        objects.clear();
        objects.add(new GameObject(obj1X, obj1Y, objSize, objSize, "Un pergamino antiguo con símbolos mágicos", GameObject.ObjectType.REGULAR));
        objects.add(new GameObject(obj2X, obj2Y, objSize, objSize, "¡Genial! Has encontrado el cofre. El código es 162837", GameObject.ObjectType.REGULAR));
        objects.add(new GameObject(obj3X, obj3Y, objSize, objSize, "Has descubierto una llave dorada brillante", GameObject.ObjectType.REGULAR));
        objects.add(new GameObject(obj4X, obj4Y, objSize, objSize, "Portal al siguiente nivel", GameObject.ObjectType.LEVEL_GATEWAY));
        objects.add(new GameObject(obj5X, obj5Y, objSize, objSize, "Carta misteriosa", GameObject.ObjectType.CARTA_GATEWAY));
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

        for (GameObject obj : objects) {
            obj.draw(g);
        }

        Image playerImg = player.getCurrentImage();
        int size = player.getCurrentSize();
        if (playerImg != null) {
            g.drawImage(playerImg, player.getX(), player.getY(), size, size, this);
        } else {
            g.setColor(Color.BLUE);
            g.fillRect(player.getX(), player.getY(), size, size);
        }

        // 🔸 Dibujar fondo del inventario (pergamino) detrás de los espacios
        if (inventoryBackground != null) {
            int totalWidth = (35 + 5) * 6 - 5;
            int bgWidth = totalWidth + 40;
            int bgHeight = 80;
            int bgX = 10;
            int bgY = 10;

            g.drawImage(inventoryBackground, bgX, bgY, bgWidth, bgHeight, this);
        }

        for (InventorySlot slot : inventory) {
            slot.draw(g);
        }

        if (cartaShown && cartaImage != null) {
            int cartaWidth = (int) (getWidth() * 0.7);
            int cartaHeight = (int) (getHeight() * 1.3);
            int cartaX = (getWidth() - cartaWidth) / 2;
            int cartaY = (getHeight() - cartaHeight) / 2;

            g.drawImage(cartaImage, cartaX, cartaY, cartaWidth, cartaHeight, this);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (cartaShown) return;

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

    // 🔸 Método para interactuar con el objeto más cercano
    private void interactWithNearbyObject() {
        if (cartaShown) return;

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
            if (nearest.type == GameObject.ObjectType.REGULAR) {
                // 🔸 Solo interactuar si no ha sido usado antes
                if (!nearest.used) {
                    nearest.used = true; // Marcar como usado

                    if (nearest == objects.get(0)) { // Objeto 1
                        subtitle.setText(nearest.message);
                        addToInventory(codigoImage);
                    } else if (nearest == objects.get(1)) { // Objeto 2
                        subtitle.setText(nearest.message);
                        addToInventory(libroImage);
                    } else if (nearest == objects.get(2)) { // Objeto 3
                        subtitle.setText(nearest.message);
                        addToInventory(llaveImage);
                        hasInteractedWithObj3 = true; // Marcar para portal
                    }
                }
            }
            else if (nearest.type == GameObject.ObjectType.LEVEL_GATEWAY) {
                if (hasInteractedWithObj3) {
                    // 🔸 Quitar llave del inventario antes de cambiar de nivel
                    removeFromInventory(llaveImage);
                    Main.startLoadingScreen((JFrame) SwingUtilities.getWindowAncestor(this)); // 🔸 Pasa inventario
                } else {
                    subtitle.setText("Necesitas una llave para abrir el portal.");
                }
            }
            else if (nearest.type == GameObject.ObjectType.CARTA_GATEWAY) {
                // 🔸 Solo si no ha sido usado antes
                if (!nearest.used) {
                    nearest.used = true; // Marcar como usado
                    cartaShown = true;
                    repaint();
                }
            }
        }
    }

    // 🔸 Método para añadir imagen al primer espacio libre del inventario
    private void addToInventory(Image img) {
        for (InventorySlot slot : inventory) {
            if (!slot.hasItem()) {
                slot.setItemImage(img);
                break; // Solo añadir en el primer espacio libre
            }
        }
    }

    // 🔸 Método para quitar una imagen específica del inventario
    private void removeFromInventory(Image img) {
        for (InventorySlot slot : inventory) {
            if (slot.hasItem() && slot.getItemImage() == img) {
                slot.setItemImage(null); // Quitar imagen
                break;
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}