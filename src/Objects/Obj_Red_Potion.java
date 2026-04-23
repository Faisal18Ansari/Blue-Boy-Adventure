package Objects;

import Entity.Entity;
import Main.GamePanel;

public class Obj_Red_Potion extends Entity {
	GamePanel gp;
	public static final String objName = "Red Potion";
	public Obj_Red_Potion(GamePanel gp) {
		super(gp);
		this.gp = gp;
		type = type_consumable;
		name = objName;
		value = 5;
		down1 = Setup("/objects/potion_red", gp.tileSize, gp.tileSize);
		description = "[Red Potion] \nHeals your life by " + value + ".";
		price=75;
		stackable=true;
		SetDialogue();
	}

	public void SetDialogue() {
		dialouges[0][0]="You drink the " + name + "! \n" + "Your life has been recovered by	 " + value + ".";
		
	}

	public boolean Use(Entity entity) {
		StartDialogue(this, 0);
		entity.life += value;
		gp.PlaySE(3);
		return true;
	}
}
