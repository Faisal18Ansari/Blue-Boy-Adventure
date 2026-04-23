package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Bronze_Coin extends Entity {
	GamePanel gp;
	public static final String objName = "Bronze Coin";
	public Obj_Bronze_Coin(GamePanel gp) {
		super(gp);
		this.gp = gp;
		name = objName;
		value = 1;
		type = type_pickUp;
		down1 = Setup("/Objects/coin_bronze", gp.tileSize, gp.tileSize);
	}

	public boolean Use(Entity entity) {
		gp.PlaySE(1);
		gp.ui.AddMessage("Coin + " + value);
		gp.player.coin += value;
		return true;
	}

}
