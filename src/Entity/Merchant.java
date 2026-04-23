package Entity;

import Main.GamePanel;
import Objects.Obj_Axe;
import Objects.Obj_Blue_Shield;
import Objects.Obj_Boots;
import Objects.Obj_Key;
import Objects.Obj_Red_Potion;
import Objects.Obj_Sword_Normal;

public class Merchant extends Entity {
	public Merchant(GamePanel gp) {
		super(gp);
		direction = "down";
		speed = 1;
		getOldImage();
		Dialouge();
		SetItems();
	}

	public void Dialouge() {
		dialouges[0][0] = "He He, so you have found me. \nI have some GOOD stuff. \nDo you want to trade?";
		dialouges[1][0] = "Come again, hehe";
		dialouges[2][0] = "Your need more money to buy this.";
		dialouges[3][0] = "You cannot carry any more items!";
		dialouges[4][0] = "You cannot sell an equipped item!";
	}

	public void getOldImage() {
		up1 = Setup("/NPC/merchant_down_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/NPC/merchant_down_2", gp.tileSize, gp.tileSize);
		down1 = Setup("/NPC/merchant_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/NPC/merchant_down_2", gp.tileSize, gp.tileSize);
		left1 = Setup("/NPC/merchant_down_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/NPC/merchant_down_2", gp.tileSize, gp.tileSize);
		right1 = Setup("/NPC/merchant_down_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/NPC/merchant_down_2", gp.tileSize, gp.tileSize);

	}

	public void SetItems() {
		inventory.add(new Obj_Red_Potion(gp));
		inventory.add(new Obj_Boots(gp));
		inventory.add(new Obj_Blue_Shield(gp));
		inventory.add(new Obj_Axe(gp));
		inventory.add(new Obj_Key(gp));
		inventory.add(new Obj_Sword_Normal(gp));
	}

	public void Speak() {
		FacePlayerWhileSpeaking();
		gp.gameState = gp.tradeState;
		gp.ui.npc = this;
	}
}
