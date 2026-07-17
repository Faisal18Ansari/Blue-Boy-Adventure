package Monster;

import java.util.Random;

import Data.Progress;
import Entity.Entity;
import Main.GamePanel;
import Objects.Obj_Bronze_Coin;
import Objects.Obj_Heart;
import Objects.Obj_Mana_Crystal;
import Objects.Obj_Rock;

public class Mon_Orc extends Entity {
	GamePanel gp;

	public Mon_Orc(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_monster;
		name = "Orc";
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 10;
		life = maxLife;
		attack = 8;
		defence = 2;
		exp = 10;
		knockBackPower = 5;
//		projectile = new Obj_Rock(gp);

		solidArea.x = 4;
		solidArea.y = 4;
		solidArea.width = 40;
		solidArea.height = 44;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		attackArea.width = 48;
		attackArea.height = 48;
		motion1Duration = 40;
		motion2Duration = 85;
		GetImage();
		GetAttackImage();
	}

	public void GetImage() {
		down1 = Setup("/Monster/orc_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/Monster/orc_down_2", gp.tileSize, gp.tileSize);
		up1 = Setup("/Monster/orc_up_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/Monster/orc_up_2", gp.tileSize, gp.tileSize);
		left1 = Setup("/Monster/orc_left_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/Monster/orc_left_2", gp.tileSize, gp.tileSize);
		right1 = Setup("/Monster/orc_right_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/Monster/orc_right_2", gp.tileSize, gp.tileSize);
	}

	public void GetAttackImage() {
		attackup1 = Setup("/Monster/orc_attack_up_1", gp.tileSize, gp.tileSize * 2);
		attackup2 = Setup("/Monster/orc_attack_up_2", gp.tileSize, gp.tileSize * 2);
		attackdown1 = Setup("/Monster/orc_attack_down_1", gp.tileSize, gp.tileSize * 2);
		attackdown2 = Setup("/Monster/orc_attack_down_2", gp.tileSize, gp.tileSize * 2);
		attackleft1 = Setup("/Monster/orc_attack_left_1", gp.tileSize * 2, gp.tileSize);
		attackleft2 = Setup("/Monster/orc_attack_left_2", gp.tileSize * 2, gp.tileSize);
		attackright1 = Setup("/Monster/orc_attack_right_1", gp.tileSize * 2, gp.tileSize);
		attackright2 = Setup("/Monster/orc_attack_right_2", gp.tileSize * 2, gp.tileSize);
	}

	public void SetAction() {
		if (onPath == true) {
			// CHECK IF IT'S TIME TO STOP CHASING
			CheckStopChasing(gp.player, 20, 100);
			// SEARCH THE WAY TO GO
			SearchPath(GetGoalCol(gp.player), GetGoalRow(gp.player));
			// CHECK IF IT'S ATTACKING
			IsAttack(30, gp.tileSize*4, gp.tileSize);
		} else {

			// CHECK IF IT STARTS CHASING
			CheckStartChasing(gp.player, 5, 100);
			// GET A RANDOM DIRECTION
			GetRandomDirection(120);
		}

	}

	public void DamageReaction() {
		actionLockCounter = 0;
//		if (gp.player.direction == "down") {
//			direction = "up";
//		} else if (gp.player.direction == "up") {
//			direction = "down";
//		} else if (gp.player.direction == "left") {
//			direction = "right";
//		} else if (gp.player.direction == "right") {
//			direction = "left";
//		}
		onPath = true;

	}

	public void CheckDrop() {
		if (boss) {
			Progress.skeletonLordDefeated = true;
			gp.bossBattle = false;
			gp.StopMusic();
			gp.PlayMusic(19);
			// Removed door logic for brevity, keep your door logic in Skeleton Lord's specific class!
		}

		// Calculate base roll (1 to 100)
		int baseRoll = new Random().nextInt(100) + 1;
		
		// Apply Thief loot modifier. 
		// If modifier is 2.5f, a roll of 50 becomes 50 + (10 * 1.5) = 65.
		int i = (int)(baseRoll + (10 * (gp.player.lootModifier - 1.0f))); 

		// SET THE MONSTER DROP
		if (i < 50) {
			DropItem(new Objects.Obj_Bronze_Coin(gp));
		}
		if (i >= 50 && i < 75) {
			DropItem(new Objects.Obj_Heart(gp));
		}
		if (i >= 75) { 
			DropItem(new Objects.Obj_Mana_Crystal(gp));
		}
	}
}
