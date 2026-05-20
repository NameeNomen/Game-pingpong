import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class PingpongGame extends JPanel
        implements ActionListener, KeyListener, MouseMotionListener {

    // =========================
    // STATE GAME
    // =========================
    private final int STATE_MENU = 0;
    private final int STATE_PLAYING = 1;
    private final int STATE_GAMEOVER = 2;
    private final int STATE_WIN = 3;

    private int currentState = STATE_MENU;

    // =========================
    // LEVEL & SCORE
    // =========================
    private int level = 1;
    private int score = 0;

    // =========================
    // PLAYER
    // =========================
    private int playerX = 310;

    // =========================
    // BALL
    // =========================
    private double ballX = 120;
    private double ballY = 350;

    private double ballDirX = -2;
    private double ballDirY = -3;

    // =========================
    // BRICK
    // =========================
    private int[][] map;

    private int brickWidth;
    private int brickHeight;

    private int totalBricks = 0;

    // =========================
    // TIMER
    // =========================
    private Timer timer;

    // =========================
    // SPEED
    // =========================
    private long startTime;

    private int speedLevel = 1;

    // =========================
    // MUSIC
    // =========================
    private Clip bgMusic;

    // =========================
    // CONSTRUCTOR
    // =========================
    public PingpongGame() {

        addKeyListener(this);

        addMouseMotionListener(this);

        setFocusable(true);

        requestFocus();

        setFocusTraversalKeysEnabled(false);

        timer = new Timer(8, this);

        timer.start();

        playBackgroundMusic();
    }

    // =========================
    // BACKGROUND MUSIC
    // =========================
    private void playBackgroundMusic() {

        try {

            String[] musics = {
                    "sounds/bg1.wav",
                    "sounds/bg2.wav",
                    "sounds/bg3.wav",
                    "sounds/bg4.wav",
                    "sounds/bg5.wav",
                    "sounds/bg6.wav",
                    "sounds/bg7.wav",
                    "sounds/bg8.wav",
                    "sounds/bg9.wav",
                    "sounds/bg10.wav",
                    "sounds/bg11.wav"
            };

            int randomMusic =
                    (int)(Math.random() * musics.length);

            File file =
                    new File(musics[randomMusic]);

            System.out.println(file.exists());

            AudioInputStream audioInput =
                    AudioSystem.getAudioInputStream(file);

            bgMusic = AudioSystem.getClip();

            bgMusic.open(audioInput);

            bgMusic.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // =========================
    // PLAY SOUND
    // =========================
    private void playSound(String fileName) {

        try {

            File file =
                    new File(fileName);

            System.out.println(file.exists());

            AudioInputStream audioInput =
                    AudioSystem.getAudioInputStream(file);

            Clip clip =
                    AudioSystem.getClip();

            clip.open(audioInput);

            clip.start();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // =========================
    // HIT SOUND
    // =========================
    private void playHitSound() {

        try {

            String[] sounds = {
                    "sounds/bg1.wav",
                    "sounds/bg2.wav",
                    "sounds/bg3.wav",
                    "sounds/bg4.wav",
                    "sounds/bg5.wav"
            };

            int randomIndex =
                    (int)(Math.random() * sounds.length);

            File file =
                    new File(sounds[randomIndex]);

            System.out.println(file.exists());

            AudioInputStream audioInput =
                    AudioSystem.getAudioInputStream(file);

            Clip clip =
                    AudioSystem.getClip();

            clip.open(audioInput);

            clip.start();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // =========================
    // INIT LEVEL
    // =========================
    private void initLevel(int currentLevel) {

        if (currentLevel == 1) {

            map = new int[][]{
                    {1,1,1,1,1,1,1},
                    {1,1,1,1,1,1,1},
                    {1,1,1,1,1,1,1}
            };

        } else if (currentLevel == 2) {

            map = new int[][]{
                    {0,0,0,1,0,0,0},
                    {0,0,1,1,1,0,0},
                    {0,1,1,1,1,1,0},
                    {1,1,1,1,1,1,1}
            };

        } else {

            map = new int[][]{
                    {0,1,1,0,1,1,0},
                    {1,1,1,1,1,1,1},
                    {0,1,1,1,1,1,0},
                    {0,0,1,1,1,0,0},
                    {0,0,0,1,0,0,0}
            };
        }

        totalBricks = 0;

        for (int[] row : map) {

            for (int col : row) {

                if (col == 1) {

                    totalBricks++;
                }
            }
        }

        brickWidth = 540 / map[0].length;

        brickHeight = 150 / map.length;

        // RESET POSITION
        playerX = 310;

        ballX = 120;
        ballY = 350;

        ballDirX =
                (Math.random() > 0.5 ? 2 : -2);

        ballDirY = -3;

        speedLevel = 1;
    }

    // =========================
    // DRAW
    // =========================
    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        GradientPaint gp = new GradientPaint(
                0,
                0,
                Color.darkGray,
                0,
                600,
                Color.black
        );

        g2d.setPaint(gp);

        g2d.fillRect(0,0,700,600);

        // ================= MENU =================
        if (currentState == STATE_MENU) {

            g.setColor(Color.white);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            30
                    )
            );

            g.drawString(
                    "PINGPONG PENGHANCUR KOTAK",
                    100,
                    250
            );

            g.setFont(
                    new Font(
                            "Arial",
                            Font.PLAIN,
                            20
                    )
            );

            g.drawString(
                    "Tekan ENTER untuk mulai",
                    220,
                    300
            );
        }

        // ================= PLAYING =================
        else if (currentState == STATE_PLAYING) {

            Color[] colors = {
                    Color.red,
                    Color.orange,
                    Color.yellow,
                    Color.green,
                    Color.cyan,
                    Color.magenta
            };

            // BRICK
            for (int i = 0; i < map.length; i++) {

                for (int j = 0; j < map[0].length; j++) {

                    if (map[i][j] == 1) {

                        int x =
                                j * brickWidth + 80;

                        int y =
                                i * brickHeight + 50;

                        g.setColor(
                                colors[i % colors.length]
                        );

                        g.fillRoundRect(
                                x,
                                y,
                                brickWidth,
                                brickHeight,
                                20,
                                20
                        );

                        g2d.setStroke(
                                new BasicStroke(3)
                        );

                        g.setColor(Color.black);

                        g.drawRoundRect(
                                x,
                                y,
                                brickWidth,
                                brickHeight,
                                20,
                                20
                        );
                    }
                }
            }

            // PLAYER
            g.setColor(
                    new Color(0,255,150)
            );

            g.fillRoundRect(
                    playerX,
                    550,
                    100,
                    12,
                    20,
                    20
            );

            // BALL
            g.setColor(Color.white);

            g.fillOval(
                    (int)ballX,
                    (int)ballY,
                    20,
                    20
            );

            // TEXT
            g.setColor(Color.white);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            15
                    )
            );

            g.drawString(
                    "Level : " + level,
                    20,
                    30
            );

            g.drawString(
                    "Score : " + score,
                    580,
                    30
            );

            g.drawString(
                    "Speed x" + speedLevel,
                    300,
                    30
            );
        }

        // ================= GAME OVER =================
        else if (currentState == STATE_GAMEOVER) {

            g.setColor(Color.red);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            45
                    )
            );

            g.drawString(
                    "GAME OVER",
                    180,
                    250
            );

            g.setColor(Color.white);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.PLAIN,
                            20
                    )
            );

            g.drawString(
                    "ENTER untuk ulang",
                    240,
                    320
            );
        }

        // ================= WIN =================
        else if (currentState == STATE_WIN) {

            g.setColor(Color.green);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            45
                    )
            );

            g.drawString(
                    "LEVEL CLEARED!",
                    140,
                    250
            );

            g.setColor(Color.white);

            g.setFont(
                    new Font(
                            "Arial",
                            Font.PLAIN,
                            20
                    )
            );

            if (level < 3) {

                g.drawString(
                        "ENTER untuk lanjut level "
                                + (level + 1),
                        180,
                        320
                );

            } else {

                g.drawString(
                        "Tamat! ENTER untuk main lagi",
                        170,
                        320
                );
            }
        }

        g.dispose();
    }

    // =========================
    // GAME LOOP
    // =========================
    @Override
    public void actionPerformed(ActionEvent e) {

        if (currentState == STATE_PLAYING) {

            // SPEED UP
            long currentTime =
                    System.currentTimeMillis();

            if ((currentTime - startTime)
                    > 60000L * speedLevel) {

                ballDirX *= 1.15;

                ballDirY *= 1.15;

                speedLevel++;
            }

            // COLLISION PLAYER
            Rectangle ballRect =
                    new Rectangle(
                            (int)ballX,
                            (int)ballY,
                            20,
                            20
                    );

            Rectangle paddleRect =
                    new Rectangle(
                            playerX,
                            550,
                            100,
                            12
                    );

            if (ballRect.intersects(paddleRect)) {

                ballDirY =
                        -Math.abs(ballDirY);

                playHitSound();
            }

            // COLLISION BRICK
            A:
            for (int i = 0; i < map.length; i++) {

                for (int j = 0;
                     j < map[0].length;
                     j++) {

                    if (map[i][j] == 1) {

                        int brickX =
                                j * brickWidth + 80;

                        int brickY =
                                i * brickHeight + 50;

                        Rectangle rect =
                                new Rectangle(
                                        brickX,
                                        brickY,
                                        brickWidth,
                                        brickHeight
                                );

                        Rectangle ballRectangle =
                                new Rectangle(
                                        (int)ballX,
                                        (int)ballY,
                                        20,
                                        20
                                );

                        if (ballRectangle
                                .intersects(rect)) {

                            map[i][j] = 0;

                            totalBricks--;

                            score += 10;

                            playHitSound();

                            if (ballX + 19 <= rect.x
                                    ||
                                    ballX + 1 >=
                                            rect.x + rect.width) {

                                ballDirX = -ballDirX;

                            } else {

                                ballDirY = -ballDirY;
                            }

                            break A;
                        }
                    }
                }
            }

            // MOVE BALL
            ballX += ballDirX;

            ballY += ballDirY;

            // WALL
            if (ballX < 0) {

                ballDirX = -ballDirX;
            }

            if (ballY < 0) {

                ballDirY = -ballDirY;
            }

            if (ballX > 660) {

                ballDirX = -ballDirX;
            }

            // GAME OVER
            if (ballY > 580) {

                try {

                    timer.stop();

                    playSound(
                            "sounds/gameover.wav"
                    );

                    Thread.sleep(7000);

                    currentState =
                            STATE_GAMEOVER;

                    timer.start();

                } catch (Exception ex) {

                    ex.printStackTrace();
                }
            }

            // WIN
            if (totalBricks <= 0) {

                currentState = STATE_WIN;

                playSound("sounds/bg6.wav");
            }
        }

        repaint();
    }

    // =========================
    // KEYBOARD
    // =========================
    @Override
    public void keyPressed(KeyEvent e) {

        if (e.getKeyCode()
                == KeyEvent.VK_RIGHT) {

            if (currentState
                    == STATE_PLAYING
                    &&
                    playerX < 580) {

                playerX += 25;
            }
        }

        if (e.getKeyCode()
                == KeyEvent.VK_LEFT) {

            if (currentState
                    == STATE_PLAYING
                    &&
                    playerX > 10) {

                playerX -= 25;
            }
        }

        if (e.getKeyCode()
                == KeyEvent.VK_ENTER) {

            // START
            if (currentState
                    == STATE_MENU) {

                currentState =
                        STATE_PLAYING;

                initLevel(level);

                startTime =
                        System.currentTimeMillis();
            }

            // RESTART
            else if (currentState
                    == STATE_GAMEOVER) {

                currentState =
                        STATE_PLAYING;

                level = 1;

                score = 0;

                initLevel(level);

                startTime =
                        System.currentTimeMillis();
            }

            // NEXT LEVEL
            else if (currentState
                    == STATE_WIN) {

                if (level < 3) {

                    level++;

                } else {

                    level = 1;

                    score = 0;
                }

                currentState =
                        STATE_PLAYING;

                initLevel(level);

                startTime =
                        System.currentTimeMillis();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    // =========================
    // MOUSE
    // =========================
    @Override
    public void mouseMoved(MouseEvent e) {

        if (currentState
                == STATE_PLAYING) {

            playerX = e.getX();

            if (playerX < 0) {

                playerX = 0;
            }

            if (playerX > 580) {

                playerX = 580;
            }

            repaint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {}

    // =========================
    // MAIN
    // =========================
    public static void main(String[] args) {

        JFrame frame = new JFrame();

        PingpongGame game =
                new PingpongGame();

        frame.setBounds(
                10,
                10,
                700,
                600
        );

        frame.setTitle(
                "Pingpong Game"
        );

        frame.setResizable(false);

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        frame.add(game);

        frame.setVisible(true);
    }
}
