package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Shield_Wood extends Entity {
	public static final String objName = "Wood Shield";
	public Obj_Shield_Wood(GamePanel gp) {
		super(gp);
		type = type_shield;
		name = objName;
		down1 = Setup("/Objects/shield_wood", gp.tileSize, gp.tileSize);
		defenceValue = 30;
		description = "[" + name + "]" + "\nMade by wood.";
		price=40;
	}

}
