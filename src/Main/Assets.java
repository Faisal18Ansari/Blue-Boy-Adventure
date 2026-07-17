package Main;

import Data.Progress;
import Entity.BigRock;
import Entity.Merchant;
import Entity.OldMan;
import Interactives.I_DestructibleWall;
import Interactives.I_DryTree;
import Interactives.I_MetalPlate;
import Monster.Mon_Bat;
import Monster.Mon_Orc;
import Monster.Mon_Skeleton_Lord;
import Monster.Mon_Slime;
import Monster.Mon_Slime_Red;
import Objects.Obj_Axe;
import Objects.Obj_Blue_Heart;
import Objects.Obj_Blue_Shield;
import Objects.Obj_Boots;
import Objects.Obj_Bronze_Coin;
import Objects.Obj_Chest;
import Objects.Obj_Door;
import Objects.Obj_Heart;
import Objects.Obj_Iron_Door;
import Objects.Obj_Key;
import Objects.Obj_Lantern;
import Objects.Obj_Mana_Crystal;
import Objects.Obj_PickAxe;
import Objects.Obj_Red_Potion;
import Objects.Obj_Tent;

public class Assets {
	GamePanel gp;

	public Assets(GamePanel gp) {
		this.gp = gp;
	}

	public void SetObject() {
		int mapNum = 0;
		int i = 0;

		gp.obj[mapNum][i] = new Obj_Key(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 25;
		gp.obj[mapNum][i].worldY = gp.tileSize * 19;
		i++;

		gp.obj[mapNum][i] = new Obj_Tent(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 19;
		gp.obj[mapNum][i].worldY = gp.tileSize * 20;
		i++;

		gp.obj[mapNum][i] = new Obj_Key(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 25;
		gp.obj[mapNum][i].worldY = gp.tileSize * 20;
		i++;

		gp.obj[mapNum][i] = new Obj_Bronze_Coin(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 25;
		gp.obj[mapNum][i].worldY = gp.tileSize * 23;
		i++;

		gp.obj[mapNum][i] = new Obj_Bronze_Coin(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 26;
		gp.obj[mapNum][i].worldY = gp.tileSize * 21;
		i++;

		gp.obj[mapNum][i] = new Obj_Axe(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 33;
		gp.obj[mapNum][i].worldY = gp.tileSize * 21;
		i++;
		gp.obj[mapNum][i] = new Obj_Blue_Shield(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 36;
		gp.obj[mapNum][i].worldY = gp.tileSize * 21;
		i++;

		gp.obj[mapNum][i] = new Obj_Red_Potion(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 22;
		gp.obj[mapNum][i].worldY = gp.tileSize * 27;
		i++;

		gp.obj[mapNum][i] = new Obj_Red_Potion(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 22;
		gp.obj[mapNum][i].worldY = gp.tileSize * 25;
		i++;

		gp.obj[mapNum][i] = new Obj_Heart(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 22;
		gp.obj[mapNum][i].worldY = gp.tileSize * 29;
		i++;

		gp.obj[mapNum][i] = new Obj_Mana_Crystal(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 22;
		gp.obj[mapNum][i].worldY = gp.tileSize * 31;
		i++;

		gp.obj[mapNum][i] = new Obj_Mana_Crystal(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 22;
		gp.obj[mapNum][i].worldY = gp.tileSize * 31;
		i++;

		gp.obj[mapNum][i] = new Obj_Door(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 14;
		gp.obj[mapNum][i].worldY = gp.tileSize * 28;
		i++;

		gp.obj[mapNum][i] = new Obj_Door(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 12;
		gp.obj[mapNum][i].worldY = gp.tileSize * 12;
		i++;

		mapNum = 2;
		i = 0;
		gp.obj[mapNum][i] = new Obj_Chest(gp);
		gp.obj[mapNum][i].SetLoot(new Obj_PickAxe(gp));
		gp.obj[mapNum][i].worldX = gp.tileSize * 40;
		gp.obj[mapNum][i].worldY = gp.tileSize * 41;
		i++;
		gp.obj[mapNum][i] = new Obj_Chest(gp);
		gp.obj[mapNum][i].SetLoot(new Obj_Boots(gp));
		gp.obj[mapNum][i].worldX = gp.tileSize * 13;
		gp.obj[mapNum][i].worldY = gp.tileSize * 16;
		i++;
		gp.obj[mapNum][i] = new Obj_Chest(gp);
		gp.obj[mapNum][i].SetLoot(new Obj_Red_Potion(gp));
		gp.obj[mapNum][i].worldX = gp.tileSize * 26;
		gp.obj[mapNum][i].worldY = gp.tileSize * 34;
		i++;
		gp.obj[mapNum][i] = new Obj_Chest(gp);
		gp.obj[mapNum][i].SetLoot(new Obj_Bronze_Coin(gp));
		gp.obj[mapNum][i].worldX = gp.tileSize * 27;
		gp.obj[mapNum][i].worldY = gp.tileSize * 15;
		i++;
		gp.obj[mapNum][i] = new Obj_Iron_Door(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 18;
		gp.obj[mapNum][i].worldY = gp.tileSize * 23;
		i++;

		mapNum = 3;
		i = 0;
		gp.obj[mapNum][i] = new Obj_Iron_Door(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 25;
		gp.obj[mapNum][i].worldY = gp.tileSize * 15;
		i++;
		
		gp.obj[mapNum][i] = new Obj_Blue_Heart(gp);
		gp.obj[mapNum][i].worldX = gp.tileSize * 25;
		gp.obj[mapNum][i].worldY = gp.tileSize * 8;
		i++;
	}

	public void SetNpc() {
		int mapNum = 0;
		int i = 0;
		gp.npc[mapNum][i] = new OldMan(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 21;
		gp.npc[mapNum][i].worldY = gp.tileSize * 21;
		i++;

		gp.npc[mapNum][i] = new OldMan(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 40;
		gp.npc[mapNum][i].worldY = gp.tileSize * 10;
		i++;

		// HUT MERCHANT
		mapNum = 1;
		i = 0;
		gp.npc[mapNum][i] = new Merchant(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 12;
		gp.npc[mapNum][i].worldY = gp.tileSize * 7;
		i++;

		// DUNGEON ROCKS
		mapNum = 2;
		i = 0;
		gp.npc[mapNum][i] = new BigRock(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 20;
		gp.npc[mapNum][i].worldY = gp.tileSize * 25;
		i++;
		gp.npc[mapNum][i] = new BigRock(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 11;
		gp.npc[mapNum][i].worldY = gp.tileSize * 18;
		i++;
		gp.npc[mapNum][i] = new BigRock(gp);
		gp.npc[mapNum][i].worldX = gp.tileSize * 23;
		gp.npc[mapNum][i].worldY = gp.tileSize * 14;
		i++;
	}

	public void SetMonster() {
		int mapNum = 0;
		int i = 0;
		gp.monster[mapNum][i] = new Mon_Slime(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 21;
		gp.monster[mapNum][i].worldY = gp.tileSize * 38;
		i++;
		gp.monster[mapNum][i] = new Mon_Slime(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 23;
		gp.monster[mapNum][i].worldY = gp.tileSize * 42;
		i++;
		gp.monster[mapNum][i] = new Mon_Slime(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 24;
		gp.monster[mapNum][i].worldY = gp.tileSize * 37;
		i++;
		gp.monster[mapNum][i] = new Mon_Slime_Red(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 38;
		gp.monster[mapNum][i].worldY = gp.tileSize * 42;
		i++;
		gp.monster[mapNum][i] = new Mon_Slime_Red(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 38;
		gp.monster[mapNum][i].worldY = gp.tileSize * 39;
		i++;
		gp.monster[mapNum][i] = new Mon_Orc(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 12;
		gp.monster[mapNum][i].worldY = gp.tileSize * 33;
		i++;

		mapNum = 2;
		i=0;
		gp.monster[mapNum][i] = new Mon_Bat(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 34;
		gp.monster[mapNum][i].worldY = gp.tileSize * 39;
		i++;
		gp.monster[mapNum][i] = new Mon_Bat(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 36;
		gp.monster[mapNum][i].worldY = gp.tileSize * 25;
		i++;
		gp.monster[mapNum][i] = new Mon_Bat(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 28;
		gp.monster[mapNum][i].worldY = gp.tileSize * 33;
		i++;
		gp.monster[mapNum][i] = new Mon_Bat(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 39;
		gp.monster[mapNum][i].worldY = gp.tileSize * 26;
		i++;
		gp.monster[mapNum][i] = new Mon_Bat(gp);
		gp.monster[mapNum][i].worldX = gp.tileSize * 10;
		gp.monster[mapNum][i].worldY = gp.tileSize * 19;
		i++;

		mapNum = 3;
		i++;
		if (Progress.skeletonLordDefeated == false ) {

			gp.monster[mapNum][i] = new Mon_Skeleton_Lord(gp);
			gp.monster[mapNum][i].worldX = gp.tileSize * 23;
			gp.monster[mapNum][i].worldY = gp.tileSize * 16;
			i++;
		}
	}

	public void SetInteractiveTile() {
		int mapNum = 0;
		int i = 0;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 27, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 28, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 29, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 30, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 31, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 32, 12);
		i++;
		gp.iTile[mapNum][i] = new I_DryTree(gp, 33, 12);
		i++;

		mapNum = 2;
		i = 0;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 18, 30);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 17, 31);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 17, 32);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 17, 34);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 18, 34);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 18, 33);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 10, 22);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 10, 24);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 38, 18);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 38, 19);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 38, 20);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 38, 21);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 18, 13);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 18, 14);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 22, 28);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 30, 28);
		i++;
		gp.iTile[mapNum][i] = new I_DestructibleWall(gp, 32, 28);
		i++;

		gp.iTile[mapNum][i] = new I_MetalPlate(gp, 20, 22);
		i++;
		gp.iTile[mapNum][i] = new I_MetalPlate(gp, 8, 17);
		i++;
		gp.iTile[mapNum][i] = new I_MetalPlate(gp, 39, 31);
		i++;
	}

}
