package campuspulse;

import javax.swing.SwingUtilities;

public class CampusPulsueApp {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(()-> new Login().setVisible(true));

	}

}
