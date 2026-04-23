package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Sword_Normal extends Entity {
	public static final String objName = "Normal Sword";
	public Obj_Sword_Normal(GamePanel gp) {
		super(gp);
		type = type_sword;
		name = objName;
		down1 = Setup("/Objects/sword_normal", gp.tileSize, gp.tileSize);
		attackValue = 3;
		description = "[" + name + "]" + "\nIts a normal sword.";
		attackArea.width = 36;
		attackArea.height = 36;
		price=50;
		knockBackPower=4;
		motion1Duration=5;
		motion2Duration=25;
	}

}
