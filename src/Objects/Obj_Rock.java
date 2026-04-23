package Objects;

import java.awt.Color;

import Entity.Entity;
import Entity.Projectile;
import Main.GamePanel;

public class Obj_Rock extends Projectile {
	GamePanel gp;
	public static final String objName = "Rock";
	public Obj_Rock(GamePanel gp) {
		super(gp);
		this.gp = gp;
		name = objName;
		speed = 8;
		maxLife = 80;
		life = maxLife;
		attack = 4;
		cost = 1;
		alive = false;
		GetImage();
	}

	private void GetImage() {
		up1 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		down1 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		left1 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		right1 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/Projectile/rock_down_1", gp.tileSize, gp.tileSize);

	}

	public boolean HaveResource(Entity user) {
		boolean haveResource = false;
		if (user.ammo >= cost) {
			haveResource = true;
		}
		return haveResource;
	}

	public void SubtractCost(Entity user) {
		user.ammo -= cost;
	}

	public Color GetParticleColor() {
		Color color = new Color(40, 50, 30);
		return color;
	}

	public int GetParticleSize() {
		int size = 10;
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
