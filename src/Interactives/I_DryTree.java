package Interactives;

import java.awt.Color;

import Entity.Entity;
import Main.GamePanel;

public class I_DryTree extends InteractiveTiles {
	GamePanel gp;

	public I_DryTree(GamePanel gp, int col, int row) {
		super(gp, col, row);
		this.gp = gp;
		this.worldX = gp.tileSize * col;
		this.worldY = gp.tileSize * row;
		down1 = Setup("/Interactives/drytree", gp.tileSize, gp.tileSize);
		destructible = true;
		life = 2;
	}

	public boolean IsCorrectItem(Entity entity) {
		boolean isCorrectItem = false;
		if (entity.currentWeapon.type == type_axe) {
			isCorrectItem = true;
		}
		return isCorrectItem;
	}

	public void PlaySE() {
		gp.PlaySE(11);
	}

	public InteractiveTiles GetDestroyedForm() {
		InteractiveTiles tile = new I_Trunk(gp, worldX / gp.tileSize, worldY / gp.tileSize);
		return tile;
	}

	public Color GetParticleColor() {
		Color color = new Color(65, 50, 30);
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
