package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Lantern extends Entity {
	public static final String objName = "Lantern";
	public Obj_Lantern(GamePanel gp) {
		super(gp);
		type = type_light;
		name = objName;
		down1 = Setup("/objects/lantern", gp.tileSize, gp.tileSize);
		description = "[Lantern] \nIlluminates your \nsurroundings.";
		price = 150;
		lightRadius = 250;

	}

}
