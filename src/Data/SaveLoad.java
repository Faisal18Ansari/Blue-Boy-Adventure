package Data;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import Entity.Entity;
import Main.GamePanel;
import Objects.Obj_Axe;
import Objects.Obj_Blue_Shield;
import Objects.Obj_Boots;
import Objects.Obj_Chest;
import Objects.Obj_Door;
import Objects.Obj_Key;
import Objects.Obj_Lantern;
import Objects.Obj_Red_Potion;
import Objects.Obj_Shield_Wood;
import Objects.Obj_Sword_Normal;
import Objects.Obj_Tent;

public class SaveLoad {
	GamePanel gp;

	public SaveLoad(GamePanel gp) {
		this.gp = gp;
	}

	public void Save() {
		try {
			ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(new File("save.dat")));

			DataStorage data = new DataStorage();
			// PLAYER STATS
			data.level = gp.player.level;
			data.maxLife = gp.player.maxLife;
			data.life = gp.player.life;
			data.maxMana = gp.player.maxMana;
			data.strength = gp.player.strength;
			data.dexterity = gp.player.dexterity;
			data.exp = gp.player.exp;
			data.nextLevelExp = gp.player.nextLevelExp;
			data.coin = gp.player.coin;
			data.mana = gp.player.mana;
			// PLAYER INVENTORY
			for (int i = 0; i < gp.player.inventory.size(); i++) {
				data.itemName.add(gp.player.inventory.get(i).name);
				data.itemAmount.add(gp.player.inventory.get(i).stack);
			}

			// PLAYER EQUIPMENT
			data.currentWeapon = gp.player.GetCurrentWeaponSlot();
			data.currentShield = gp.player.GetCurrentShieldSlot();

			// OBJECTS ON MAP
			data.mapObjectNames = new String[gp.maxMap][gp.obj[1].length];
			data.mapObjectWorldX = new int[gp.maxMap][gp.obj[1].length];
			data.mapObjectWorldY = new int[gp.maxMap][gp.obj[1].length];
			data.mapObjecLootName = new String[gp.maxMap][gp.obj[1].length];
			data.mapObjectOpened = new boolean[gp.maxMap][gp.obj[1].length];

			for (int mapNum = 0; mapNum < gp.maxMap; mapNum++) {
				for (int i = 0; i < gp.obj[1].length; i++) {
					if (gp.obj[mapNum][i] == null) {
						data.mapObjectNames[mapNum][i] = "EMPTY";
					} else {
						data.mapObjectNames[mapNum][i] = gp.obj[mapNum][i].name;
						data.mapObjectWorldX[mapNum][i] = gp.obj[mapNum][i].worldX;
						data.mapObjectWorldY[mapNum][i] = gp.obj[mapNum][i].worldY;
						if (gp.obj[mapNum][i].loot != null) {
							data.mapObjecLootName[mapNum][i] = gp.obj[mapNum][i].loot.name;
						}
						data.mapObjectOpened[mapNum][i] = gp.obj[mapNum][i].opened;
					}
				}
			}

			// write the object to file
			oos.writeObject(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void Load() {
		try {
			ObjectInputStream ois = new ObjectInputStream(new FileInputStream(new File("save.dat")));
			// read the object from file
			DataStorage data = (DataStorage) ois.readObject();
			gp.player.level = data.level;
			gp.player.maxLife = data.maxLife;
			gp.player.life = data.life;
			gp.player.maxMana = data.maxMana;
			gp.player.strength = data.strength;
			gp.player.dexterity = data.dexterity;
			gp.player.exp = data.exp;
			gp.player.nextLevelExp = data.nextLevelExp;
			gp.player.coin = data.coin;
			gp.player.mana = data.mana;

			// PLAYER INVENTORY
			gp.player.inventory.clear();
			for (int i = 0; i < data.itemName.size(); i++) {
				gp.player.inventory.add(gp.generator.GetObject(data.itemName.get(i)));
				gp.player.inventory.get(i).stack = data.itemAmount.get(i);
			}
			// PLAYER EQUIPMENT
			gp.player.currentWeapon = gp.player.inventory.get(data.currentWeapon);
			gp.player.currentShield = gp.player.inventory.get(data.currentShield);
			gp.player.GetAttack();
			gp.player.GetDefence();
			gp.player.GetPlayerAttackImage();

			// OBJECTS ON MAP
			for (int mapNum = 0; mapNum < gp.maxMap; mapNum++) {
				for (int i = 0; i < data.mapObjectNames[mapNum].length; i++) {
					if (data.mapObjectNames[mapNum][i].equals("EMPTY")) {
						gp.obj[mapNum][i] = null;
					} else {
						gp.obj[mapNum][i] = gp.generator.GetObject(data.mapObjectNames[mapNum][i]);
						if (gp.obj[mapNum][i] != null) {
							gp.obj[mapNum][i].worldX = data.mapObjectWorldX[mapNum][i];
							gp.obj[mapNum][i].worldY = data.mapObjectWorldY[mapNum][i];
							if (data.mapObjecLootName[mapNum][i] != null) {
								gp.obj[mapNum][i].SetLoot(gp.generator.GetObject(data.mapObjecLootName[mapNum][i]));
							}
							gp.obj[mapNum][i].opened = data.mapObjectOpened[mapNum][i];
							if (gp.obj[mapNum][i].opened == true) {
								gp.obj[mapNum][i].down1 = gp.obj[mapNum][i].image2;
							}
						}
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
