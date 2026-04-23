package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Chest extends Entity {
	GamePanel gp;
	public static final String objName = "Chest";
	public Obj_Chest(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_obstacle;
		name = objName;
		image1 = Setup("/Objects/chest", gp.tileSize, gp.tileSize);
		image2 = Setup("/Objects/chest_opened", gp.tileSize, gp.tileSize);
		down1 = image1;
		collision = true;
		solidArea.x = 4;
		solidArea.y = 16;
		solidArea.width = 40;
		solidArea.height = 32;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
	}

	public void SetLoot(Entity loot) {
		this.loot = loot;
		SetDialouge();
	}

	public void SetDialouge() {
		dialouges[0][0] = "You open the chest and find a " + loot.name + "!\n...But you cannot carry any more!";
		dialouges[1][0] = "You open the chest and find a " + loot.name + "!\nYou obtain the " + loot.name + "!";
		dialouges[2][0] = "It's Empty";
	}

	public void Interact() {
		if (opened == false) {
			gp.PlaySE(4);
			StringBuilder sb = new StringBuilder();
			if (gp.player.CanObtainItem(loot) == false) {
				StartDialogue(this, 0);
			} else {
				StartDialogue(this, 1);
				down1 = image2;
				opened = true;
			}
		} else {
			StartDialogue(this, 2);
		}
	}
}
