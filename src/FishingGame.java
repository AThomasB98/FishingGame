import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FishingGame extends JPanel implements ActionListener, KeyListener {
    static final int W = 800, H = 600;
    static final int DOCK_HEIGHT = 150;

    int playerX = W / 2;
    int playerY = DOCK_HEIGHT - 40;
    int playerSpeed = 4;
    boolean leftPressed, rightPressed;

    boolean lineCast = false;
    double hookX, hookY, hookVY;

    List<Fish> fish = new ArrayList<>();
    Random rand = new Random();
    int score = 0;

    javax.swing.Timer timer;

    public FishingGame() {
        setPreferredSize(new Dimension(W, H));
        setBackground(new Color(135, 206, 235));
        setFocusable(true);
        addKeyListener(this);
        spawnFish(8);
        timer = new javax.swing.Timer(16, this);
        timer.start();
    }

    void spawnFish(int n) {
        for (int i = 0; i < n; i++) {
            int x = rand.nextInt(W);
            int y = DOCK_HEIGHT + 30 + rand.nextInt(H - DOCK_HEIGHT - 60);
            fish.add(new Fish(x, y, rand));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (leftPressed) playerX -= playerSpeed;
        if (rightPressed) playerX += playerSpeed;
        playerX = Math.max(20, Math.min(W - 20, playerX));

        if (lineCast) {
            hookY += hookVY;
            if (hookY > H - 30) hookVY = 0;
        }

        for (Fish f : fish) f.update(W);

        if (lineCast) {
            for (int i = fish.size() - 1; i >= 0; i--) {
                Fish f = fish.get(i);
                if (Math.abs(f.x - hookX) < 18 && Math.abs(f.y - hookY) < 12) {
                    fish.remove(i);
                    score++;
                    lineCast = false;
                    spawnFish(1);
                    break;
                }
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(30, 100, 180));
        g2.fillRect(0, DOCK_HEIGHT, W, H - DOCK_HEIGHT);

        g2.setColor(new Color(80, 140, 210));
        for (int row = 0; row < 6; row++) {
            int wy = DOCK_HEIGHT + 40 + row * 80;
            for (int col = 0; col < 12; col++) {
                g2.drawArc(40 + col * 65, wy, 50, 8, 0, 180);
            }
        }

        g2.setColor(new Color(80, 160, 80));
        g2.fillRect(0, 0, W, DOCK_HEIGHT);
        g2.setColor(new Color(230, 210, 150));
        g2.fillRect(0, DOCK_HEIGHT - 12, W, 12);

        for (Fish f : fish) f.draw(g2);

        if (lineCast) {
            g2.setColor(Color.WHITE);
            g2.drawLine(playerX, playerY + 10, (int) hookX, (int) hookY);
            g2.setColor(Color.BLACK);
            g2.fillOval((int) hookX - 4, (int) hookY - 4, 8, 8);
        }

        g2.setColor(new Color(220, 90, 60));
        g2.fillOval(playerX - 12, playerY - 24, 24, 24);
        g2.setColor(new Color(255, 220, 180));
        g2.fillOval(playerX - 8, playerY - 36, 16, 16);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        g2.drawString("Caught: " + score, 16, 28);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Arrow keys: move    SPACE: cast / reel", 16, 50);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT) leftPressed = true;
        if (k == KeyEvent.VK_RIGHT) rightPressed = true;
        if (k == KeyEvent.VK_SPACE) {
            if (!lineCast) {
                lineCast = true;
                hookX = playerX;
                hookY = playerY + 10;
                hookVY = 5;
            } else {
                lineCast = false;
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT) leftPressed = false;
        if (k == KeyEvent.VK_RIGHT) rightPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Fishing Game");
            FishingGame game = new FishingGame();
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }

    static class Fish {
        double x, y, vx;
        Color color;

        Fish(int x, int y, Random r) {
            this.x = x;
            this.y = y;
            this.vx = (r.nextBoolean() ? 1 : -1) * (1 + r.nextDouble() * 1.5);
            int[][] palette = {
                {255, 140, 0}, {255, 200, 0}, {200, 80, 200},
                {220, 220, 220}, {255, 80, 80}, {80, 200, 255}
            };
            int[] c = palette[r.nextInt(palette.length)];
            color = new Color(c[0], c[1], c[2]);
        }

        void update(int W) {
            x += vx;
            if (x < -20) x = W + 20;
            if (x > W + 20) x = -20;
        }

        void draw(Graphics2D g) {
            int dir = vx > 0 ? 1 : -1;
            g.setColor(color);
            g.fillOval((int) x - 12, (int) y - 6, 24, 12);
            int tx = (int) x - dir * 12;
            Polygon p = new Polygon();
            p.addPoint(tx, (int) y);
            p.addPoint(tx - dir * 8, (int) y - 6);
            p.addPoint(tx - dir * 8, (int) y + 6);
            g.fillPolygon(p);
            g.setColor(Color.WHITE);
            g.fillOval((int) x + dir * 5 - 2, (int) y - 3, 4, 4);
            g.setColor(Color.BLACK);
            g.fillOval((int) x + dir * 5 - 1, (int) y - 2, 2, 2);
        }
    }
}
}