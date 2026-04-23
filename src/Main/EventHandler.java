package Main;

import Data.Progress;
import Entity.Entity;

public class EventHandler {
	GamePanel gp;
	EventRect eventRect[][][];
	public int previousEventX, previousEventY;
	public boolean canTouchEvent = true;
	int tempMap, tempCol, tempRow;
	Entity eventMaster;

	public EventHandler(GamePanel gp) {
		this.gp = gp;
		eventRect = new EventRect[gp.maxMap][gp.maxWorldCol][gp.maxWorldRow];
		eventMaster = new Entity(gp);
		int map = 0;
		int col = 0;
		int row = 0;
		while (map < gp.maxMap && col < gp.maxWorldCol && row < gp.maxWorldRow) {
			eventRect[map][col][row] = new EventRect();
			eventRect[map][col][row].x = 23;
			eventRect[map][col][row].y = 23;
			eventRect[map][col][row].width = 2;
			eventRect[map][col][row].height = 2;
			eventRect[map][col][row].eventRectDefaultX = eventRect[map][col][row].x;
			eventRect[map][col][row].eventRectDefaultY = eventRect[map][col][row].y;
			col++;
			if (col == gp.maxWorldCol) {
				col = 0;
				row++;

				if (row == gp.maxWorldRow) {
					row = 0;
					map++;
				}
			}
		}
		SetDialouge();
	}

	public void SetDialouge() {
		eventMaster.dialouges[0][0] = "You fell into a pit!";
		eventMaster.dialouges[1][0] = "You drank from the Sacred Pond.\nYour health and mana have been recovered.\nYour progress has been saved.";
		eventMaster.dialouges[2][0] = "You teleported to a new location!";
		eventMaster.dialouges[3][0] = "You teleported to a new location!";
		eventMaster.dialouges[4][0] = "Hello there!";
	}

	public void CheckEvent() {
		// CHECK IF PLAYER IS ONE TILE SIZE AWAY FROM THE EVENT
		int xDistance = Math.abs(gp.player.worldX - previousEventX);
		int yDistance = Math.abs(gp.player.worldY - previousEventY);
		int distance = Math.max(xDistance, yDistance);
		if (distance > gp.tileSize) {
			canTouchEvent = true;
		}

		if (canTouchEvent == true) {

			if (Hit(0, 27, 16, "right") == true) {
				DamagePit(gp.dialougeState);
			} else if (Hit(0, 23, 19, "any") == true) {
				DamagePit(gp.dialougeState);
			} else if (Hit(0, 23, 12, "up") == true) {
				HealingPool(gp.dialougeState);
			} else if (Hit(0, 10, 39, "any") == true) {// merchant hut
				Teleport(1, 12, 13, gp.inside);
			} else if (Hit(1, 12, 13, "any") == true) {// to outside
				Teleport(0, 10, 39, gp.outside);
			} else if (Hit(1, 12, 9, "up") == true) {
				Speak(gp.npc[1][0]);
			} else if (Hit(0, 12, 9, "any") == true) {// to dungeon
				Teleport(2, 9, 41, gp.dungeon);
			} else if (Hit(2, 9, 41, "any") == true) {// to outside
				Teleport(0, 12, 9, gp.outside);
			} else if (Hit(2, 8, 7, "any") == true) {
				Teleport(3, 26, 41, gp.dungeon);// to B2
			} else if (Hit(3, 26, 41, "any") == true) {
				Teleport(2, 8, 7, gp.dungeon);// to B1
			} else if (Hit(3, 25, 27, "any") == true) {
				SkeletonLordCutscene();
			}
		}
	}

	public void Teleport(int map, int col, int row, int area) {
		gp.PlaySE(13);
		gp.gameState = gp.transitionState;
		gp.nextArea = area;
		tempMap = map;
		tempCol = col;
		tempRow = row;
		canTouchEvent = false;
	}

	public boolean Hit(int map, int col, int row, String reqDirection) {
		boolean hit = false;
		if (map == gp.currentMap) {
			gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
			gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;
			eventRect[map][col][row].x = col * gp.tileSize + eventRect[map][col][row].x;
			eventRect[map][col][row].y = row * gp.tileSize + eventRect[map][col][row].y;
			if (gp.player.solidArea.intersects(eventRect[map][col][row])
					&& eventRect[map][col][row].eventDone == false) {
				if (gp.player.direction.contentEquals(reqDirection) || reqDirection.contentEquals("any")) {
					hit = true;
					previousEventX = gp.player.worldX;
					previousEventY = gp.player.worldY;
				}
			}
			gp.player.solidArea.x = gp.player.solidAreaDefaultX;
			gp.player.solidArea.y = gp.player.solidAreaDefaultY;
			eventRect[map][col][row].x = eventRect[map][col][row].eventRectDefaultX;
			eventRect[map][col][row].y = eventRect[map][col][row].eventRectDefaultY;
		}
		return hit;
	}

	public void Teleport(int gameState) {
		gp.gameState = gameState;
		gp.ui.currentDialouge = "Teleport!";
		gp.player.worldX = gp.tileSize * 37;
		gp.player.worldY = gp.tileSize * 10;
	}

	public void DamagePit(int gameState) {
		gp.gameState = gameState;
		gp.PlaySE(6);
		eventMaster.StartDialogue(eventMaster, 0);
		gp.player.life -= 1;
		canTouchEvent = false;
	}

	public void HealingPool(int gameState) {
		if (gp.keyHandler.enter == true) {
			gp.gameState = gameState;
			gp.player.attackCanceled = true;
			gp.PlaySE(3);
			eventMaster.StartDialogue(eventMaster, 1);
			gp.player.life = gp.player.maxLife;
			gp.player.mana = gp.player.maxMana;
			canTouchEvent = false;
			gp.asset.SetMonster();
			gp.saveLoad.Save();
		}
	}

	public void Speak(Entity entity) {
		if (gp.keyHandler.enter == true) {
			gp.gameState = gp.dialougeState;
			gp.player.attackCanceled = true;
			entity.Speak();
		}
	}

	public void SkeletonLordCutscene() {
		if(gp.bossBattle == false && Progress.skeletonLordDefeated == false) {
			gp.gameState = gp.cutsceneState;
			gp.cManager.sceneNum = gp.cManager.skeletonLord;
		}
	}
}
