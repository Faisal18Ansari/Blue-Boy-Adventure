package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Blue_Shield extends Entity {
	public static final String objName = "Blue Shield";
	public Obj_Blue_Shield(GamePanel gp) {
		super(gp);
		type = type_shield;
		name = objName;
		down1 = Setup("/Objects/shield_blue", gp.tileSize, gp.tileSize);
		defenceValue = 4;
		description = "[" + name + "]" + "\nA blue diamond shield.";
		price=100;
	}
}