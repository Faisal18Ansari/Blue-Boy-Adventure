package Monster;

import java.util.Random;

import Entity.Entity;
import Main.GamePanel;
import Objects.Obj_Bronze_Coin;
import Objects.Obj_Heart;
import Objects.Obj_Mana_Crystal;
import Objects.Obj_Rock;

public class Mon_Slime extends Entity {
	GamePanel gp;

	public Mon_Slime(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_monster;
		name = "Green Slime";
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 4;
		life = maxLife;
		attack = 5;
		defence = 0;
		exp = 2;
		projectile = new Obj_Rock(gp);

		solidArea.x = 3;
		solidArea.y = 18;
		solidArea.width = 42;
		solidArea.height = 30;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		GetImage();
	}

	public void GetImage() {
		down1 = Setup("/Monster/greenslime_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/Monster/greenslime_down_2", gp.tileSize, gp.tileSize);
		up1 = Setup("/Monster/greenslime_down_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/Monster/greenslime_down_2", gp.tileSize, gp.tileSize);
		left1 = Setup("/Monster/greenslime_down_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/Monster/greenslime_down_2", gp.tileSize, gp.tileSize);
		right1 = Setup("/Monster/greenslime_down_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/Monster/greenslime_down_2", gp.tileSize, gp.tileSize);
	}

	public void SetAction() {
		if (onPath == true) {
			// CHECK IF IT'S TIME TO STOP CHASING
			CheckStopChasing(gp.player, 20, 100);
			// SEARCH THE WAY TO GO
			SearchPath(GetGoalCol(gp.player), GetGoalRow(gp.player));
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
