package Entity;

import java.awt.AlphaComposite;
import Entity.PlayerClass;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import Main.GamePanel;
import Main.KeyHandler;
import Objects.Obj_Axe;
import Objects.Obj_FireBall;
import Objects.Obj_Key;
import Objects.Obj_Lantern;
import Objects.Obj_Shield_Wood;
import Objects.Obj_Sword_Normal;

public class Player extends Entity {
	GamePanel gamePanel;
	KeyHandler keyHandler;
	public final int screenX;
	public final int screenY;
	public int standCounter = 0;
	public boolean attackCanceled = false;
	public boolean light = false;
	// CLASS MODIFIERS
	public PlayerClass playerClass;
	public float magicMultiplier = 1.0f;
	public float lootModifier = 1.0f;

	public Player(GamePanel gamePanel, KeyHandler keyHandler) {
		super(gamePanel);
		this.gamePanel = gamePanel;
		this.keyHandler = keyHandler;
		SetDefaultValues();
		GetPlayerImage();
		GetPlayerAttackImage();
		GetPlayerGuardImage();
		SetItems();
		SetDialouge();
		solidArea = new Rectangle();
		solidArea.x = 8;
		solidArea.y = 16;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		solidArea.width = 32;
		solidArea.height = 32;
//		attackArea.width=36;
//		attackArea.height=36;
		screenX = gamePanel.screenWidth / 2 - (gamePanel.tileSize / 2);
		screenY = gamePanel.screenHeight / 2 - (gamePanel.tileSize / 2);
	}
	
	public void ApplyClass(PlayerClass pClass) {
		this.playerClass = pClass;
		this.strength = pClass.baseStrength;
		this.dexterity = pClass.baseDexterity;
		this.maxMana = pClass.baseMana;
		this.mana = this.maxMana;
		this.magicMultiplier = pClass.magicMultiplier;
		this.lootModifier = pClass.lootModifier;
		
		// Recalculate derivative stats based on new base stats
		this.attack = GetAttack();
		this.defence = GetDefence();
	}
	public void SetDefaultValues() {
		worldX = gamePanel.tileSize * 23;
		worldY = gamePanel.tileSize * 21;
//		worldX = gamePanel.tileSize * 12;
//		worldY = gamePanel.tileSize * 13;
		defaultSpeed = 4;
		speed = defaultSpeed;
		direction = "down";

		// PLAYER STATUS
		level = 1;
		maxLife = 6;
		life = maxLife;
		maxMana = 4;
		mana = maxMana;
		ammo = 7;
		strength = 6;// THE MORE STRENGHT HE HAS THE MORE HE WILL DO
		dexterity = 1;// THE MORE DEXTERITY HE HAS THE LESS DAMAGE HE WILL TAKE
		exp = 0;
		nextLevelExp = 5;
		coin = 300;
		currentWeapon = new Obj_Sword_Normal(gamePanel);
		currentShield = new Obj_Shield_Wood(gamePanel);
		projectile = new Obj_FireBall(gamePanel);
		currentLight = new Obj_Lantern(gamePanel);
		currentAxe = new Obj_Axe(gamePanel);
		currentKey = new Obj_Key(gamePanel);
		attack = GetAttack();// ATTACK IS CALCULATED BY STRENGTH AND WEAPON
		defence = GetDefence();// DEFENCE IS CALCULATED BY DEXTERITY AND SHIELD
	}

	public void SetDefaultPositions() {
		gamePanel.currentMap = 0;
		worldX = gamePanel.tileSize * 23;
		worldY = gamePanel.tileSize * 21;
		speed = 4;
		direction = "down";
	}

	public void ResetManaAndLife() {
		life = maxLife;
		mana = maxMana;
		invincible = false;
		transparent = false;
	}

	public int GetAttack() {
		attackArea = currentWeapon.attackArea;
		motion1Duration = currentWeapon.motion1Duration;
		motion2Duration = currentWeapon.motion2Duration;
		return attack = strength * currentWeapon.attackValue;
	}

	public int GetDefence() {
		return defence = dexterity * currentShield.defenceValue;
	}

	public int GetCurrentWeaponSlot() {
		int currentWeaponSlot = 0;
		for (int i = 0; i < inventory.size(); i++) {
			if (inventory.get(i) == currentWeapon) {
				currentWeaponSlot = i;
				break;
			}
		}
		return currentWeaponSlot;
	}

