package Main;

import java.awt.AlphaComposite;
import java.awt.Font;
import java.awt.Graphics2D;

import Entity.PlayerDummy;
import Monster.Mon_Skeleton_Lord;
import Objects.Obj_Blue_Heart;
import Objects.Obj_Iron_Door;

public class CutsceneManager {
	GamePanel gp;
	Graphics2D g2;
	public int sceneNum;
	public int scenePhase;
	int counter = 0;
	float alpha = 0f;
	String endCredit;

	// SCENE NUMBER
	public final int NA = 0;
	public final int skeletonLord = 1;
	public final int ending = 2;

	public CutsceneManager(GamePanel gp) {
		this.gp = gp;
		endCredit = "Program/Music/Art\n"
				+ "FAISAL MUJAHID\n\n"
				+ "Thank you for playing!";
	}

	public void Draw(Graphics2D g2) {
		this.g2 = g2;

		switch (sceneNum) {
		case skeletonLord:
			SceneSkeletonLord();
			break;
		case ending:
			SceneEnding();
			break;
		}
	}

	public void SceneSkeletonLord() {
		if (scenePhase == 0) {
			gp.bossBattle = true;

			// SHUT THE IRON DOOR
			for (int i = 0; i < gp.obj[1].length; i++) {
				if (gp.obj[gp.currentMap][i] == null) {
					gp.obj[gp.currentMap][i] = new Obj_Iron_Door(gp);
					gp.obj[gp.currentMap][i].worldX = gp.tileSize * 25;
					gp.obj[gp.currentMap][i].worldY = gp.tileSize * 28;
					gp.obj[gp.currentMap][i].temp = true;
					gp.PlaySE(21);
					break;
				}
			}
			// SEARCH A VACANT SLOT FOR DUMMY
			for (int i = 0; i < gp.npc[1].length; i++) {
				if (gp.npc[gp.currentMap][i] == null) {
					gp.npc[gp.currentMap][i] = new PlayerDummy(gp);
					gp.npc[gp.currentMap][i].worldX = gp.player.worldX;
					gp.npc[gp.currentMap][i].worldY = gp.player.worldY;
					gp.npc[gp.currentMap][i].direction = gp.player.direction;
					break;
				}
			}
			gp.player.drawing = false;
			scenePhase++;
		}
		if (scenePhase == 1) {
			gp.player.worldY -= 2;
			if (gp.player.worldY <= gp.tileSize * 17) {
				scenePhase++;
			}
		}
		if (scenePhase == 2) {
			// SEARCH FOR THE BOSS
			for (int i = 0; i < gp.monster[1].length; i++) {
				if (gp.monster[gp.currentMap][i] != null) {
					if (gp.monster[gp.currentMap][i].name.equals(Mon_Skeleton_Lord.monName)) {
						gp.monster[gp.currentMap][i].sleep = false;

						// Bind speaker to UI and reset dialogue indices
						gp.ui.npc = gp.monster[gp.currentMap][i];
						gp.ui.npc.dialougeSet = 0;
						gp.ui.npc.dialougeIndex = 0;

						// Enter normal dialogue state so the dialogue window renders
						gp.gameState = gp.dialougeState;

						scenePhase++;
						break;
					}
				}
			}
		}
		if (scenePhase == 3) {
			// Boss speaks via normal dialogue flow in UI
		}
		if (scenePhase == 4) {
			// SEARCH FOR THE DUMMY
			for (int i = 0; i < gp.npc[1].length; i++) {
				if (gp.npc[gp.currentMap][i] != null) {
					if (gp.npc[gp.currentMap][i].name.equals(PlayerDummy.npcName)) {
						gp.player.worldX = gp.npc[gp.currentMap][i].worldX;
						gp.player.worldY = gp.npc[gp.currentMap][i].worldY;
						gp.npc[gp.currentMap][i] = null;
						break;
					}
				}
			}
			gp.player.drawing = true;
			gp.ui.npc = null;
			gp.ui.currentDialouge = "";
			sceneNum = NA;
			scenePhase = 0;
			gp.gameState = gp.playState;
			gp.StopMusic();
			gp.PlayMusic(22);
		}
	}

	public void SceneEnding() {
		if (scenePhase == 0) {
			gp.bossBattle = false;
			gp.StopMusic();
			Obj_Blue_Heart blueHeart = new Obj_Blue_Heart(gp);
			gp.ui.npc = blueHeart;
			blueHeart.StartDialogue(blueHeart, 0);
			scenePhase++;
		}
		if (scenePhase == 1) {
			// Blue heart speaks via normal dialogue UI
		}
		if (scenePhase == 2) {
			gp.PlaySE(2);
			scenePhase++;
		}
		if (scenePhase == 3) {
			if (CounterReached(300)) {
				scenePhase++;
			}
		}
		if (scenePhase == 4) {
			alpha += 0.005f;
			if (alpha >= 1f) {
				alpha = 1f;
			}
			DrawBlackBackground(alpha);
			if (alpha == 1f) {
				alpha = 0f;
				scenePhase++;
			}
		}
		if (scenePhase == 5) {
			DrawBlackBackground(1f);
			alpha += 0.005f;
			if (alpha >= 1f) {
				alpha = 1f;
			}
			String text = "After the fierce battle with the Skeleton Lord,\n"
					+ "the Blue Boy finally found the legendary treasure.\n"
					+ "But this is not the end of his journey.\n"
					+ "The Blue Boy's adventure has just begun.";
			DrawCenteredTextBlock(alpha, 40f, text, 70);
			if (CounterReached(600)) {
				gp.PlayMusic(0);
				scenePhase++;
			}
		}
		if (scenePhase == 6) {
			DrawBlackBackground(1f);
			DrawCenteredTextBlock(1f, 92f, "BLUE BOY ADVENTURE!", 60);
			if (CounterReached(420)) {
				scenePhase++;
			}
		}
		if (scenePhase == 7) {
			DrawBlackBackground(1f);
			DrawCenteredTextBlock(1f, 64f, endCredit, 70);
			// Keep on screen (no scrolling), or auto-finish if you want
			// if (CounterReached(900)) {
			//     sceneNum = NA;
			//     scenePhase = 0;
			//     gp.gameState = gp.titleState;
			// }
		}
	}

	public boolean CounterReached(int target) {
		boolean reached = false;
		counter++;
		if (counter >= target) {
			reached = true;
			counter = 0;
		}
		return reached;
	}

	public void DrawBlackBackground(float alpha) {
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g2.setColor(java.awt.Color.black);
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	public void DrawCenteredTextBlock(float alpha, float fontSize, String text, int lineHeight) {
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g2.setColor(java.awt.Color.white);

		// Use MaruMonica font
		Font font = gp.ui.maruMonica.deriveFont(fontSize);
		g2.setFont(font);

		String[] lines = text.split("\n");

		// total text block height
		int totalTextHeight = lines.length * lineHeight;

		// vertical center of whole block
		int startY = (gp.screenHeight - totalTextHeight) / 2 + g2.getFontMetrics().getAscent();

		int y = startY;
		for (String line : lines) {
			int lineWidth = g2.getFontMetrics().stringWidth(line);
			int x = (gp.screenWidth - lineWidth) / 2;
			g2.drawString(line, x, y);
			y += lineHeight;
		}

		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}
}