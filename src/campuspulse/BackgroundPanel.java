package campuspulse;

import javax.swing.*;
import java.awt.*;

class BackgroundPanel extends JPanel {

    private Image backgroundImage;

    BackgroundPanel(String imagePath) {
        backgroundImage = new ImageIcon(imagePath).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(
            backgroundImage,
            0, 0,					//0, 0 represents the top-left corner of the panel.
            getWidth(), getHeight(),
            this
        );
    }
}

//• super.paintComponent(g): This is a critical call. It invokes the original JPanel painting mechanism first. This ensures that the background clears properly before drawing the new image, preventing visual glitches or "ghosting" when windows are resized.
