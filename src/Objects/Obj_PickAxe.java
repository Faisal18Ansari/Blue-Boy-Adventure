package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_PickAxe extends Entity {
	public static final String objName = "Pickaxe";

	public Obj_PickAxe(GamePanel gp) {
		super(gp);
		type = type_pickAxe;
		name = objName;
		down1 = Setup("/Objects/pickaxe", gp.tileSize, gp.tileSize);
		attackValue = 2;
		description = "[" + name + "]" + "\nCan be used to mine \nores and rocks";
		attackArea.width = 30;
		attackArea.height = 30;
		price = 75;
		knockBackPower = 10;
		motion1Duration = 10;
		motion2Duration = 20;
	}
}
