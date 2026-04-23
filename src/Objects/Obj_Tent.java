package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Tent extends Entity {
	GamePanel gp;
	public static final String objName = "Tent";
	public Obj_Tent(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_consumable;
		name = objName;
		down1 = Setup("/Objects/tent", gp.tileSize, gp.tileSize);
		description = "[" + name + "]" + "\nYou can sleep until \nnext morning";
		price = 200;
		stackable = true;
	}

	public boolean Use(Entity entity) {
		// Check if it's night time
		if (gp.eManager.light.dayState != gp.eManager.light.night) {
			// Show warning message in dialogue box
			gp.ui.currentDialouge = "CANNOT USE THIS ITEM\nRIGHT NOW";
			gp.gameState = gp.dialougeState;
			return false;
		}
		
		// Only allow sleeping at night
		gp.gameState = gp.sleepState;
		gp.PlaySE(14);
		gp.player.life = gp.player.maxLife;
		gp.player.mana = gp.player.maxMana;
		gp.player.GetSleepingImage(down1);
		return true;
	}

}
