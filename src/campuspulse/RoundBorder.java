package campuspulse;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;

class RoundBorder extends AbstractBorder {

    private final Color color;
    private final int radius;

    RoundBorder(Color color, int radius) {
        this.color = color;
        this.radius = radius;
    }

    @Override
    public void paintBorder(
            Component c,
            Graphics g,
            int x, int y, int width, int height) {

        g.setColor(color);
        g.drawRoundRect(
            x, y, width - 1, height - 1,
            radius, radius
        );
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(10, 12, 10, 12);
    }
}
