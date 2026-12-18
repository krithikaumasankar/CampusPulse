package campuspulse;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.net.URL;

/**
 * Rounded, translucent panel with an optional soft shadow.
 * Use it as a card, or as a header strip (shadow = false).
 */
class RoundedPanel extends JPanel {

    static final int SHADOW = 10;

    private final int radius;
    private final Color borderColor;
    private final boolean shadow;

    RoundedPanel(int radius, Color bg, Color borderColor, boolean shadow) {
        this.radius = radius;
        this.borderColor = borderColor;
        this.shadow = shadow;
        setBackground(bg);
        setOpaque(false); // we paint our own (rounded) background
        int pad = shadow ? SHADOW : 0;
        setBorder(BorderFactory.createEmptyBorder(
                pad + 20, pad + 35, pad + 20, pad + 35));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int s = shadow ? SHADOW : 0;

        if (shadow) {
            for (int i = 0; i < SHADOW; i++) {
                g2.setColor(new Color(0, 0, 0, 6 + i));
                g2.fillRoundRect(i, i + 3, w - i * 2, h - i * 2,
                        radius + 8, radius + 8);
            }
        }

        // card body
        g2.setColor(getBackground());
        g2.fillRoundRect(s, s, w - s * 2, h - s * 2, radius, radius);

        // border
        g2.setColor(borderColor);
        g2.drawRoundRect(s, s, w - s * 2 - 1, h - s * 2 - 1, radius, radius);

        g2.dispose();
    }
}

/** Rounded button with hover / pressed colours. Can be filled or outlined. */
class RoundedButton extends JButton {

    private final Color normal, hover, pressed;
    private final boolean outline;

    RoundedButton(String text, Color normal, boolean outline) {
        super(text);
        this.normal = normal;
        this.hover = normal.brighter();
        this.pressed = normal.darker();
        this.outline = outline;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("Segoe UI", Font.BOLD, 15));
        setForeground(outline ? normal : Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Color c = !isEnabled() ? new Color(150, 165, 185)
                : getModel().isPressed() ? pressed
                : getModel().isRollover() ? hover : normal;

        if (outline) {
            if (getModel().isRollover()) {
                g2.setColor(new Color(normal.getRed(), normal.getGreen(),
                        normal.getBlue(), 25));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            }
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 22, 22);
        } else {
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
        }
        g2.dispose();

        super.paintComponent(g); // draws the text
    }
}

/** Rounded input box wrapping any text field, with an icon and focus highlight. */
class RoundedInput extends JPanel {

    private boolean focused = false;

