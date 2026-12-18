package campuspulse;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Holds the list of all clubs (taken from the college website list)
 * plus two small helpers used by both club pages.
 *
 * To add / remove a club later, just edit the static block below.
 */
public class ClubData {

    public static final String CO_CURRICULAR = "Co-Curricular";
    public static final String EXTRA_CURRICULAR = "Extra-Curricular";

    // One club = a name, a category and a short tagline
    public static class Club {
        public final String name;
        public final String category;
        public final String tagline;

        public Club(String name, String category, String tagline) {
            this.name = name;
            this.category = category;
            this.tagline = tagline;
        }
    }

    private static final List<Club> CLUBS = new ArrayList<>();

    static {
        // ---------- CO-CURRICULAR ----------
        add("Institution of Engineers", CO_CURRICULAR, "Engineering excellence and professional growth.");
        add("IEEE Students Chapter", CO_CURRICULAR, "Explore the world of technology and innovation.");
        add("IETE Students Forum", CO_CURRICULAR, "Electronics and telecom for tomorrow.");
        add("EDC", CO_CURRICULAR, "Entrepreneurship ideas that become ventures.");
        add("IIPC", CO_CURRICULAR, "Learn, connect and grow with industry.");
        add("IACES", CO_CURRICULAR, "Computer engineering skills for everyone.");
        add("ISTE Student Chapter", CO_CURRICULAR, "Teaching, learning and technical education.");
        add("CSI Students Chapter", CO_CURRICULAR, "Computing knowledge, shared together.");
        add("Microsoft Campus Club", CO_CURRICULAR, "Learn Microsoft technologies hands-on.");
        add("Google Students Club", CO_CURRICULAR, "Build, learn and grow with Google tech.");
        add("MBA Association", CO_CURRICULAR, "Management skills and leadership.");
        add("MCA Association", CO_CURRICULAR, "Applications, coding and software skills.");

        add("Maths Club", CO_CURRICULAR, "Numbers, puzzles and logic.");
        add("Science Forum", CO_CURRICULAR, "Discover. Discuss. Innovate.");
        add("Apti-Riders Forum", CO_CURRICULAR, "Sharpen your aptitude and reasoning.");
        add("SAE India", CO_CURRICULAR, "Mobility engineering and design.");
        add("Renewable Energy Club", CO_CURRICULAR, "Clean energy for a greener campus.");
        add("Robotics Club", CO_CURRICULAR, "Build. Innovate. Automate.");
        add("ASME Club", CO_CURRICULAR, "Mechanical engineering in action.");
        add("Biomedical Engineering Society of India", CO_CURRICULAR, "Engineering meets healthcare.");
        add("AMIEE Club", CO_CURRICULAR, "Electrical engineering and professional growth.");

        // ---------- EXTRA-CURRICULAR (13 clubs) ----------
        add("Fine Arts", EXTRA_CURRICULAR, "Unleash your creativity.");
        add("Innovative Club", EXTRA_CURRICULAR, "Fresh ideas, bold thinking.");
        add("Rifle Club", EXTRA_CURRICULAR, "Focus, discipline and precision.");
        add("Literary Association", EXTRA_CURRICULAR, "Words, stories and expression.");
        add("Consumer Club", EXTRA_CURRICULAR, "Aware consumers, responsible choices.");
        add("Photography Club", EXTRA_CURRICULAR, "Capture moments, create memories.");
        add("Readers Club", EXTRA_CURRICULAR, "Read more. Discuss more.");
        add("Blue Sky Forum", EXTRA_CURRICULAR, "Think big, aim higher.");
        add("NSS", EXTRA_CURRICULAR, "Not me, but you.");
        add("NCC", EXTRA_CURRICULAR, "Unity and discipline.");
        add("Health Club", EXTRA_CURRICULAR, "Healthy body, healthy mind.");
        add("Nature Forum", EXTRA_CURRICULAR, "Protect and enjoy nature.");
        add("Heritage Forum", EXTRA_CURRICULAR, "Celebrate our culture and heritage.");
    }

    private static void add(String name, String category, String tagline) {
        CLUBS.add(new Club(name, category, tagline));
    }

    public static List<Club> getAll() {
        return CLUBS;
    }

    // Finds one club by its name (returns null if not found)
    public static Club find(String name) {
        for (Club club : CLUBS) {
            if (club.name.equalsIgnoreCase(name)) return club;
        }
        return null;
    }

    // ---------------------------------------------------------
    // SMALL HELPERS
    // ---------------------------------------------------------

    // Short letters shown inside the club logo, e.g. "IEEE", "SF", "FA"
    public static String getInitials(String name) {
        String[] words = name.split(" ");
        String first = words[0];

        // Names like IEEE, NSS, EDC -> use the whole first word
        if (first.length() >= 2 && first.matches("[A-Z]+")) {
            return first.length() > 5 ? first.substring(0, 5) : first;
        }

        // Otherwise use the first letter of the first two words
        StringBuilder letters = new StringBuilder();
        for (String word : words) {
            if (word.equalsIgnoreCase("of") || word.equalsIgnoreCase("and")) continue;
            letters.append(Character.toUpperCase(word.charAt(0)));
            if (letters.length() == 2) break;
        }
        return letters.toString();
    }

    private static final Color[] PALETTE = {
        new Color(30, 110, 205), new Color(20, 165, 105),
        new Color(145, 75, 205), new Color(235, 125, 45),
        new Color(225, 75, 105), new Color(0, 150, 180)
    };

    // Every club always gets the same colour
    public static Color getColor(String name) {
        return PALETTE[Math.abs(name.hashCode()) % PALETTE.length];
    }

    // Makes a colour lighter (soft backgrounds)
    public static Color lighten(Color c) {
        int r = 255 - (255 - c.getRed()) / 5;
        int g = 255 - (255 - c.getGreen()) / 5;
        int b = 255 - (255 - c.getBlue()) / 5;
        return new Color(r, g, b);
    }

    // A square (or round) badge with a few letters in the middle.
    // Used for club logos and file-type icons.
    public static class LogoPanel extends JPanel {
        private final String text;
        private final boolean circle;
        private final Color fill;
        private final Color textColor;

        public LogoPanel(String text, int size, boolean circle,
                         Color fill, Color textColor) {
            this.text = text;
            this.circle = circle;
            this.fill = fill;
            this.textColor = textColor;
            setOpaque(false);
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(fill);
            if (circle) {
                g2.fillOval(0, 0, w, h);
            } else {
                g2.fillRoundRect(0, 0, w, h, 16, 16);
            }

            // Shrink the font until the letters fit inside the badge
            int fontSize = h / 3;
            Font font = new Font("Segoe UI", Font.BOLD, fontSize);
            FontMetrics fm = g2.getFontMetrics(font);
            while (fm.stringWidth(text) > w - 10 && fontSize > 8) {
                fontSize--;
                font = new Font("Segoe UI", Font.BOLD, fontSize);
                fm = g2.getFontMetrics(font);
            }

            g2.setFont(font);
            g2.setColor(textColor);
            int x = (w - fm.stringWidth(text)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }
}
