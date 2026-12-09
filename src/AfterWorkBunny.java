import java.awt.*;
import java.awt.event.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.*;

public final class AfterWorkBunny {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 122;
    private static final LocalTime DEFAULT_END = LocalTime.of(18, 0);
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final Color INK = new Color(59, 39, 57);
    private static final Color CREAM = new Color(255, 246, 232);
    private static final Color PLUM = new Color(102, 63, 95);
    private static final Color ROSE = new Color(249, 201, 204);
    private static final Color LAVENDER = new Color(236, 217, 241);
    private static final String[] BUNNY = {
        "....oo......oo....",
        "...ocoo....ooco...",
        "...ocpo....opco...",
        "...ocpo....opco...",
        "...ocpo....opco...",
        "...occo....occo...",
        "...occcooooocco...",
        "..occcccccccccco..",
        ".occcccccccccccco.",
        ".occcccccccccccco.",
        ".occocccccccocco.",
        ".occocccccccocco.",
        ".opcccccccccccpo.",
        ".oppccccoccccppo.",
        "..occccccccccco..",
        "...oocccccccoo...",
        ".....ollllooo....",
        "....oclllllco....",
        "....occlllcco....",
        ".....oooooooo...."
    };

    private final Preferences preferences = Preferences.userRoot().node("AfterWorkBunnyJava");
    private final JWindow window = new JWindow();
    private final BunnyPanel panel = new BunnyPanel();
    private final Timer timer = new Timer(33, event -> tick());
    private LocalTime endTime = readEndTime();
    private LocalDateTime previewEnd;
    private Point grabOffset;
    private int minutes;
    private Mood mood;
    private long animationStart;

