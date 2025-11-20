// main/GameObject.java
package main;

import java.awt.*;

public class GameObject {
    int x, y, w, h;
    String message;
    public enum ObjectType {
        REGULAR, // 1, 2, 3
        LEVEL_GATEWAY, // 4
        CARTA_GATEWAY, // 5
        MINIGAME_GATEWAY, // 6 (Minijuego 2)
        RETURN_GATEWAY, // 7 (Regresar a Level1)
        FREE_NAVIGATION_GATEWAY // 8 (Navegar libremente)
    }

    ObjectType type;
    boolean used = false; // Nuevo: para controlar si ya fue usado

    public GameObject(int x, int y, int w, int h, String msg, ObjectType type) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.message = msg;
        this.type = type;
    }

    public boolean contains(int px, int py) {
        return (px >= x && px <= x + w && py >= y && py <= y + h);
    }

    // Nuevo: ver si el jugador está cerca (centro del objeto)
    public boolean isNear(int playerX, int playerY, int playerSize) {
        int centerX = x + w / 2;
        int centerY = y + h / 2;
        int playerCenterX = playerX + playerSize / 2;
        int playerCenterY = playerY + playerSize / 2;

        int maxDistance = Math.max(w, h) + playerSize / 2 + 10;

        int dx = centerX - playerCenterX;
        int dy = centerY - playerCenterY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= maxDistance;
    }

    public void draw(Graphics g) {
        // Nada: no se dibuja nada
    }
}


