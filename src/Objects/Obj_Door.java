package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Door extends Entity {
	GamePanel gp;
	public static final String objName = "Door";
	public Obj_Door(GamePanel gp) {
		super(gp);
		this.gp=gp;
		type=type_obstacle;
		name = objName;
		down1 = Setup("/Objects/door", gp.tileSize, gp.tileSize);

		collision = true;
		solidArea.x = 0;
		solidArea.y = 16;
		solidArea.width = 48;
		solidArea.height = 32;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		SetDialogue();
	}
	public void SetDialogue() {
		dialouges[0][0]="You need a Key to open this.";
		
	}
	public void Interact() {
		StartDialogue(this,0);
	}

}