    private enum Mood { WAITING, ALERT, DONE }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AfterWorkBunny().show());
    }

    private void show() {
        window.setAlwaysOnTop(true);
        window.setFocusableWindowState(false);
        window.setContentPane(panel);
        window.setSize(WIDTH, HEIGHT);
        positionWindow();
        installMouseBindings();
        tick();
        window.setVisible(true);
        timer.start();
    }

    static int minutesRemaining(LocalDateTime now, LocalDateTime end) {
        Duration remaining = Duration.between(now, end);
        if (remaining.isNegative() || remaining.isZero()) {
            return 0;
        }
        return (int) (remaining.toMinutes()
                + (remaining.getSeconds() % 60 != 0 || remaining.getNano() != 0 ? 1 : 0));
    }

    private void tick() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = previewEnd == null ? now.toLocalDate().atTime(endTime) : previewEnd;
        minutes = minutesRemaining(now, end);
        Mood next = minutes == 0 ? Mood.DONE : minutes <= 10 ? Mood.ALERT : Mood.WAITING;
        if (mood != next) {
            mood = next;
            animationStart = System.nanoTime();
        }
        panel.repaint();
    }

    private LocalTime readEndTime() {
        try {
            return LocalTime.parse(preferences.get("end", DEFAULT_END.toString()));
        } catch (DateTimeParseException invalid) {
            return DEFAULT_END;
        }
    }

    private Rectangle workArea(GraphicsConfiguration screen) {
        Rectangle area = new Rectangle(screen.getBounds());
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        area.x += insets.left;
        area.y += insets.top;
        area.width -= insets.left + insets.right;
        area.height -= insets.top + insets.bottom;
        return area;
    }

    private void positionWindow() {
        GraphicsEnvironment desktop = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Point saved = new Point(preferences.getInt("x", Integer.MIN_VALUE), preferences.getInt("y", Integer.MIN_VALUE));
        Point center = new Point(saved.x + WIDTH / 2, saved.y + HEIGHT / 2);
        for (GraphicsDevice display : desktop.getScreenDevices()) {
            Rectangle area = workArea(display.getDefaultConfiguration());
            if (area.contains(center)) {
                window.setLocation(
                        Math.max(area.x, Math.min(saved.x, area.x + area.width - WIDTH)),
                        Math.max(area.y, Math.min(saved.y, area.y + area.height - HEIGHT)));
                return;
            }
        }
        Rectangle primary = workArea(desktop.getDefaultScreenDevice().getDefaultConfiguration());
        window.setLocation(primary.x + Math.max(0, primary.width - WIDTH - 18),
                primary.y + Math.max(0, primary.height - HEIGHT - 18));
    }

    private void installMouseBindings() {
        JPopupMenu menu = new JPopupMenu();
        addItem(menu, "퇴근 시간 설정", this::editEndTime);
        addItem(menu, "10분 전 알림 미리보기", () -> preview(10));
        addItem(menu, "퇴근 완료 미리보기", () -> preview(0));
        addItem(menu, "현재 시각으로 돌아가기", () -> {
            previewEnd = null;
            tick();
        });
        menu.addSeparator();
        addItem(menu, "종료", () -> {
            timer.stop();
            window.dispose();
            System.exit(0);
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) {
                if (event.isPopupTrigger()) {
                    menu.show(panel, event.getX(), event.getY());
                } else if (SwingUtilities.isLeftMouseButton(event)) {
                    Point cursor = event.getLocationOnScreen();
                    grabOffset = new Point(cursor.x - window.getX(), cursor.y - window.getY());
                }
            }

            @Override public void mouseDragged(MouseEvent event) {
                if (grabOffset != null) {
                    Point cursor = event.getLocationOnScreen();
                    window.setLocation(cursor.x - grabOffset.x, cursor.y - grabOffset.y);
                }
            }

            @Override public void mouseReleased(MouseEvent event) {
                if (event.isPopupTrigger()) {
                    menu.show(panel, event.getX(), event.getY());
                }
                if (grabOffset != null) {
                    grabOffset = null;
                    preferences.putInt("x", window.getX());
                    preferences.putInt("y", window.getY());
                    flushSettings();
                }
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
    }

    private void addItem(JPopupMenu menu, String title, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.addActionListener(event -> action.run());
        menu.add(item);
    }

    private void preview(int minutes) {
        previewEnd = LocalDateTime.now().plusMinutes(minutes);
        mood = null;
        tick();
    }

    private void editEndTime() {
        String value = endTime.format(CLOCK);
        while (true) {
            value = JOptionPane.showInputDialog(panel, "퇴근 시간을 HH:mm으로 입력하세요.", value);
            if (value == null) {
                return;
            }
            try {
                endTime = LocalTime.parse(value.trim());
                if (endTime.getSecond() != 0 || endTime.getNano() != 0) {
                    throw new DateTimeParseException("Expected whole minutes", value, 0);
                }
            } catch (DateTimeParseException invalid) {
                JOptionPane.showMessageDialog(panel, "18:00처럼 입력해 주세요.");
                continue;
            }
            preferences.put("end", endTime.format(CLOCK));
            flushSettings();
            previewEnd = null;
            tick();
            return;
        }
    }

    private void flushSettings() {
        try {
            preferences.flush();
        } catch (BackingStoreException failure) {
            JOptionPane.showMessageDialog(panel, "설정을 저장할 수 없어요.");
        }
    }

    private final class BunnyPanel extends JPanel {
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setColor(CREAM);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(INK);
                g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                drawScene(g);
                text(g, previewEnd == null ? "퇴근까지  ·  " + endTime.format(CLOCK) : "퇴근 알림 미리보기",
                        115, 28, 15, PLUM);
                text(g, mood == Mood.DONE ? "퇴근 완료!" : minutes + "분", 113, 64, 32, INK);
                if (mood != Mood.WAITING) {
                    g.setColor(ROSE);
                    g.fillRoundRect(12, 88, 296, 24, 9, 9);
                }
                String message = switch (mood) {
                    case WAITING -> "끌어서 이동  ·  우클릭 설정";
                    case ALERT -> minutes == 1 ? "1분 남았어요! 가방 챙길 시간!" : minutes + "분 남았어요! 조금만 더!";
                    case DONE -> "오늘도 수고했어요! 같이 퇴근해요.";
                };
                text(g, message, 20, 105, 13, INK);
            } finally {
                g.dispose();
            }
        }

        private void drawScene(Graphics2D g) {
            g.setColor(LAVENDER);
            g.fillRoundRect(12, 11, 89, 68, 13, 13);
            Graphics2D scene = (Graphics2D) g.create(12, 11, 89, 68);
            try {
                long elapsed = (System.nanoTime() - animationStart) / 1_000_000;
                boolean blink = mood == Mood.WAITING && elapsed % 4200 > 4040;
                int x = 15;
                int y = 5;
                if (mood == Mood.ALERT && elapsed < 1000) {
                    double jump = (elapsed % 500) / 500.0;
                    y -= (int) (8 * Math.sin(Math.PI * jump));
                } else if (mood == Mood.DONE && elapsed > 850) {
                    long walking = elapsed - 850;
                    x += (int) Math.min(90, walking / 15);
                    y -= walking / 115 % 2 == 0 ? 2 : 0;
                }
                drawBunny(scene, x, y, blink, mood == Mood.DONE);
            } finally {
                scene.dispose();
            }
        }
    }

    private static void text(Graphics2D g, String text, int x, int y, int size, Color color) {
        g.setColor(color);
        g.setFont(new Font(Font.DIALOG, Font.BOLD, size));
        g.drawString(text, x, y);
    }

    private static void drawBunny(Graphics2D g, int x, int y, boolean blink, boolean bag) {
        for (int row = 0; row < BUNNY.length; row++) {
            String line = BUNNY[row];
            for (int col = 0; col < line.length(); col++) {
                char pixel = line.charAt(col);
                if (pixel == '.') {
                    continue;
                }
                if (blink && row == 10 && pixel == 'o' && col > 2 && col < line.length() - 3) {
                    pixel = 'c';
                }
                g.setColor(switch (pixel) {
                    case 'o' -> INK;
                    case 'p' -> new Color(248, 153, 170);
                    case 'l' -> new Color(175, 139, 206);
                    default -> new Color(255, 254, 245);
                });
                g.fillRect(x + col * 3, y + row * 3, 3, 3);
            }
        }
        if (bag) {
            g.setColor(INK);
            g.drawRect(x + 44, y + 43, 8, 8);
            g.fillRect(x + 40, y + 48, 17, 13);
            g.setColor(new Color(213, 161, 112));
            g.fillRect(x + 42, y + 50, 13, 9);
        }
    }
}
