package Main;

import Entity.Entity;
import Objects.Obj_Axe;
import Objects.Obj_Blue_Shield;
import Objects.Obj_Boots;
import Objects.Obj_Bronze_Coin;
import Objects.Obj_Chest;
import Objects.Obj_Door;
import Objects.Obj_FireBall;
import Objects.Obj_Heart;
import Objects.Obj_Iron_Door;
import Objects.Obj_Key;
import Objects.Obj_Lantern;
import Objects.Obj_Mana_Crystal;
import Objects.Obj_PickAxe;
import Objects.Obj_Red_Potion;
import Objects.Obj_Rock;
import Objects.Obj_Shield_Wood;
import Objects.Obj_Sword_Normal;
import Objects.Obj_Tent;

public class EntityGenerator {
	GamePanel gp;

	public EntityGenerator(GamePanel gp) {
		this.gp = gp;
	}

	public Entity GetObject(String itemName) {
		Entity obj = null;
		switch (itemName) {
		case Obj_Iron_Door.objName:
			obj = new Obj_Iron_Door(gp);
			break;
		case Obj_PickAxe.objName:
			obj = new Obj_PickAxe(gp);
			break;
		case Obj_Axe.objName:
			obj = new Obj_Axe(gp);
			break;
		case Obj_Boots.objName:
			obj = new Obj_Boots(gp);
			break;
		case Obj_Key.objName:
			obj = new Obj_Key(gp);
			break;
		case Obj_Lantern.objName:
			obj = new Obj_Lantern(gp);
			break;
		case Obj_Red_Potion.objName:
			obj = new Obj_Red_Potion(gp);
			break;
		case Obj_Blue_Shield.objName:
			obj = new Obj_Blue_Shield(gp);
			break;
		case Obj_Shield_Wood.objName:
			obj = new Obj_Shield_Wood(gp);
			break;
		case Obj_Sword_Normal.objName:
			obj = new Obj_Sword_Normal(gp);
			break;
		case Obj_Tent.objName:
			obj = new Obj_Tent(gp);
			break;
		case Obj_Door.objName:
			obj = new Obj_Door(gp);
			break;
		case Obj_Chest.objName:
			obj = new Obj_Chest(gp);
			break;
		case Obj_Bronze_Coin.objName:
			obj = new Obj_Bronze_Coin(gp);
			break;
		case Obj_FireBall.objName:
			obj = new Obj_FireBall(gp);
			break;
		case Obj_Heart.objName:
			obj = new Obj_Heart(gp);
			break;
		case Obj_Mana_Crystal.objName:
			obj = new Obj_Mana_Crystal(gp);
			break;
		case Obj_Rock.objName:
			obj = new Obj_Rock(gp);
			break;
		}
		return obj;
	}
}
