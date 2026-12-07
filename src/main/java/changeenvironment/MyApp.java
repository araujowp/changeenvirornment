package changeenvironment;

import java.awt.Image;
import java.awt.Taskbar;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import changeenvironment.ui.swing.Home;

public class MyApp {
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(MyApp::exibirJanela);
	}

	private static void exibirJanela() {
		
		Home home = new Home(950,500);
		JFrame frame = home.getFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		try {
			URL url = MyApp.class.getResource("/images/engrenagem.png");

			if (url != null) {
				Image iconImage = new ImageIcon(url).getImage();

				frame.setIconImage(iconImage);
				setTaskbarIcon(iconImage);
			} else {
				JOptionPane.showMessageDialog(frame, "Ícone da aplicação não encontrado.",
						"Change Environment", JOptionPane.WARNING_MESSAGE);
			}
		} catch (RuntimeException | LinkageError e) {
			JOptionPane.showMessageDialog(frame, "Falha ao configurar o ícone da aplicação: " + e.getMessage(),
					"Change Environment", JOptionPane.WARNING_MESSAGE);
		}

		frame.setVisible(true);
	}

	private static void setTaskbarIcon(Image iconImage) {
		
		if (Taskbar.isTaskbarSupported()) {
			Taskbar taskbar = Taskbar.getTaskbar();
			if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
				taskbar.setIconImage(iconImage);
			}
		}
	}

}
