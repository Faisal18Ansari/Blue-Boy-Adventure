package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Blue_Heart extends Entity {
	GamePanel gp;
	public static final String objName = "Blue Heart";

	public Obj_Blue_Heart(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_pickUp;
		name = objName;
		down1 = Setup("/Objects/blueheart", gp.tileSize, gp.tileSize);
		SetDialogues();
	}

	public void SetDialogues() {
		dialouges[0][0] = "You pick up a beautiful blue gem.";
		dialouges[0][1] = "You find the Blue Heart, the legendary treasure!";
	}

	public boolean Use(Entity entity) {
		gp.gameState = gp.cutsceneState;
		gp.cManager.sceneNum = gp.cManager.ending;
		return true;
	}
}