	public int GetCurrentShieldSlot() {
		int currentShieldSlot = 0;
		for (int i = 0; i < inventory.size(); i++) {
			if (inventory.get(i) == currentShield) {
				currentShieldSlot = i;
				break;
			}
		}
		return currentShieldSlot;
	}

	public void SetItems() {
		inventory.clear();
		inventory.add(currentShield);
		inventory.add(currentWeapon);
		inventory.add(currentLight);
		inventory.add(currentAxe);
		inventory.add(currentKey);
	}

	public void GetSleepingImage(BufferedImage image) {
		up1 = image;
		up2 = image;
		down1 = image;
		down2 = image;
		left1 = image;
		left2 = image;
		right1 = image;
		right2 = image;
	}

	public void GetPlayerImage() {
		up1 = Setup("/Player/boy_up_1", gamePanel.tileSize, gamePanel.tileSize);
		up2 = Setup("/Player/boy_up_2", gamePanel.tileSize, gamePanel.tileSize);
		down1 = Setup("/Player/boy_down_1", gamePanel.tileSize, gamePanel.tileSize);
		down2 = Setup("/Player/boy_down_2", gamePanel.tileSize, gamePanel.tileSize);
		left1 = Setup("/Player/boy_left_1", gamePanel.tileSize, gamePanel.tileSize);
		left2 = Setup("/Player/boy_left_2", gamePanel.tileSize, gamePanel.tileSize);
		right1 = Setup("/Player/boy_right_1", gamePanel.tileSize, gamePanel.tileSize);
		right2 = Setup("/Player/boy_right_2", gamePanel.tileSize, gamePanel.tileSize);
	}

	public void GetPlayerGuardImage() {
		guardup = Setup("/Player/boy_guard_up", gamePanel.tileSize, gamePanel.tileSize);
		guarddown = Setup("/Player/boy_guard_down", gamePanel.tileSize, gamePanel.tileSize);
		guardleft = Setup("/Player/boy_guard_left", gamePanel.tileSize, gamePanel.tileSize);
		guardright = Setup("/Player/boy_guard_right", gamePanel.tileSize, gamePanel.tileSize);
	}

