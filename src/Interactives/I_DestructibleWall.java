package Interactives;

import java.awt.Color;

import Entity.Entity;
import Main.GamePanel;

public class I_DestructibleWall extends InteractiveTiles {
	GamePanel gp;

	public I_DestructibleWall(GamePanel gp, int col, int row) {
		super(gp, col, row);
		this.gp = gp;
		this.worldX = gp.tileSize * col;
		this.worldY = gp.tileSize * row;
		down1 = Setup("/Interactives/destructiblewall", gp.tileSize, gp.tileSize);
		destructible = true;
		life = 3;
	}

	public boolean IsCorrectItem(Entity entity) {
		boolean isCorrectItem = false;
		if (entity.currentWeapon.type == type_pickAxe) {
			isCorrectItem = true;
		}
		return isCorrectItem;
	}

	public void PlaySE() {
		gp.PlaySE(20);
	}

	public InteractiveTiles GetDestroyedForm() {
		InteractiveTiles tile = null;
		return tile;
	}

	public Color GetParticleColor() {
		Color color = new Color(65, 65, 65);
		return color;
	}

	public int GetParticleSize() {
		int size = 6;// 6 pixels
		return size;
	}

	public int GetParticleSpeed() {
		int speed = 1;
		return speed;
	}

	public int GetParticleMaxLife() {
		int maxLife = 20;
		return maxLife;
	}
}
