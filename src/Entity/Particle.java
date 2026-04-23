package Entity;

import java.awt.Color;
import java.awt.Graphics2D;

import Main.GamePanel;

public class Particle extends Entity {
	int size;
	int xd;
	int yd;
	Entity generator;
	Color color;

	public Particle(GamePanel gp, Entity generator, Color color, int size, int speed, int maxLife, int xd, int yd) {
		super(gp);
		this.generator = generator;
		this.size = size;
		this.speed = speed;
		this.color = color;
		this.xd = xd;
		this.yd = yd;
		this.maxLife = maxLife;
		life = maxLife;
		int offset = (gp.tileSize / 2) - (size / 2);
		worldX = generator.worldX + offset;
		worldY = generator.worldY + offset;
	}

	public void Update() {
		life--;

		if (life < maxLife / 3) {
			yd++;
		}
		worldX += xd * speed;
		worldY += yd * speed;
		if (life == 0) {
			alive = false;
		}
	}

	public void Draw(Graphics2D g2) {
		int screenX = worldX - gp.player.worldX + gp.player.screenX;
		int screenY = worldY - gp.player.worldY + gp.player.screenY;
		g2.setColor(color);
		g2.fillRect(screenX, screenY, size, size);
	}

}
