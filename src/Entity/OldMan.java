package Entity;

import java.awt.Rectangle;
import java.util.Random;

import Main.GamePanel;

public class OldMan extends Entity {

	public OldMan(GamePanel gp) {
		super(gp);
		direction = "down";
		speed = 2;
		solidArea=new Rectangle();
		solidArea.x=8;
		solidArea.y=16;
		solidAreaDefaultX=solidArea.x;
		solidAreaDefaultY=solidArea.y;
		solidArea.width=30;
		solidArea.height=30;
		dialougeSet = -1;
		getOldImage();
		SetDialouge();
		

	}

	public void SetDialouge() {
		dialouges[0][0] = "Hello Lad";
		dialouges[0][1] = "So you've come to this island to \nfind the treasure?";
		dialouges[0][2] = "I used to be a great adventurer back in the day, \nbut now I am too old for that kind of stuff.";
		dialouges[0][3] = "Well Good luck on your adventure, \nand if you need any help, just ask.";

		dialouges[1][0] = "If you become tired, you can rest at the \nhotspring.";
		dialouges[1][1] = "Howeve, the monsters might reappear after you rest, \nso be careful.";
		dialouges[1][2] = "In any case, don't push yourself too \nhard.";

		dialouges[2][0] = "I wonder how to open that door...";
	}

	public void getOldImage() {
		up1 = Setup("/NPC/oldman_up_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/NPC/oldman_up_2", gp.tileSize, gp.tileSize);
		down1 = Setup("/NPC/oldman_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/NPC/oldman_down_2", gp.tileSize, gp.tileSize);
		left1 = Setup("/NPC/oldman_left_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/NPC/oldman_left_2", gp.tileSize, gp.tileSize);
		right1 = Setup("/NPC/oldman_right_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/NPC/oldman_right_2", gp.tileSize, gp.tileSize);

	}

	public void SetAction() {
		if (onPath == true) {
//			int goalCol = 12;
//			int goalRow = 9;
			int goalCol = (gp.player.worldX + gp.player.solidArea.x) / gp.tileSize;
			int goalRow = (gp.player.worldY + gp.player.solidArea.y) / gp.tileSize;
			SearchPath(goalCol, goalRow);
		} else {
			actionLockCounter++;
			if (actionLockCounter == 120) {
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
	}

	public void Speak() {
		FacePlayerWhileSpeaking();
		StartDialogue(this, dialougeSet);
//		onPath = true;
		dialougeSet++;
		if(dialouges[dialougeSet][0]==null) {
//			dialougeSet = 0;
			dialougeSet--;
		}
	}

}
