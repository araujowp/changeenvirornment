package changeenvironment;

import java.awt.Image;
import java.awt.Taskbar;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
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
				System.err.println("Icone não encontrado!");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} catch (Throwable t) {
			t.printStackTrace();
		}

		frame.setVisible(true);
	}

	private static void setTaskbarIcon(Image iconImage) {
		
		try {			
			if (Taskbar.isTaskbarSupported()) {
				Taskbar taskbar = Taskbar.getTaskbar();
				if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
					taskbar.setIconImage(iconImage);
				}
			}
		}catch(Throwable t) {
			System.err.println("Icone não encontrado!");
		}
	}

}
