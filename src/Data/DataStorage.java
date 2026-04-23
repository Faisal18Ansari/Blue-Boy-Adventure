package Data;

import java.io.Serializable;
import java.util.ArrayList;

public class DataStorage implements Serializable {
	int level;
	int maxLife;
	int life;
	int maxMana;
	int strength;
	int dexterity;
	int exp;
	int nextLevelExp;
	int coin;
	int mana;

	// PLAYER INVENTORY
	ArrayList<String> itemName = new ArrayList<>();
	ArrayList<Integer> itemAmount = new ArrayList<>();
	int currentWeapon;
	int currentShield;

//	OBJECTS ON MAP
	String mapObjectNames[][];
	int mapObjectWorldX[][];
	int mapObjectWorldY[][];
	String mapObjecLootName[][];
	boolean mapObjectOpened[][];
}