	public void GetPlayerAttackImage() {
		if (currentWeapon.type == type_sword) {
			attackup1 = Setup("/Player/boy_attack_up_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackup2 = Setup("/Player/boy_attack_up_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown1 = Setup("/Player/boy_attack_down_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown2 = Setup("/Player/boy_attack_down_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackleft1 = Setup("/Player/boy_attack_left_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackleft2 = Setup("/Player/boy_attack_left_2", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright1 = Setup("/Player/boy_attack_right_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright2 = Setup("/Player/boy_attack_right_2", gamePanel.tileSize * 2, gamePanel.tileSize);
		}
		if (currentWeapon.type == type_axe) {
			attackup1 = Setup("/Player/boy_axe_up_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackup2 = Setup("/Player/boy_axe_up_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown1 = Setup("/Player/boy_axe_down_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown2 = Setup("/Player/boy_axe_down_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackleft1 = Setup("/Player/boy_axe_left_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackleft2 = Setup("/Player/boy_axe_left_2", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright1 = Setup("/Player/boy_axe_right_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright2 = Setup("/Player/boy_axe_right_2", gamePanel.tileSize * 2, gamePanel.tileSize);
		}
		if (currentWeapon.type == type_pickAxe) {
			attackup1 = Setup("/Player/boy_pick_up_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackup2 = Setup("/Player/boy_pick_up_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown1 = Setup("/Player/boy_pick_down_1", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackdown2 = Setup("/Player/boy_pick_down_2", gamePanel.tileSize, gamePanel.tileSize * 2);
			attackleft1 = Setup("/Player/boy_pick_left_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackleft2 = Setup("/Player/boy_pick_left_2", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright1 = Setup("/Player/boy_pick_right_1", gamePanel.tileSize * 2, gamePanel.tileSize);
			attackright2 = Setup("/Player/boy_pick_right_2", gamePanel.tileSize * 2, gamePanel.tileSize);
		}
	}

	public void Update() {
		if (knockBack == true) {
//			Check Tile Collision
			collisionOn = false;
			gamePanel.check.CheckTile(this);

			// Check Object Collision
			gamePanel.check.CheckObject(this, true);

			// NPC COLLISION
			gamePanel.check.EntityCollision(this, gamePanel.npc);

			// MOSTER COLLISION
			gamePanel.check.EntityCollision(this, gamePanel.monster);

			// INTERACTIVE TILE COLLISION
			gamePanel.check.EntityCollision(this, gamePanel.iTile);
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
		} else if (keyHandler.space == true) {
			guarding = true;
			guardCounter++;
		}

		else if (keyHandler.up == true || keyHandler.down == true || keyHandler.left == true || keyHandler.right == true
				|| keyHandler.enter == true /* || keyHandler.attack==true */) {

			if (keyHandler.up == true) {
				direction = "up";
			} else if (keyHandler.down == true) {
				direction = "down";
			} else if (keyHandler.left == true) {
				direction = "left";
			} else if (keyHandler.right == true) {
				direction = "right";
			}

//		Check Tile Collision
			collisionOn = false;
			gamePanel.check.CheckTile(this);

			// Check Object Collision
			int objIndex = gamePanel.check.CheckObject(this, true);
			PickUpObject(objIndex);

			// NPC COLLISION
			int npcIndex = gamePanel.check.EntityCollision(this, gamePanel.npc);
			EntityCollision(npcIndex);

			// MOSTER COLLISION
			int monsterIndex = gamePanel.check.EntityCollision(this, gamePanel.monster);
			ContactMonster(monsterIndex);

			// INTERACTIVE TILE COLLISION
			gamePanel.check.EntityCollision(this, gamePanel.iTile);

			// CHECK EVENT COLLISION
			gamePanel.eH.CheckEvent();

//		If Collision is false player can move
			if (collisionOn == false && keyHandler.enter == false /* && keyHandler.attack==false */) {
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
			if (keyHandler.enter == true && attackCanceled == false) {
				gamePanel.PlaySE(7);
				attacking = true;
				spriteCounter = 0;
			}
			attackCanceled = false;
			gamePanel.keyHandler.enter = false;
			guarding = false;
			guardCounter = 0;
//		gamePanel.keyHandler.attack=false;
			spriteCounter++;
			if (spriteCounter > 12) {
				if (spriteNum == 1) {
					spriteNum = 2;
				} else if (spriteNum == 2) {
					spriteNum = 1;
				}
				spriteCounter = 0;
			}
		} else {
			standCounter++;
			if (standCounter == 20) {
				spriteNum = 1;
				standCounter = 0;
			}
			guarding = false;
			guardCounter = 0;
		}
		if (gamePanel.keyHandler.shot == true && projectile.alive == false && shotCounter == 30
				&& projectile.HaveResource(this) == true) {
			// SET DEFAULT COORDINATES, DIRECTION AND USER
			projectile.Set(worldX, worldY, direction, true, this);

			// SUBTRACT MANA OR AMMO
			projectile.SubtractCost(this);

			// ADD IT TO THE LIST
//			gamePanel.projectileList.add(projectile);

			// CHECK VACANCY
			for (int i = 0; i < gamePanel.projectile[1].length; i++) {
				if (gamePanel.projectile[gamePanel.currentMap][i] == null) {
					gamePanel.projectile[gamePanel.currentMap][i] = projectile;
					break;
				}
			}

			shotCounter = 0;
			gamePanel.PlaySE(10);
		}
		if (invincible == true) {
			invincibleCounter++;
			if (invincibleCounter > 120) {
				invincible = false;
				transparent = false;
				invincibleCounter = 0;
			}
		}
		if (shotCounter < 30) {
			shotCounter++;
		}
		if (life > maxLife) {
			life = maxLife;
		}
		if (mana > maxMana) {
			mana = maxMana;
		}
//		if (keyHandler.godModeOn == false) {
//			if (life <= 0) {
//				gamePanel.gameState = gamePanel.gameOverState;
//				gamePanel.ui.commandNum = -1;
//				gamePanel.StopMusic();
//				gamePanel.PlaySE(12);
//			}
//		}
		if (life <= 0) {
			gamePanel.gameState = gamePanel.gameOverState;
			gamePanel.ui.commandNum = -1;
			gamePanel.PlaySE(12);
			gamePanel.StopMusic();
		}

	}

	private void ContactMonster(int i) {
		if (i != 999) {
			if (invincible == false && gamePanel.monster[gamePanel.currentMap][i].dying == false) {
				gamePanel.PlaySE(6);
				int damage = gamePanel.monster[gamePanel.currentMap][i].attack - defence;
				if (damage < 1) {
					damage = 1;
				}
				life -= damage;
				invincible = true;
				transparent = true;
			}
		}
	}

	public void PickUpObject(int i) {
		if (i != 999) {
			// PICKUP ONLY ITEMS
			if (gamePanel.obj[gamePanel.currentMap][i].type == type_pickUp) {
				gamePanel.obj[gamePanel.currentMap][i].Use(this);
				;
				gamePanel.obj[gamePanel.currentMap][i] = null;
			}

			// OBSTACLE
			else if (gamePanel.obj[gamePanel.currentMap][i].type == type_obstacle) {
				if (keyHandler.enter == true) {
					attackCanceled = true;
					gamePanel.obj[gamePanel.currentMap][i].Interact();
				}
			}

			// INVENTORY ITEMS
			else {
				String text;
				if (CanObtainItem(gamePanel.obj[gamePanel.currentMap][i]) == true) {
//					inventory.add(gamePanel.obj[gamePanel.currentMap][i]);
					gamePanel.PlaySE(1);
					text = "Got a " + gamePanel.obj[gamePanel.currentMap][i].name + "!";
				} else {
					text = "You cannot carry any more!";
				}
				gamePanel.ui.AddMessage(text);
				gamePanel.obj[gamePanel.currentMap][i] = null;
			}
		}
	}

	public void EntityCollision(int i) {
		if (i != 999) {
			if (gamePanel.keyHandler.enter == true) {
				attackCanceled = true;
				gamePanel.npc[gamePanel.currentMap][i].Speak();

			}
			/*
			 * else { gamePanel.PlaySE(7); attacking=true; }
			 */
			gamePanel.npc[gamePanel.currentMap][i].Move(direction);
		}
	}

	public void DamageProjectile(int i) {
		if (i != 999) {
			Entity projectile = gamePanel.projectile[gamePanel.currentMap][i];
			projectile.alive = false;
			GenerateParticle(projectile, projectile);
		}
	}

	public void DamageInteractiveTile(int i) {
		if (i != 999 && gamePanel.iTile[gamePanel.currentMap][i].destructible == true
				&& gamePanel.iTile[gamePanel.currentMap][i].IsCorrectItem(this) == true
				&& gamePanel.iTile[gamePanel.currentMap][i].invincible == false) {
			gamePanel.iTile[gamePanel.currentMap][i].PlaySE();
			gamePanel.iTile[gamePanel.currentMap][i].life--;
			gamePanel.iTile[gamePanel.currentMap][i].invincible = true;
			GenerateParticle(gamePanel.iTile[gamePanel.currentMap][i], gamePanel.iTile[gamePanel.currentMap][i]);
			if (gamePanel.iTile[gamePanel.currentMap][i].life == 0) {
				gamePanel.iTile[gamePanel.currentMap][i] = gamePanel.iTile[gamePanel.currentMap][i].GetDestroyedForm();
			}
		}
	}

	public void DamageMonster(int i, Entity attacker, int attack, int knockBackPower) {
		if (i != 999) {
			if (gamePanel.monster[gamePanel.currentMap][i].invincible == false) {
				gamePanel.PlaySE(5);
				if (knockBackPower > 0) {
					KnockBack(gamePanel.monster[gamePanel.currentMap][i], attacker, knockBackPower);
				}
				if (gamePanel.monster[gamePanel.currentMap][i].offBalance == true) {
					attack *= 5;
				}
				int damage = attack - gamePanel.monster[gamePanel.currentMap][i].defence;
				if (damage < 1) {
					damage = 1;
				}
				gamePanel.monster[gamePanel.currentMap][i].life -= damage;
				gamePanel.ui.AddMessage(damage + " damage!");
				gamePanel.monster[gamePanel.currentMap][i].invincible = true;
				gamePanel.monster[gamePanel.currentMap][i].DamageReaction();

				if (gamePanel.monster[gamePanel.currentMap][i].life <= 0) {
					gamePanel.monster[gamePanel.currentMap][i].dying = true;
					gamePanel.ui.AddMessage("Killed the " + gamePanel.monster[gamePanel.currentMap][i].name + "!");
					gamePanel.ui.AddMessage("EXP +  " + gamePanel.monster[gamePanel.currentMap][i].exp + "!");
					exp += gamePanel.monster[gamePanel.currentMap][i].exp;
					CheckLevelUp();
				}
			}
		}
	}

	public void SetDialouge() {
		dialouges[0][0] = "You are level " + level + " now! \n" + "You feel stronger!";
	}

	public void CheckLevelUp() {
		if (exp >= nextLevelExp) {
			level++;
			nextLevelExp = nextLevelExp * 2;
			maxLife += 2;
			strength++;
			dexterity++;
			attack = GetAttack();
			defence = GetDefence();
			gamePanel.PlaySE(8);
			gamePanel.gameState = gamePanel.dialougeState;
			SetDialouge();
			StartDialogue(this, 0);
		}

	}

	public void SelectItem() {
		int itemIndex = gamePanel.ui.GetItemIndexOnSlot(gamePanel.ui.playerSlotCol, gamePanel.ui.playerSlotRow);
		if (itemIndex < inventory.size()) {
			Entity selectedItem = inventory.get(itemIndex);
			if (selectedItem.type == type_sword || selectedItem.type == type_axe || selectedItem.type == type_pickAxe) {
				currentWeapon = selectedItem;
				attack = GetAttack();
				GetPlayerAttackImage();
			}
			if (selectedItem.type == type_shield) {
				currentShield = selectedItem;
				defence = GetDefence();
			}
			if (selectedItem.type == type_light) {
				if (currentLight == selectedItem) {
					currentLight = null;
				} else {
					currentLight = selectedItem;
				}
				light = true;
			}
			if (selectedItem.type == type_consumable) {
				if (selectedItem.Use(this) == true) {
					if (selectedItem.stack > 1) {
						selectedItem.stack--;
					} else {
						inventory.remove(itemIndex);
					}
				}
			}
		}
	}

	public void Draw(Graphics2D g2) {
//		g2.setColor(Color.white);
//		g2.fillRect(x, y, gamePanel.tileSize, gamePanel.tileSize);
		BufferedImage image = null;
		int tempScreenX = screenX;
		int tempScreenY = screenY;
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
			if (guarding == true) {
				image = guarddown;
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
				tempScreenY = screenY - gamePanel.tileSize;
				if (spriteNum == 1) {
					image = attackup1;
				}
				if (spriteNum == 2) {
					image = attackup2;
				}
			}
			if (guarding == true) {
				image = guardup;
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
				tempScreenX = screenX - gamePanel.tileSize;
				if (spriteNum == 1) {
					image = attackleft1;
				}
				if (spriteNum == 2) {
					image = attackleft2;
				}
			}
			if (guarding == true) {
				image = guardleft;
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
			if (guarding == true) {
				image = guardright;
			}
			break;
		}
//		TO CHECK THE COLLISION AREA OF THE PLAYER
//		g2.drawImage(image, screenX, screenY, null);
//		g2.setColor(Color.red);
//		g2.drawRect(	screenX+solidArea.x,screenY+solidArea.y,solidArea.width,solidArea.height);
		if (transparent == true) {
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
		}
		if (drawing == true) {
			g2.drawImage(image, tempScreenX, tempScreenY, null);
		}
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	public int SearchItemInInventory(String itemName) {
		int itemIndex = 999;
		for (int i = 0; i < inventory.size(); i++) {
			if (inventory.get(i).name.equals(itemName)) {
				itemIndex = i;
				break;
			}
		}
		return itemIndex;
	}

	public boolean CanObtainItem(Entity item) {
		boolean canObtain = false;
		Entity newItem = gp.generator.GetObject(item.name);
		// CHECK IF STACKABLE
		if (newItem.stackable == true) {
			int index = SearchItemInInventory(newItem.name);
			if (index != 999) {
				inventory.get(index).stack++;
				canObtain = true;
			} else {// New item so need to check vacancy
				if (inventory.size() != inventorySize) {
					inventory.add(item);
					canObtain = true;
				}
			}
		} else {// NOT STACKABLE so check vacancy
			if (inventory.size() != inventorySize) {
				inventory.add(newItem);
				canObtain = true;
			}
		}
		return canObtain;
	}
}
