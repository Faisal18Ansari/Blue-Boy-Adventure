package Entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;

import Main.GamePanel;
import Main.UtilityTools;

public class Entity {


	// ENTITY ESSENTIALS
	GamePanel gp;
	public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
	public BufferedImage attackup1, attackup2, attackdown1, attackdown2, attackleft1, attackleft2, attackright1,
			attackright2, guardup, guarddown, guardleft, guardright;
	public String direction = "down";
	public BufferedImage image, image1, image2;
	public String name;
	public Entity attacker;
	public Entity linkedEntity;
	public boolean temp = false;

	// COUNTERS
	public int spriteCounter = 0;
	public int spriteNum = 1;
	public int actionLockCounter = 0;
	public int invincibleCounter = 0;
	public int dyingCounter = 0;
	public int hpCounter = 0;
	public int shotCounter = 0;
	int knockBackCounter = 0;
	public int guardCounter = 0;
	int offBalanceCounter = 0;

	// WORLD ESSENTIALS
	public Rectangle solidArea = new Rectangle(0, 0, 45, 45);
	public Rectangle attackArea = new Rectangle(0, 0, 0, 0);
	public int solidAreaDefaultX, solidAreaDefaultY;
	public int worldX, worldY;

	// COLLISION
	public boolean collisionOn = false;
	public boolean collision = false;
	public boolean invincible = false;
	public boolean attacking = false;
	public boolean alive = true;
	public boolean dying = false;
	public boolean hpOn = false;
	public boolean onPath = false;
	public boolean knockBack = false;
	public String knockBackDirection = "";
	public boolean guarding = false;
	public boolean transparent = false;
	public boolean offBalance = false;
	public Entity loot;
	public boolean opened = false;
	public boolean inRage = false;
	public boolean boss = false;
	public boolean sleep = false;
	public boolean drawing = true;

	// DIALOG
	public String dialouges[][] = new String[20][20];
	public int dialougeIndex = 0;
	public int dialougeSet = 0;

	// PLAYER ESSENTIALS
	public int speed;
	public int defaultSpeed;
	public int maxLife;
	public int life;
	public int level;
	public int maxMana;
	public int mana;
	public int ammo;
	public int strength;
	public int dexterity;
	public int attack;
	public int defence;
	public int exp;
	public int nextLevelExp;
	public int coin;
	public int motion1Duration;
	public int motion2Duration;
	public Entity currentWeapon;
	public Entity currentShield;
	public Entity currentLight;
	public Entity currentAxe;
	public Entity currentKey;
	public Projectile projectile;

	// ITEM ATRIBUTES
	public ArrayList<Entity> inventory = new ArrayList<>();
	public final int inventorySize = 20;
	public int value;
	public int attackValue;
	public int defenceValue;
	public String description = "";
	public int cost;
	public int price;
	public int knockBackPower = 0;
	public boolean stackable = false;
	public int stack = 1;
	public int lightRadius;

	// TYPE
	public int type;// 0=PLAYER 1= NPC 2=MONSTER
	public final int type_player = 0;
	public final int type_nрс = 1;
	public final int type_monster = 2;
	public final int type_sword = 3;
	public final int type_axe = 4;
	public final int type_shield = 5;
	public final int type_consumable = 6;
	public final int type_pickUp = 7;
	public final int type_obstacle = 8;
	public final int type_light = 9;
	public final int type_pickAxe = 10;

	public Entity(GamePanel gp) {
		this.gp = gp;
	}

	public int ScreenX() {
		int screenX = worldX - gp.player.worldX + gp.player.screenX;
		return screenX;
	}

	public int ScreenY() {
		int screenY = worldY - gp.player.worldY + gp.player.screenY;
		return screenY;
	}

	public int GetLeftX() {
		return worldX + solidArea.x;
	}

	public int GetRightX() {
		return worldX + solidArea.x + solidArea.width;
	}

	public int GetTopY() {
		return worldY + solidArea.y;
	}

	public int GetBottomY() {
		return worldY + solidArea.y + solidArea.height;
	}

	public int GetCol() {
		return (worldX + solidArea.x) / gp.tileSize;
	}

