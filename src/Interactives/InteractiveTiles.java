package Interactives;

import java.awt.Graphics2D;

import Entity.Entity;
import Main.GamePanel;

public class InteractiveTiles extends Entity {
	GamePanel gp;
	public boolean destructible = false;

	public InteractiveTiles(GamePanel gp, int col, int row) {
		super(gp);
		this.gp = gp;
	}

	public void Update() {
		if (invincible == true) {
			invincibleCounter++;
			if (invincibleCounter > 20) {
				invincible = false;
				invincibleCounter = 0;
			}
		}
	}

	public void PlaySE() {

	}

	public InteractiveTiles GetDestroyedForm() {
		InteractiveTiles tile = null;
		return tile;
	}

	public boolean IsCorrectItem(Entity entity) {
		boolean isCorrectItem = false;
		return isCorrectItem;
	}

	public void draw(Graphics2D g2) {
		int screenX = worldX - gp.player.worldX + gp.player.screenX;
		int screenY = worldY - gp.player.worldY + gp.player.screenY;

		if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX
				&& worldX - gp.tileSize < gp.player.worldX + gp.player.screenX
				&& worldY + gp.tileSize > gp.player.worldY - gp.player.screenY
				&& worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {
			g2.drawImage(down1, screenX, screenY, null);
		}
	}

}
