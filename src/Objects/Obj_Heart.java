package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Heart extends Entity {
	GamePanel gp;
	public static final String objName = "Heart";
	public Obj_Heart(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_pickUp;
		value = 2;
		down1 = Setup("/Objects/heart_full", gp.tileSize, gp.tileSize);
		name = objName;
		image = Setup("/Objects/heart_blank", gp.tileSize, gp.tileSize);
		image1 = Setup("/Objects/heart_full", gp.tileSize, gp.tileSize);
		image2 = Setup("/Objects/heart_half", gp.tileSize, gp.tileSize);

	}

	public boolean Use(Entity entity) {
		gp.PlaySE(3);
		gp.ui.AddMessage("Life + " + value);
		entity.life += value;
		return true;
	}
}