	public int GetRow() {
		return (worldY + solidArea.y) / gp.tileSize;
	}

	public int GetXDistance(Entity target) {
		int xDistance = Math.abs(GetCenterXForLargeImage() - target.GetCenterXForLargeImage());
		return xDistance;
	}

	public int GetYDistance(Entity target) {
		int yDistance = Math.abs(GetCenterYForLargeImage() - target.GetCenterYForLargeImage());
		return yDistance;
	}

	public int GetTileDistance(Entity target) {
		int xDistance = GetXDistance(target);
		int yDistance = GetYDistance(target);
		int tileDistance = (xDistance + yDistance) / gp.tileSize;
		return tileDistance;
	}

	public int GetGoalCol(Entity target) {
		int goalCol = (target.worldX + target.solidArea.x) / gp.tileSize;
		return goalCol;
	}

	public int GetGoalRow(Entity target) {
		int goalRow = (target.worldY + target.solidArea.y) / gp.tileSize;
		return goalRow;
	}

	public void ResetCounter() {
		spriteCounter = 0;
		actionLockCounter = 0;
		invincibleCounter = 0;
		dyingCounter = 0;
		hpCounter = 0;
		shotCounter = 0;
		knockBackCounter = 0;
		guardCounter = 0;
		offBalanceCounter = 0;
	}

	public void SetAction() {
	}

	public void DamageReaction() {
	}

	public void CheckDrop() {
	}

	public void DropItem(Entity droppedItem) {
		for (int i = 0; i < gp.obj[1].length; i++) {
			if (gp.obj[gp.currentMap][i] == null) {
				gp.obj[gp.currentMap][i] = droppedItem;
				gp.obj[gp.currentMap][i].worldX = worldX; // the dead monster's worldX
				gp.obj[gp.currentMap][i].worldY = worldY;// the dead monster's worldY
				break;
			}
		}
	}

	public void CheckShot(int rate, int shotInterval) {
		int i = new Random().nextInt(rate);
		if (i == 0 && projectile.alive == false && shotCounter == shotInterval) {
			projectile.Set(worldX, worldY, direction, true, this);
//			gp.projectileList.add(projectile);
			// CHECK VACANCY
			for (int ii = 0; ii < gp.projectile[1].length; ii++) {
				if (gp.projectile[gp.currentMap][ii] == null) {
					gp.projectile[gp.currentMap][ii] = projectile;
					break;
				}
			}
			shotCounter = 0;
		}
	}

	public void CheckStartChasing(Entity target, int distance, int rate) {
		if (GetTileDistance(target) < distance) {
			int i = new Random().nextInt(rate);
			if (i == 0) {
				onPath = true;
			}
		}
	}

	public void GetRandomDirection(int interval) {
		actionLockCounter++;
		if (actionLockCounter == interval) {
			Random random = new Random();
			int i = random.nextInt(100) + 1;
			if (i <= 25) {
				direction = "up";
			} else if (i >= 25 && i <= 50) {
				direction = "down";
			} else if (i >= 50 && i <= 75) {
				direction = "left";
			} else if (i >= 75 && i <= 100) {
				direction = "right";
			}
			actionLockCounter = 0;
		}
	}

	public void CheckStopChasing(Entity target, int distance, int rate) {
		if (GetTileDistance(target) > distance) {
			int i = new Random().nextInt(rate);
			if (i == 0) {
				onPath = false;
			}
		}
	}

	public void Interact() {
	}

	public void Speak() {
	}

	public void FacePlayerWhileSpeaking() {
		switch (gp.player.direction) {
		case "up":
			direction = "down";
			break;
		case "down":
			direction = "up";
			break;
		case "left":
			direction = "right";
			break;
		case "right":
			direction = "left";
			break;
		}
	}

	public void StartDialogue(Entity entity, int setNum) {
		gp.gameState = gp.dialougeState;
		gp.ui.npc = entity;
		dialougeSet = setNum;
	}

	public boolean Use(Entity entity) {
		return false;
	}

	public Color GetParticleColor() {
		Color color = null;
		return color;
	}

