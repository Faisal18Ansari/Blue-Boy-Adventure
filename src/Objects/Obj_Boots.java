package Objects;

import Entity.Entity;

import Main.GamePanel;

public class Obj_Boots extends Entity {
	public static final String objName = "Boots";
	public Obj_Boots(GamePanel gp) {
		super(gp);
		name = objName;
		down1 = Setup("/Objects/boots", gp.tileSize, gp.tileSize);
		collision = true;
		price=65;
	}

}
