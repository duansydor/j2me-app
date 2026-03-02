import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import java.util.Random;

public class App extends MIDlet {
    private SnakeCanvas canvas;

    public App() {
        canvas = new SnakeCanvas();
    }

    public void startApp() {
        Display.getDisplay(this).setCurrent(canvas);
        canvas.start();
    }

    public void pauseApp() {}

    public void destroyApp(boolean unconditional) {
        canvas.stop();
    }
}

class SnakeCanvas extends Canvas implements Runnable {
    private volatile boolean running = false;
    private Thread gameThread = null;

    // Estados do jogo
    private static final int STATE_MENU = 0;
    private static final int STATE_PLAYING = 1;
    private static final int STATE_GAMEOVER = 2;
    private int state = STATE_MENU;

    // Lógica da Cobrinha
    private static final int DOT_SIZE = 10;
    private static final int MAX_DOTS = 400;
    private int[] x = new int[MAX_DOTS];
    private int[] y = new int[MAX_DOTS];
    private int dots;
    private int appleX;
    private int appleY;
    private int score = 0;

    // Direções
    private boolean leftDirection = false;
    private boolean rightDirection = true;
    private boolean upDirection = false;
    private boolean downDirection = false;

    private Random random = new Random();
    private String platformModel;

    public SnakeCanvas() {
        platformModel = System.getProperty("microedition.platform");
        if (platformModel == null) platformModel = "Desconhecido";
    }

    public void start() {
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void stop() {
        running = false;
    }

    private void initGame() {
        dots = 3;
        score = 0;
        leftDirection = false;
        rightDirection = true;
        upDirection = false;
        downDirection = false;

        for (int z = 0; z < dots; z++) {
            x[z] = 50 - z * DOT_SIZE;
            y[z] = 50;
        }
        locateApple();
        state = STATE_PLAYING;
    }

    private void locateApple() {
        int r = random.nextInt(getWidth() / DOT_SIZE - 2) + 1;
        appleX = (r * DOT_SIZE);
        r = random.nextInt(getHeight() / DOT_SIZE - 2) + 1;
        appleY = (r * DOT_SIZE);
    }

    private void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            dots++;
            score += 10;
            locateApple();
        }
    }

    private void move() {
        for (int z = dots; z > 0; z--) {
            x[z] = x[(z - 1)];
            y[z] = y[(z - 1)];
        }

        if (leftDirection) x[0] -= DOT_SIZE;
        if (rightDirection) x[0] += DOT_SIZE;
        if (upDirection) y[0] -= DOT_SIZE;
        if (downDirection) y[0] += DOT_SIZE;
    }

    private void checkCollision() {
        for (int z = dots; z > 0; z--) {
            if ((z > 4) && (x[0] == x[z]) && (y[0] == y[z])) {
                state = STATE_GAMEOVER;
            }
        }

        if (y[0] >= getHeight() || y[0] < 0 || x[0] >= getWidth() || x[0] < 0) {
            state = STATE_GAMEOVER;
        }
    }

    public void run() {
        while (running) {
            if (state == STATE_PLAYING) {
                checkApple();
                checkCollision();
                move();
            }
            repaint();
            
            try {
                Thread.sleep(100); // Velocidade do jogo
            } catch (InterruptedException e) {}
        }
    }

    protected void paint(Graphics g) {
        // Fundo
        g.setColor(0x000000);
        g.fillRect(0, 0, getWidth(), getHeight());

        if (state == STATE_PLAYING) {
            // Desenha a maçã (Vermelha)
            g.setColor(0xFF0000);
            g.fillRect(appleX, appleY, DOT_SIZE, DOT_SIZE);

            // Desenha a cobrinha (Verde)
            for (int z = 0; z < dots; z++) {
                if (z == 0) g.setColor(0x00FF00); // Cabeça mais clara
                else g.setColor(0x008000); // Corpo escuro
                g.fillRect(x[z], y[z], DOT_SIZE, DOT_SIZE);
            }
            
            // Score
            g.setColor(0xFFFFFF);
            g.drawString("Score: " + score, 2, 2, Graphics.TOP | Graphics.LEFT);
            
        } else if (state == STATE_MENU) {
            g.setColor(0x00FF00);
            g.drawString("SNAKE J2ME", getWidth()/2, getHeight()/3, Graphics.TOP | Graphics.HCENTER);
            g.setColor(0xFFFFFF);
            g.drawString("Aperte OK p/ Jogar", getWidth()/2, getHeight()/2, Graphics.TOP | Graphics.HCENTER);
            
            g.setColor(0x888888);
            g.drawString("Motor: " + platformModel, getWidth()/2, getHeight() - 20, Graphics.BOTTOM | Graphics.HCENTER);
            
        } else if (state == STATE_GAMEOVER) {
            g.setColor(0xFF0000);
            g.drawString("GAME OVER", getWidth()/2, getHeight()/3, Graphics.TOP | Graphics.HCENTER);
            g.setColor(0xFFFFFF);
            g.drawString("Score: " + score, getWidth()/2, getHeight()/2, Graphics.TOP | Graphics.HCENTER);
            g.drawString("Aperte OK p/ Menu", getWidth()/2, getHeight()/2 + 20, Graphics.TOP | Graphics.HCENTER);
        }
    }

    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);

        if (state == STATE_MENU && action == Canvas.FIRE) {
            initGame();
        } else if (state == STATE_GAMEOVER && action == Canvas.FIRE) {
            state = STATE_MENU;
        } else if (state == STATE_PLAYING) {
            if (action == Canvas.LEFT && !rightDirection) {
                leftDirection = true; upDirection = false; downDirection = false;
            }
            if (action == Canvas.RIGHT && !leftDirection) {
                rightDirection = true; upDirection = false; downDirection = false;
            }
            if (action == Canvas.UP && !downDirection) {
                upDirection = true; rightDirection = false; leftDirection = false;
            }
            if (action == Canvas.DOWN && !upDirection) {
                downDirection = true; rightDirection = false; leftDirection = false;
            }
        }
    }
}