	public int GetParticleSize() {
		int size = 0;
		return size;
	}

	public int GetParticleSpeed() {
		int speed = 0;
		return speed;
	}

	public int GetParticleMaxLife() {
		int maxLife = 0;
		return maxLife;
	}

	public void GenerateParticle(Entity generator, Entity target) {
		Color color = generator.GetParticleColor();
		int size = generator.GetParticleSize();
		int speed = generator.GetParticleSpeed();
		int maxLife = generator.GetParticleMaxLife();

		Particle p1 = new Particle(gp, target, color, size, speed, maxLife, -2, -1);
		Particle p2 = new Particle(gp, target, color, size, speed, maxLife, 2, -1);
		Particle p3 = new Particle(gp, target, color, size, speed, maxLife, -2, 1);
		Particle p4 = new Particle(gp, target, color, size, speed, maxLife, 2, 1);

		gp.particleList.add(p1);
		gp.particleList.add(p2);
		gp.particleList.add(p3);
		gp.particleList.add(p4);
	}

	public void CheckCollision() {
		collisionOn = false;
		gp.check.CheckTile(this);
		gp.check.CheckObject(this, false);
		gp.check.EntityCollision(this, gp.monster);
		gp.check.EntityCollision(this, gp.npc);
		gp.check.EntityCollision(this, gp.iTile);
		boolean contactPlayer = gp.check.PlayerCollision(this);
		if (this.type == type_monster && contactPlayer == true) {
			DamagePlayer(attack);
		}
	}

	public void SetLoot(Entity loot) {
	}

	public void Move(String direction) {
	}

