package Environment;

import java.awt.Graphics2D;

import Main.GamePanel;

public class EnvironmentManager {
	GamePanel gp;
	public Lighting light;

	public EnvironmentManager(GamePanel gp) {
		this.gp = gp;
	}

	public void Setup() {
		light = new Lighting(gp);
	}
	public void Update() {
		light.Update();
	}
	public void Draw(Graphics2D g2) {
		light.Draw(g2);
	}
}
