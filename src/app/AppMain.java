package app;

import javax.swing.SwingUtilities;

import ui.MainFrame;

public class AppMain {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(MainFrame::new);
	}
}