	public void Update() {
		if (sleep == false) {
			if (knockBack == true) {
				CheckCollision();
				if (collisionOn == true) {
					knockBackCounter = 0;
					knockBack = false;
					speed = defaultSpeed;
				} else if (collisionOn == false) {
					switch (knockBackDirection) {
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
				}
				knockBackCounter++;
				if (knockBackCounter == 10) {
					knockBackCounter = 0;
					knockBack = false;
					speed = defaultSpeed;
				}
			} else if (attacking == true) {
				Attacking();
			} else {
				SetAction();
				CheckCollision();
				// IF COLLISION IS FALSE PLAYER CAN MOVE
				if (collisionOn == false) {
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

			if (invincible == true) {
				invincibleCounter++;
				if (invincibleCounter > 60) {
					invincible = false;
					invincibleCounter = 0;
				}
			}
			if (shotCounter < 30) {
				shotCounter++;
			}
			if (offBalance == true) {
				offBalanceCounter++;
				if (offBalanceCounter > 60) {
					offBalance = false;
					offBalanceCounter = 0;
				}
			}
		}
	}

	public String GetOppositeDirection(String direction) {
		String oppositeDirection = "";
		switch (direction) {
		case "up":
			oppositeDirection = "down";
			break;
		case "down":
			oppositeDirection = "up";
			break;
		case "left":
			oppositeDirection = "right";
			break;
		case "right":
			oppositeDirection = "left";
			break;
		}
		return oppositeDirection;
	}

	public void Attacking() {
		spriteCounter++;
		if (spriteCounter <= motion1Duration) {
			spriteNum = 1;
		}
		if (spriteCounter > motion1Duration && spriteCounter <= motion2Duration) {
			spriteNum = 2;

			// SAVE CURRENT WOLRDX, WORLDY, SOLIDAREA
			int currentWorldX = worldX;
			int currentWorldY = worldY;
			int solidAreaWidth = solidArea.width;
			int solidAreaHeight = solidArea.height;

			// ADJUST PLAYER'S WORLDX AND WORLDY FOR THE ATTACKAREA
			switch (direction) {
			case "up":
				worldY -= attackArea.height;
				break;
			case "down":
				worldY += attackArea.height;
				break;
			case "left":
				worldX -= attackArea.width;
				break;
			case "right":
				worldX += attackArea.width;
				break;
			}

			// SOLIDAREA BECOMES ATTACKAREA
			solidArea.width = attackArea.width;
			solidArea.height = attackArea.height;

			if (type == type_monster) {
				if (gp.check.PlayerCollision(this) == true) {
					DamagePlayer(attack);
				}
			} else {
				// CHECK MONSTER COLLISSION WITH THE UPDATED WORLDX, WORLDY AND SOLIDAREA
				int monsterIndex = gp.check.EntityCollision(this, gp.monster);
				gp.player.DamageMonster(monsterIndex, this, attack, currentWeapon.knockBackPower);

				// CHECK INTERACTIVE TILE COLLISION
				int iTileIndex = gp.check.EntityCollision(this, gp.iTile);
				gp.player.DamageInteractiveTile(iTileIndex);

				int projectileIndex = gp.check.EntityCollision(this, gp.projectile);
				gp.player.DamageProjectile(projectileIndex);
			}

			// AFTER CHECHKING COLLISSION, RESTORE THE ORIGINAL STATE
			worldX = currentWorldX;
			worldY = currentWorldY;
			solidArea.width = solidAreaWidth;
			solidArea.height = solidAreaHeight;
		}
		if (spriteCounter > motion2Duration) {
			spriteNum = 1;
			spriteCounter = 0;
			attacking = false;
		}
	}

	public void DamagePlayer(int attack) {
		if (gp.player.invincible == false) {
			int damage = attack - gp.player.defence;
			// GET OPPOSITE DIRECTION OF THE ATTACK
			String canGuard = GetOppositeDirection(direction);
			if (gp.player.guarding == true && gp.player.direction.equals(canGuard)) {

				// PARRY
				if (gp.player.guardCounter < 10) {
					damage = 0;
					gp.PlaySE(16);
					KnockBack(this, gp.player, knockBackPower);
					offBalance = true;
					spriteCounter = -60;
				} else {// NORMAL GUARD
					damage /= 3;
					gp.PlaySE(15);
				}
			} else {
				// NOT GUARDING OR GUARDING WRONG DIRECTION
				gp.PlaySE(6);
				if (damage < 1) {
					damage = 1;
				}
			}
			if (damage != 0) {
				gp.player.transparent = true;
				KnockBack(gp.player, this, knockBackPower);
			}
			gp.player.life -= damage;
			gp.ui.AddMessage("Player Got " + damage + " Damage!");
			gp.player.invincible = true;
		}
	}

	public void KnockBack(Entity target, Entity attacker, int knockBackPower) {
		this.attacker = attacker;
		target.knockBackDirection = attacker.direction;
		target.speed += knockBackPower;
		target.knockBack = true;
	}

	public boolean InCamera() {
		boolean inCamera = false;
		if (worldX + gp.tileSize * 5 > gp.player.worldX - gp.player.screenX
				&& worldX - gp.tileSize < gp.player.worldX + gp.player.screenX
				&& worldY + gp.tileSize * 5 > gp.player.worldY - gp.player.screenY
				&& worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {
			inCamera = true;
		}
		return inCamera;

	}

	public void Draw(Graphics2D g2) {
		BufferedImage image = null;

		if (InCamera() == true) {

			int tempScreenX = ScreenX();
			int tempScreenY = ScreenY();
			switch (direction) {
			case "down":
				if (attacking == false) {
					if (spriteNum == 1) {
						image = down1;
					}
					if (spriteNum == 2) {
						image = down2;
					}
				}
				if (attacking == true) {
					if (spriteNum == 1) {
						image = attackdown1;
					}
					if (spriteNum == 2) {
						image = attackdown2;
					}
				}
				break;
			case "up":
				if (attacking == false) {
					if (spriteNum == 1) {
						image = up1;
					}
					if (spriteNum == 2) {
						image = up2;
					}
				}
				if (attacking == true) {
					tempScreenY = ScreenY() - up1.getHeight();
					if (spriteNum == 1) {
						image = attackup1;
					}
					if (spriteNum == 2) {
						image = attackup2;
					}
				}
				break;
			case "left":
				if (attacking == false) {
					if (spriteNum == 1) {
						image = left1;
					}
					if (spriteNum == 2) {
						image = left2;
					}
				}
				if (attacking == true) {
					tempScreenX = ScreenX() - left1.getWidth();
					;
					if (spriteNum == 1) {
						image = attackleft1;
					}
					if (spriteNum == 2) {
						image = attackleft2;
					}
				}
				break;
			case "right":
				if (attacking == false) {
					if (spriteNum == 1) {
						image = right1;
					}
					if (spriteNum == 2) {
						image = right2;
					}
				}
				if (attacking == true) {
					if (spriteNum == 1) {
						image = attackright1;
					}
					if (spriteNum == 2) {
						image = attackright2;
					}
				}
				break;
			}

			if (invincible == true) {
				hpOn = true;
				hpCounter = 0;
				changeAlpha(g2, 0.4f);
			}
			if (dying == true) {
				dyingAnimation(g2);
			}
			g2.drawImage(image, tempScreenX, tempScreenY, null);
			changeAlpha(g2, 1f);
		}
	}

	public void dyingAnimation(Graphics2D g2) {
		dyingCounter++;
		int i = 5;
		if (dyingCounter <= i) {
			changeAlpha(g2, 0f);
		}
		if (dyingCounter > i && dyingCounter <= i * 2) {
			changeAlpha(g2, 1f);
		}
		if (dyingCounter > i * 2 && dyingCounter <= i * 3) {
			changeAlpha(g2, 0f);
		}
		if (dyingCounter > i * 3 && dyingCounter <= i * 4) {
			changeAlpha(g2, 1f);
		}
		if (dyingCounter > i * 4 && dyingCounter <= i * 5) {
			changeAlpha(g2, 0f);
		}
		if (dyingCounter > i * 5 && dyingCounter <= i * 6) {
			changeAlpha(g2, 1f);
		}
		if (dyingCounter > i * 6 && dyingCounter <= i * 7) {
			changeAlpha(g2, 0f);
		}
		if (dyingCounter > i * 7 && dyingCounter <= i * 8) {
			changeAlpha(g2, 1f);
		}
		if (dyingCounter > i * 8) {
			alive = false;
		}

	}

	public void changeAlpha(Graphics2D g2, float alphaValue) {
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaValue));
	}

	public BufferedImage Setup(String imageName, int width, int height) {
		UtilityTools uTool = new UtilityTools();
		BufferedImage image = null;
		try {
			java.io.InputStream is = getClass().getResourceAsStream(imageName + ".png");
			if (is == null) {
				System.err.println("WARNING: Image file not found: " + imageName + ".png");
				return null;
			}
			image = ImageIO.read(is);
			image = uTool.scaleImage(image, width, height);
		} catch (IOException e) {
			System.err.println("ERROR: Failed to load image: " + imageName + ".png");
			e.printStackTrace();
		}
		return image;
	}

	public void SearchPath(int goalCol, int goalRow) {
		int startCol = (worldX + solidArea.x) / gp.tileSize;
		int startRow = (worldY + solidArea.y) / gp.tileSize;
		gp.pFind.SetNode(startCol, startRow, goalCol, goalRow);
		if (gp.pFind.Search() == true) {
			// Next worldX & worldY
			int nextX = gp.pFind.pathList.get(0).col * gp.tileSize;
			int nextY = gp.pFind.pathList.get(0).row * gp.tileSize;
			// Entity's solidArea position
			int enLeftX = worldX + solidArea.x;
			int enRightX = worldX + solidArea.x + solidArea.width;
			int enTopY = worldY + solidArea.y;
			int enBottomY = worldY + solidArea.y + solidArea.height;
			if (enTopY > nextY && enLeftX >= nextX && enRightX < nextX + gp.tileSize) {
				direction = "up";
			} else if (enTopY < nextY && enLeftX >= nextX && enRightX < nextX + gp.tileSize) {
				direction = "down";
			} else if (enTopY >= nextY && enBottomY < nextY + gp.tileSize) {
				// left or right
				if (enLeftX > nextX) {
					direction = "left";
				}
				if (enLeftX < nextX) {
					direction = "right";
				}
			} else if (enTopY > nextY && enLeftX > nextX) {
				// up or left
				direction = "up";
				CheckCollision();
				if (collisionOn == true) {
					direction = "left";
				}
			} else if (enTopY > nextY && enLeftX < nextX) {
				// up or right
				direction = "up";
				CheckCollision();
				if (collisionOn == true) {
					direction = "right";
				}
			} else if (enTopY < nextY && enLeftX > nextX) {
				// down or left
				direction = "down";
				CheckCollision();
				if (collisionOn == true) {
					direction = "left";
				}
			} else if (enTopY < nextY && enLeftX < nextX) {
				// down or right
				direction = "down";
				CheckCollision();
				if (collisionOn == true) {
					direction = "right";
				}
			}
			// If reaches the goal, stop the search
//			int nextCol = gp.pFind.pathList.get(0).col;
//			int nextRow = gp.pFind.pathList.get(0).row;
//			if (nextCol == goalCol && nextRow == goalRow) {
//				onPath = false;
//			}
		}
	}

	public int GetDetected(Entity user, Entity target[][], String targetName) {
		int index = 999;
		// Check the surrounding object
		int nextWorldX = user.GetLeftX();
		int nextWorldY = user.GetTopY();
		switch (user.direction) {
		case "up":
			nextWorldY = user.GetTopY() - gp.player.speed;
			break;
		case "down":
			nextWorldY = user.GetBottomY() + gp.player.speed;
			break;
		case "left":
			nextWorldX = user.GetLeftX() - gp.player.speed;
			break;
		case "right":
			nextWorldX = user.GetRightX() + gp.player.speed;
			break;
		}
		int col = nextWorldX / gp.tileSize;
		int row = nextWorldY / gp.tileSize;
		for (int i = 0; i < target[1].length; i++) {
			if (target[gp.currentMap][i] != null) {
				if (target[gp.currentMap][i].GetCol() == col && target[gp.currentMap][i].GetRow() == row
						&& target[gp.currentMap][i].name.equals(targetName)) {
					index = i;
					break;
				}
			}
		}
		return index;
	}

	public int GetCenterXForLargeImage() {
		int centerX = worldX + left1.getWidth() / 2;
		return centerX;
	}

	public int GetCenterYForLargeImage() {
		int centerY = worldY + up1.getHeight() / 2;
		return centerY;
	}

	public void IsAttack(int rate, int straight, int horizontal) {
		boolean targetInRange = false;
		int xDistance = GetXDistance(gp.player);
		int yDistance = GetYDistance(gp.player);
		switch (direction) {
		case "up":
			if (gp.player.GetCenterYForLargeImage() < GetCenterYForLargeImage() && yDistance < straight
					&& xDistance < horizontal) {
				targetInRange = true;
			}
			break;
		case "down":
			if (gp.player.GetCenterYForLargeImage() > GetCenterYForLargeImage() && yDistance < straight
					&& xDistance < horizontal) {
				targetInRange = true;
			}
			break;
		case "left":
			if (gp.player.GetCenterXForLargeImage() < GetCenterXForLargeImage() && xDistance < straight
					&& yDistance < horizontal) {
				targetInRange = true;
			}
			break;
		case "right":
			if (gp.player.GetCenterXForLargeImage() > GetCenterXForLargeImage() && xDistance < straight
					&& yDistance < horizontal) {
				targetInRange = true;
			}
			break;
		}
		if (targetInRange == true) {
			int i = new Random().nextInt(rate);
			if (i == 0) {
				attacking = true;
				spriteNum = 1;
				spriteCounter = 0;
				shotCounter = 0;
			}
		}
	}

	public void MoveTowardPlayer(int interval) {
		actionLockCounter++;
		if (actionLockCounter > interval) {
			if (GetXDistance(gp.player) > GetYDistance(gp.player)) {
				if (gp.player.GetCenterXForLargeImage() < GetCenterXForLargeImage()) {
					direction = "left";
				} else {
					direction = "right";
				}
			} else if (GetXDistance(gp.player) < GetYDistance(gp.player)) {
				if (gp.player.GetCenterYForLargeImage() < GetCenterYForLargeImage()) {
					direction = "up";
				} else {
					direction = "down";
				}
			}
			actionLockCounter = 0;
		}
	}
}
