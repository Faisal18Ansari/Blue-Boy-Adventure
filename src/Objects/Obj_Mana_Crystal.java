package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Mana_Crystal extends Entity {
	GamePanel gp;
	public static final String objName = "Mana Crystal";
	public Obj_Mana_Crystal(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_pickUp;
		value = 1;
		down1 = Setup("/Objects/manacrystal_full", gp.tileSize, gp.tileSize);
		name = objName;
		image1 = Setup("/Objects/manacrystal_full", gp.tileSize, gp.tileSize);
		image2 = Setup("/Objects/manacrystal_blank", gp.tileSize, gp.tileSize);

	}

	public boolean Use(Entity entity) {
		gp.PlaySE(3);
		gp.ui.AddMessage("Mana + " + value);
		entity.mana += value;
		return true;
	}

}
