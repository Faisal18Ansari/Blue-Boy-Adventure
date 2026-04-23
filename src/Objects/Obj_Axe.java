package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Axe extends Entity {
	public static final String objName = "WoodCutter Axe";
	public Obj_Axe(GamePanel gp) {
		super(gp);
		type = type_axe;
		name = objName;
		down1 = Setup("/Objects/axe", gp.tileSize, gp.tileSize);
		attackValue = 4;
		description = "[" + name + "]" + "\nA bit rusty but can still\ncut a tree";
		attackArea.width = 30;
		attackArea.height = 30;
		price=50;
		knockBackPower=7;
		motion1Duration=20;
		motion2Duration=40;
	}

}
