// main/Main.java
package main;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(true);
        window.setTitle("La mansión de Oda");

        LoadingMenuPanel loadingMenu = new LoadingMenuPanel(window);
        window.setContentPane(loadingMenu);

        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    public static void startStory(JFrame window) {
        StoryPanel storyPanel = new StoryPanel(window);
        window.setContentPane(storyPanel);
        window.revalidate();
        window.repaint();
    }

    public static void startGame(JFrame window) {
        JLabel subtitle = new JLabel(" ", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(16f));
        subtitle.setForeground(java.awt.Color.WHITE);
        subtitle.setOpaque(false);
        subtitle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {}
        });

        GamePanel gamePanel = new GamePanel(subtitle);

        window.getContentPane().removeAll();
        window.setLayout(new java.awt.BorderLayout());
        window.add(gamePanel, java.awt.BorderLayout.CENTER);
        window.add(subtitle, java.awt.BorderLayout.SOUTH);

        gamePanel.requestFocusInWindow();
        window.revalidate();
        window.repaint();
    }

    public static void startLoadingScreen(JFrame window) {
        LoadingScreen loading = new LoadingScreen(window);
        window.setContentPane(loading);
        window.revalidate();
        window.repaint();
    }

    // Nuevo: nivel 2 (recibe inventario y estado de victoria)
    public static void startLevel2(JFrame window, java.util.List<InventorySlot> inventory, boolean miniGame2Won) {
        JLabel subtitle = new JLabel(" ", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(16f));
        subtitle.setForeground(java.awt.Color.WHITE);
        subtitle.setOpaque(false);
        subtitle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {}
        });

        Level2Panel level2 = new Level2Panel(subtitle, inventory, miniGame2Won);

        window.getContentPane().removeAll();
        window.setLayout(new java.awt.BorderLayout());
        window.add(level2, java.awt.BorderLayout.CENTER);
        window.add(subtitle, java.awt.BorderLayout.SOUTH);

        level2.requestFocusInWindow();
        window.revalidate();
        window.repaint();
    }

    // Nuevo: nivel 1 (con inventario)
    public static void startLevel1(JFrame window, java.util.List<InventorySlot> inventory) {
        JLabel subtitle = new JLabel(" ", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(16f));
        subtitle.setForeground(java.awt.Color.WHITE);
        subtitle.setOpaque(false);
        subtitle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {}
        });

        Level1Panel level1 = new Level1Panel(subtitle, inventory);

        window.getContentPane().removeAll();
        window.setLayout(new java.awt.BorderLayout());
        window.add(level1, java.awt.BorderLayout.CENTER);
        window.add(subtitle, java.awt.BorderLayout.SOUTH);

        level1.requestFocusInWindow();
        window.revalidate();
        window.repaint();
    }
}