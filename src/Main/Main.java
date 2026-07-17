package Main;

import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class Main {
	public static JFrame window;

	public static void main(String[] args) {
		window = new JFrame();
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(false);
		window.setTitle("BLUE BOY ADVENTURE");
//		window.setUndecorated(true);
		new Main().SetIcon();
		GamePanel gamePanel = new GamePanel();
		window.add(gamePanel);
		
		
//		gamePanel.config.LoadConfig();
		window.pack();
		window.setLocationRelativeTo(null);
		window.setVisible(true);

		gamePanel.StartGame();
//		gamePanel.SetupAssets();
	}
	public void SetIcon() {
		ImageIcon icon = new ImageIcon(getClass().getResource("/Player/boy_down_1.png"));
		window.setIconImage(icon.getImage());
	}
}
