package Monster;

import java.util.Random;

import Data.Progress;
import Entity.Entity;
import Main.GamePanel;
import Objects.Obj_Bronze_Coin;
import Objects.Obj_Heart;
import Objects.Obj_Iron_Door;
import Objects.Obj_Mana_Crystal;

public class Mon_Skeleton_Lord extends Entity {
	GamePanel gp;
	public static final String monName = "Skeleton Lord";

	public Mon_Skeleton_Lord(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_monster;
		name = monName;
		boss = true;
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 50;
		life = maxLife;
		attack = 10;
		defence = 2;
		exp = 50;
		knockBackPower = 5;
//		projectile = new Obj_Rock(gp);
		sleep = true;

		int size = gp.tileSize * 5;
		solidArea.x = 48;
		solidArea.y = 48;
		solidArea.width = size - 48 * 2;
		solidArea.height = size - 48 * 2;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		attackArea.width = 170;
		attackArea.height = 170;
		motion1Duration = 25;
		motion2Duration = 50;
		GetImage();
		GetAttackImage();
		SetDialogue();
	}

	public void GetImage() {
		int i = 5;
		if (inRage == false) {
			down1 = Setup("/Monster/skeletonlord_down_1", gp.tileSize * i, gp.tileSize * i);
			down2 = Setup("/Monster/skeletonlord_down_2", gp.tileSize * i, gp.tileSize * i);
			up1 = Setup("/Monster/skeletonlord_up_1", gp.tileSize * i, gp.tileSize * i);
			up2 = Setup("/Monster/skeletonlord_up_2", gp.tileSize * i, gp.tileSize * i);
			left1 = Setup("/Monster/skeletonlord_left_1", gp.tileSize * i, gp.tileSize * i);
			left2 = Setup("/Monster/skeletonlord_left_2", gp.tileSize * i, gp.tileSize * i);
			right1 = Setup("/Monster/skeletonlord_right_1", gp.tileSize * i, gp.tileSize * i);
			right2 = Setup("/Monster/skeletonlord_right_2", gp.tileSize * i, gp.tileSize * i);
		} else {
			down1 = Setup("/Monster/skeletonlord_phase2_down_1", gp.tileSize * i, gp.tileSize * i);
			down2 = Setup("/Monster/skeletonlord_phase2_down_2", gp.tileSize * i, gp.tileSize * i);
			up1 = Setup("/Monster/skeletonlord_phase2_up_1", gp.tileSize * i, gp.tileSize * i);
			up2 = Setup("/Monster/skeletonlord_phase2_up_2", gp.tileSize * i, gp.tileSize * i);
			left1 = Setup("/Monster/skeletonlord_phase2_left_1", gp.tileSize * i, gp.tileSize * i);
			left2 = Setup("/Monster/skeletonlord_phase2_left_2", gp.tileSize * i, gp.tileSize * i);
			right1 = Setup("/Monster/skeletonlord_phase2_right_1", gp.tileSize * i, gp.tileSize * i);
			right2 = Setup("/Monster/skeletonlord_phase2_right_2", gp.tileSize * i, gp.tileSize * i);
		}
	}

	public void GetAttackImage() {
		int i = 5;
		if (inRage == false) {
			attackup1 = Setup("/Monster/skeletonlord_attack_up_1", gp.tileSize * i, gp.tileSize * 2 * i);
			attackup2 = Setup("/Monster/skeletonlord_attack_up_2", gp.tileSize * i, gp.tileSize * 2 * i);
			attackdown1 = Setup("/Monster/skeletonlord_attack_down_1", gp.tileSize * i, gp.tileSize * 2 * i);
			attackdown2 = Setup("/Monster/skeletonlord_attack_down_2", gp.tileSize * i, gp.tileSize * 2 * i);
			attackleft1 = Setup("/Monster/skeletonlord_attack_left_1", gp.tileSize * i * 2, gp.tileSize * i);
			attackleft2 = Setup("/Monster/skeletonlord_attack_left_2", gp.tileSize * i * 2, gp.tileSize * i);
			attackright1 = Setup("/Monster/skeletonlord_attack_right_1", gp.tileSize * i * 2, gp.tileSize * i);
			attackright2 = Setup("/Monster/skeletonlord_attack_right_2", gp.tileSize * i * 2, gp.tileSize * i);
		} else {
			attackup1 = Setup("/Monster/skeletonlord_phase2_attack_up_1", gp.tileSize * i, gp.tileSize * 2 * i);
			attackup2 = Setup("/Monster/skeletonlord_phase2_attack_up_2", gp.tileSize * i, gp.tileSize * 2 * i);
			attackdown1 = Setup("/Monster/skeletonlord_phase2_attack_down_1", gp.tileSize * i, gp.tileSize * 2 * i);
			attackdown2 = Setup("/Monster/skeletonlord_phase2_attack_down_2", gp.tileSize * i, gp.tileSize * 2 * i);
			attackleft1 = Setup("/Monster/skeletonlord_phase2_attack_left_1", gp.tileSize * i * 2, gp.tileSize * i);
			attackleft2 = Setup("/Monster/skeletonlord_phase2_attack_left_2", gp.tileSize * i * 2, gp.tileSize * i);
			attackright1 = Setup("/Monster/skeletonlord_phase2_attack_right_1", gp.tileSize * i * 2, gp.tileSize * i);
			attackright2 = Setup("/Monster/skeletonlord_phase2_attack_right_2", gp.tileSize * i * 2, gp.tileSize * i);
		}
	}

	public void SetDialogue() {
		dialouges[0][0] = "You are not prepared to face me!";
		dialouges[0][1] = "I will crush you!";
		dialouges[0][2] = "Feel my wrath!";
	}

	public void SetAction() {
		if (inRage == false && life < maxLife / 2) {
			inRage = true;
			GetImage();
			GetAttackImage();
			defaultSpeed += 1;
			speed = defaultSpeed;
			attack += 5;

		}
		if (GetTileDistance(gp.player) < 10) {

			MoveTowardPlayer(60);

		} else {

			// GET A RANDOM DIRECTION
			GetRandomDirection(120);
		}
		if (attacking == false) {
			// CHECK IF IT'S ATTACKING
			IsAttack(60, gp.tileSize * 7, gp.tileSize * 5);
		}

	}

	public void DamageReaction() {
		actionLockCounter = 0;

	}

	public void CheckDrop() {
		gp.bossBattle = false;
		Progress.skeletonLordDefeated = true;
//		RESTORE THE PREVIOUS BACKGROUND MUSIC
		gp.StopMusic();
		gp.PlayMusic(19);

		// REMOVE THE IRON DOOR
		for (int i = 0; i < gp.obj[1].length; i++) {
			if (gp.obj[gp.currentMap][i] != null) {
				if (gp.obj[gp.currentMap][i].name.equals(Obj_Iron_Door.objName)) {
					gp.PlaySE(21);
					gp.obj[gp.currentMap][i] = null;
					break;
				}
			}
		}

		// CAST A DIE
		int i = new Random().nextInt(100) + 1;

		// SET THE MONSTER DROP
		if (i < 50) {
			DropItem(new Obj_Bronze_Coin(gp));
		}
		if (i > 50 && i < 75) {
			DropItem(new Obj_Heart(gp));
		}
		if (i >= 75 && i < 100) {
			DropItem(new Obj_Mana_Crystal(gp));
		}
	}
}
