package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Key extends Entity {
	GamePanel gp;
	public static final String objName = "Key";
	public Obj_Key(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_consumable;
		name = objName;
		down1 = Setup("/Objects/key", gp.tileSize, gp.tileSize);
		description = "[" + name + "]" + "\nIt opens a door.";
		price = 125;
		stackable = true;
		SetDialogue();
	}

	public void SetDialogue() {
		dialouges[0][0] = "You use the " + name + " and opened the Door!";

		dialouges[1][0] = "This is not the place to use the " + name + "!";

	}

	public boolean Use(Entity entity) {
		int objIndex = GetDetected(entity, gp.obj, "Door");
		if (objIndex != 999) {
			StartDialogue(this, 0);
			gp.PlaySE(4);
			gp.obj[gp.currentMap][objIndex] = null;
			return true;
		} else {
			StartDialogue(this, 1);
			return false;
		}
	}
}
