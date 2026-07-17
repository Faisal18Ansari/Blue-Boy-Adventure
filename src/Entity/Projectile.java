package Entity;

import Main.GamePanel;

public class Projectile extends Entity {
	Entity user;

	public Projectile(GamePanel gp) {
		super(gp);
	}

	public void Set(int worldX, int worldY, String direction, boolean alive, Entity user) {
		this.worldX = worldX;
		this.worldY = worldY;
		this.direction = direction;
		this.alive = alive;
		this.user = user;
		this.life = this.maxLife;
	}

	public void Update() {

		if (user == gp.player) {
			int monsterIndex = gp.check.EntityCollision(this, gp.monster);
			if (monsterIndex != 999) {
				// Apply magic multiplier and ensure damage is at least 1
				int damage = (int) (attack * gp.player.magicMultiplier * (1.0f + (gp.player.level - 1) * 0.5f));
				if (damage < 1) damage = 1;
				
				gp.player.DamageMonster(monsterIndex, this, damage, knockBackPower);
				GenerateParticle(user.projectile, gp.monster[gp.currentMap][monsterIndex]);
				alive = false;
			}
		}
		if (user != gp.player) {
			boolean contactPlayer = gp.check.PlayerCollision(this);
			if (gp.player.invincible == false && contactPlayer == true) {
				DamagePlayer(attack);
				GenerateParticle(user.projectile, gp.player);
				alive = false;
			}
		}
		switch (direction) {
		case "up":
			worldY -= speed;
			break;
		case "down":
			worldY += speed;
			break;
		case "left":
			worldX -= speed;
			break;
		case "right":
			worldX += speed;
			break;
		}
		life--;
		if (life <= 0) {
			alive = false;
		}
		spriteCounter++;
		if (spriteCounter > 12) {
			if (spriteNum == 1) {
				spriteNum = 2;
			} else if (spriteNum == 2) {
				spriteNum = 1;
			}
			spriteCounter = 0;
		}
	}

	public boolean HaveResource(Entity user) {
		boolean haveResource = false;
		return haveResource;
	}

	public void SubtractCost(Entity user) {
	}
}
