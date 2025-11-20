// InventorySlot.java
package main;

import java.awt.*;

public class InventorySlot {
    public enum ShapeType {
        CIRCLE, SQUARE, TRIANGLE
    }

    private int x, y, size;
    private ShapeType shape;
    private Image itemImage = null; // imagen guardada en el espacio

    public InventorySlot(int x, int y, int size, ShapeType shape) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.shape = shape;
    }

    public void setItemImage(Image img) {
        this.itemImage = img;
    }

    public Image getItemImage() {
        return itemImage;
    }

    public boolean hasItem() {
        return itemImage != null;
    }

    public void setPosition(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    public void draw(Graphics g) {
        // Color 
        g.setColor(new Color(139, 69, 19));
        switch (shape) {
            case CIRCLE:
                g.fillOval(x, y, size, size);
                break;
            case SQUARE:
                g.fillRect(x, y, size, size);
                break;
            case TRIANGLE:
                int[] xPoints = {x + size / 2, x, x + size};
                int[] yPoints = {y, y + size, y + size};
                g.fillPolygon(xPoints, yPoints, 3);
                break;
        }

        // Dibujar borde
        g.setColor(Color.GRAY);
        switch (shape) {
            case CIRCLE:
                g.drawOval(x, y, size, size);
                break;
            case SQUARE:
                g.drawRect(x, y, size, size);
                break;
            case TRIANGLE:
                int[] xPoints = {x + size / 2, x, x + size};
                int[] yPoints = {y, y + size, y + size};
                g.drawPolygon(xPoints, yPoints, 3);
                break;
        }

        // 🔸 Dibujar imagen si existe
        if (itemImage != null) {
            int padding = 5; // Margen interno
            int imgSize = size - 2 * padding;
            int imgX = x + padding;
            int imgY = y + padding;
            g.drawImage(itemImage, imgX, imgY, imgSize, imgSize, null);
        }
    }
}
