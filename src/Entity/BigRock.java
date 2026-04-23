package Entity;

import java.util.ArrayList;
import java.util.Random;

import Interactives.I_MetalPlate;
import Interactives.InteractiveTiles;
import Main.GamePanel;
import Objects.Obj_Iron_Door;

public class BigRock extends Entity {
	public static final String npcName = "Big Rock";

	public BigRock(GamePanel gp) {
		super(gp);
		name = npcName;
		direction = "down";
		speed = 4;
		solidArea.x = 2;
		solidArea.y = 6;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		solidArea.width = 44;
		solidArea.height = 40;
		dialougeSet = -1;
		getOldImage();
		SetDialouge();

	}

	public void SetDialouge() {
		dialouges[0][0] = "It's a giant rock";
	}

	public void getOldImage() {
		up1 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		up2 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		down1 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		down2 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		left1 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		left2 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		right1 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);
		right2 = Setup("/NPC/bigrock", gp.tileSize, gp.tileSize);

	}

	public void SetAction() {

	}

	public void Update() {

	}

	public void Speak() {
		FacePlayerWhileSpeaking();
		StartDialogue(this, dialougeSet);
//		onPath = true;
		dialougeSet++;
		if (dialouges[dialougeSet][0] == null) {
//			dialougeSet = 0;
			dialougeSet--;
		}
	}

	public void Move(String d) {
		this.direction = d;
		CheckCollision();
		if (collisionOn == false) {
			switch (direction) {
			case "up":
				worldY -= speed;
				break;
			case "down":
				worldY += speed;
				break;
			case "left":
				worldX -= speed;
				break;
			case "right":
				worldX += speed;
				break;
			}
		}
		DetectPlate();
	}

	public void DetectPlate() {
		ArrayList<InteractiveTiles> plateList = new ArrayList<>();
		ArrayList<Entity> rockList = new ArrayList<>();

		// CREATE A LIST OF ALL THE PLATES
		for (int i = 0; i < gp.iTile[1].length; i++) {
			if (gp.iTile[gp.currentMap][i] != null && gp.iTile[gp.currentMap][i].name != null) {
				if (gp.iTile[gp.currentMap][i].name.equals(I_MetalPlate.objName)) {
					plateList.add(gp.iTile[gp.currentMap][i]);
				}
			}
		}
		// CREATE A LIST OF ALL THE ROCKS
		for (int i = 0; i < gp.npc[1].length; i++) {
			if (gp.npc[gp.currentMap][i] != null) {
				if (gp.npc[gp.currentMap][i].name.equals(BigRock.npcName)) {
					rockList.add(gp.npc[gp.currentMap][i]);
				}
			}
		}
		int count = 0;
		// SCAN THE PLATE LIST
		for (int i = 0; i < plateList.size(); i++) {
			int xDistance = Math.abs(worldX - plateList.get(i).worldX);
			int yDistance = Math.abs(worldY - plateList.get(i).worldY);
			int distance = Math.max(xDistance, yDistance);
			if (distance < 8) {
				if (linkedEntity == null) {
					linkedEntity = plateList.get(i);
					gp.PlaySE(4);
				}
			} else {
				if (linkedEntity == plateList.get(i)) {
					linkedEntity = null;
				}
			}
		}
		// SCAN THE ROCK LIST
		for (int i = 0; i < rockList.size(); i++) {
			if (rockList.get(i).linkedEntity != null) {
				count++;
			}
		}
		if (count == rockList.size()) {
			for (int i = 0; i < gp.obj[1].length; i++) {
				if (gp.obj[gp.currentMap][i] != null && gp.obj[gp.currentMap][i].name.equals(Obj_Iron_Door.objName)) {
					gp.obj[gp.currentMap][i] = null;
					gp.PlaySE(21);
					break;
				}
			}
		}
	}
}