    RoundedInput(JTextComponent field, String icon) {
        super(new BorderLayout(8, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        setPreferredSize(new Dimension(320, 44));
        setMaximumSize(new Dimension(320, 44));

        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        ic.setForeground(new Color(0, 95, 175));
        add(ic, BorderLayout.WEST);

        field.setBorder(null);
        field.setOpaque(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setCaretColor(new Color(0, 95, 175));
        add(field, BorderLayout.CENTER);

        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { focused = true;  repaint(); }
            @Override public void focusLost(FocusEvent e)   { focused = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

        g2.setColor(focused ? new Color(0, 95, 175) : new Color(200, 210, 225));
        g2.setStroke(new BasicStroke(focused ? 2f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);

        g2.dispose();
    }
}

/** Graduation cap (mortarboard) logo, drawn with Java2D - no image file needed. */
class GradCapLogo extends JComponent {

    private final int size;
    private final boolean onDark;   // true = light version for dark (navy) backgrounds

    GradCapLogo(int size) {
        this(size, false);
    }

    GradCapLogo(int size, boolean onDark) {
        this.size = size;
        this.onDark = onDark;
        Dimension d = new Dimension(size, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setOpaque(false);
    }

    /** Renders the cap into an image - use it with setIconImage(...) on any JFrame. */
    static Image toImage(int size, boolean onDark) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        GradCapLogo logo = new GradCapLogo(size, onDark);
        logo.setSize(size, size);
        Graphics2D g2 = img.createGraphics();
        logo.paint(g2);
        g2.dispose();
        return img;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);
        g2.scale(size / 100.0, size / 100.0); // draw in a 100 x 100 space

        // soft ground shadow
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillOval(20, 86, 60, 8);

        // cap base (the part that sits on the head)
        Path2D base = new Path2D.Double();
        base.moveTo(26, 48);
        base.lineTo(26, 66);
        base.quadTo(50, 84, 74, 66);
        base.lineTo(74, 48);
        base.closePath();
        g2.setPaint(onDark
                ? new GradientPaint(0, 48, new Color(140, 190, 245),
                                    0, 78, new Color(70, 120, 200))
                : new GradientPaint(0, 48, new Color(25, 80, 165),
                                    0, 78, new Color(8, 32, 80)));
        g2.fill(base);

        // board thickness (dark edge under the board)
        Path2D edge = new Path2D.Double();
        edge.moveTo(4, 36);
        edge.lineTo(50, 58);
        edge.lineTo(96, 36);
        edge.lineTo(96, 42);
        edge.lineTo(50, 64);
        edge.lineTo(4, 42);
        edge.closePath();
        g2.setColor(onDark ? new Color(110, 155, 215) : new Color(8, 36, 90));
        g2.fill(edge);

        // board top (diamond)
        Path2D top = new Path2D.Double();
        top.moveTo(50, 14);
        top.lineTo(96, 36);
        top.lineTo(50, 58);
        top.lineTo(4, 36);
        top.closePath();
        g2.setPaint(onDark
                ? new GradientPaint(4, 14, Color.WHITE,
                                    96, 58, new Color(195, 218, 245))
                : new GradientPaint(4, 14, new Color(50, 125, 215),
                                    96, 58, new Color(10, 50, 125)));
        g2.fill(top);
        g2.setStroke(new BasicStroke(1.3f));
        g2.setColor(onDark ? new Color(90, 140, 210, 160)
                           : new Color(255, 255, 255, 110));
        g2.draw(top);

        // tassel cord (gold)
        Path2D cord = new Path2D.Double();
        cord.moveTo(50, 36);
        cord.quadTo(82, 34, 88, 46);
        cord.lineTo(88, 62);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(235, 185, 45));
        g2.draw(cord);

        // centre button
        g2.setPaint(new GradientPaint(45, 31, new Color(255, 225, 110),
                                      55, 41, new Color(205, 150, 20)));
        g2.fillOval(45, 31, 10, 10);

        // tassel head + fringe
        g2.setPaint(new GradientPaint(84, 60, new Color(255, 220, 100),
                                      92, 76, new Color(205, 150, 20)));
        g2.fillRoundRect(84, 60, 8, 16, 6, 6);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(225, 170, 35));
        g2.drawLine(85, 76, 85, 83);
        g2.drawLine(88, 76, 88, 84);
        g2.drawLine(91, 76, 91, 83);

        g2.dispose();
    }
}

/**
 * Clean, crisp line icons for the sidebar menu (drawn in code, so they are
 * sharp at any size and always white-on-navy).
 */
class MenuIcon implements Icon {

    private final String type;
    private final int size;
    private final Color color;

    MenuIcon(String type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override public int getIconWidth()  { return size; }
    @Override public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(size / 24.0, size / 24.0);   // icons are designed on a 24 x 24 grid
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        Path2D p = new Path2D.Double();

        switch (type) {

            case "home":
                p.moveTo(3, 11);  p.lineTo(12, 3.5);  p.lineTo(21, 11);
                g2.draw(p);
                p = new Path2D.Double();
                p.moveTo(5.5, 9.5); p.lineTo(5.5, 20); p.lineTo(18.5, 20); p.lineTo(18.5, 9.5);
                g2.draw(p);
                p = new Path2D.Double();
                p.moveTo(10, 20); p.lineTo(10, 14.5); p.lineTo(14, 14.5); p.lineTo(14, 20);
                g2.draw(p);
                break;

            case "calendar":
                g2.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 4, 4));
                g2.draw(new Line2D.Double(3, 10, 21, 10));
                g2.draw(new Line2D.Double(8, 3, 8, 7));
                g2.draw(new Line2D.Double(16, 3, 16, 7));
                for (double dx : new double[] {7, 11, 15}) {
                    g2.fill(new Rectangle2D.Double(dx, 13, 2, 2));
                }
                g2.fill(new Rectangle2D.Double(7, 17, 2, 2));
                g2.fill(new Rectangle2D.Double(11, 17, 2, 2));
                break;

            case "clipboard":
                p.moveTo(8.5, 4.5);  p.lineTo(8, 4.5);  p.quadTo(5, 4.5, 5, 7.5);
                p.lineTo(5, 18.5);   p.quadTo(5, 21.5, 8, 21.5);
                p.lineTo(16, 21.5);  p.quadTo(19, 21.5, 19, 18.5);
                p.lineTo(19, 7.5);   p.quadTo(19, 4.5, 16, 4.5);  p.lineTo(15.5, 4.5);
                g2.draw(p);
                g2.draw(new RoundRectangle2D.Double(8.5, 2.5, 7, 4, 3, 3));
                p = new Path2D.Double();
                p.moveTo(8.5, 13.5); p.lineTo(11, 16); p.lineTo(15.5, 11);
                g2.draw(p);
                break;

            case "star":
                for (int i = 0; i < 10; i++) {
                    double ang = Math.toRadians(-90 + i * 36);
                    double r = (i % 2 == 0) ? 9.5 : 4.3;
                    double px = 12 + r * Math.cos(ang);
                    double py = 12.6 + r * Math.sin(ang);
                    if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
                }
                p.closePath();
                g2.draw(p);
                break;

            case "group":
                g2.draw(new Ellipse2D.Double(5.8, 4.8, 6.4, 6.4));
                p.moveTo(3.5, 20);  p.curveTo(3.5, 14.5, 14.5, 14.5, 14.5, 20);
                g2.draw(p);
                g2.draw(new Ellipse2D.Double(14.4, 6.4, 5.2, 5.2));
                p = new Path2D.Double();
                p.moveTo(16.5, 14.4);  p.curveTo(19.5, 13.8, 21, 16.5, 21, 19.5);
                g2.draw(p);
                break;

            case "user":
                g2.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                p.moveTo(4, 21);  p.curveTo(4, 14.5, 20, 14.5, 20, 21);
                g2.draw(p);
                break;

            case "logout":
                p.moveTo(10, 4);  p.lineTo(5, 4);  p.lineTo(5, 20);  p.lineTo(10, 20);
                g2.draw(p);
                g2.draw(new Line2D.Double(9.5, 12, 20, 12));
                p = new Path2D.Double();
                p.moveTo(16, 8);  p.lineTo(20, 12);  p.lineTo(16, 16);
                g2.draw(p);
                break;

            case "sliders":
                g2.draw(new Line2D.Double(4, 7, 20, 7));
                g2.draw(new Line2D.Double(4, 12, 20, 12));
                g2.draw(new Line2D.Double(4, 17, 20, 17));
                g2.fill(new Ellipse2D.Double(6.8, 4.8, 4.4, 4.4));
                g2.fill(new Ellipse2D.Double(12.8, 9.8, 4.4, 4.4));
                g2.fill(new Ellipse2D.Double(5.8, 14.8, 4.4, 4.4));
                break;

            default:
                g2.fill(new Ellipse2D.Double(8, 8, 8, 8));
        }
        g2.dispose();
    }
}

/**
 * Banner panel that draws a photo so it always FILLS the panel (centre-cropped,
 * never stretched). Same look as the Student Dashboard banner.
 * Put your own components on top of it (e.g. the white welcome box).
 */
class CoverImagePanel extends JPanel {

    private Image image;
    private final String fallbackText;

    CoverImagePanel(String resourcePath, String fallbackText) {
        this.fallbackText = fallbackText;
        URL url = getClass().getResource(resourcePath);
        if (url != null) {
            image = new ImageIcon(url).getImage();
        } else {
            System.out.println("Image not found: " + resourcePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        int imgW = image == null ? 0 : image.getWidth(this);
        int imgH = image == null ? 0 : image.getHeight(this);

        if (imgW > 0 && imgH > 0) {
            double scale = Math.max((double) getWidth() / imgW,
                                    (double) getHeight() / imgH);
            int w = (int) (imgW * scale);
            int h = (int) (imgH * scale);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
        } else {
            g2.setColor(new Color(190, 220, 245));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(9, 42, 80));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g2.drawString(fallbackText, 30, 100);
        }
        g2.dispose();
    }
}
