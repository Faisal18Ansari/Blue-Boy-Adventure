package Main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import Objects.Obj_Bronze_Coin;
import Objects.Obj_Heart;
import Objects.Obj_Mana_Crystal;
import Entity.Entity;

public class UI {
	GamePanel gp;
	Graphics2D g2;
	public Font maruMonica;
	Font purisaBold;
	BufferedImage heart_full, heart_half, heart_blank, crystal_full, crystal_blank, coin;
	public boolean messageOn = false;
	ArrayList<String> message = new ArrayList<>();
	ArrayList<Integer> messageCounter = new ArrayList<>();
	public boolean gameFinished = false;
	public String currentDialouge = "";
	public int commandNum = 0;
	public int titleScreenState = 0; // 0: TITLE SCREEN 1: CLASS SELECTION
	public int playerSlotCol = 0;
	public int playerSlotRow = 0;
	public int npcSlotRow = 0;
	public int npcSlotCol = 0;
	public int subState = 0;
	public int counter = 0;
	public Entity npc;
	int charIndex = 0;
	String combinedText = "";

	public String typedUsername = "";
	public String typedPassword = "";
	public boolean typingUsername = true; // true = typing username, false = typing password
	public String loginMessage = "";
	public boolean isRegisterMode = false; // false = LOGIN screen, true = REGISTER screen

	public UI(GamePanel gp) {
		this.gp = gp;
		try {
			InputStream is = getClass().getResourceAsStream("/Font/x12y16pxMaruMonica.ttf");
			maruMonica = Font.createFont(Font.TRUETYPE_FONT, is);
			is = getClass().getResourceAsStream("/Font/Purisa Bold.ttf");
			purisaBold = Font.createFont(Font.TRUETYPE_FONT, is);
		} catch (FontFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		// CREATE HUD OBJECT
		Entity heart = new Obj_Heart(gp);
		heart_full = heart.image1;
		heart_half = heart.image2;
		heart_blank = heart.image;

		Entity crystal = new Obj_Mana_Crystal(gp);
		crystal_full = crystal.image1;
		crystal_blank = crystal.image2;

		Entity bronzeCoin = new Obj_Bronze_Coin(gp);
		coin = bronzeCoin.down1;
	}

	public void AddMessage(String text) {
		message.add(text);
		messageCounter.add(0);
	}

	public void Draw(Graphics2D g2) {
		this.g2 = g2;
		g2.setFont(maruMonica);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setColor(Color.white);

		// LOGIN STATE
		if (gp.gameState == gp.loginState) {
			DrawLoginScreen();
		}

		// CLASS SELECT STATE
		if (gp.gameState == gp.classSelectState) {
			DrawClassSelectScreen();
		}

		// PLAY STATE
		if (gp.gameState == gp.playState) {
			DrawPlayerLife();
			DrawMonsterHealth();
			DrawMessage();
		}
		// PAUSE STATE
		if (gp.gameState == gp.pauseState) {
			DrawPauseScreen();
		}
		// DIALOGUE STATE
		if (gp.gameState == gp.dialougeState) {
			DrawDialouge();
		}
		// TITLE STATE
		if (gp.gameState == gp.titleState) {
			DrawTitleScreen();
		}
		// CHARACTER STATE
		if (gp.gameState == gp.characterState) {
			DrawCharacterScreen();
			DrawInventory(gp.player, true);
		}
		// OPTION STATE
		if (gp.gameState == gp.optionState) {
			DrawOptionScreen();
		}
		// SAVE SLOT STATE
		if (gp.gameState == gp.saveSlotState) {
			DrawSaveSlotScreen();
		}
		// LOAD SLOT STATE
		if (gp.gameState == gp.loadSlotState) {
			DrawLoadSlotScreen();
		}
		// GAME OVER STATE
		if (gp.gameState == gp.gameOverState) {
			DrawGameOverScreen();
		}
		// TRANSITION STATE
		if (gp.gameState == gp.transitionState) {
			DrawTransition();
		}
		// TRADE STATE
		if (gp.gameState == gp.tradeState) {
			DrawTradeScreen();
		}
		// SLEEP STATE
		if (gp.gameState == gp.sleepState) {
			DrawSleepScreen();
		}
		// DELETE ACCOUNT — PASSWORD CONFIRM
		if (gp.gameState == gp.deleteConfirmPasswordState) {
			DrawDeleteConfirmPasswordScreen();
		}
		// DELETE ACCOUNT — YES/NO GATE
		if (gp.gameState == gp.deleteConfirmYesNoState) {
			DrawDeleteConfirmYesNoScreen();
		}

	}

	public void DrawLoginScreen() {
		// BACKGROUND
		if (isRegisterMode) {
			g2.setColor(new Color(78, 58, 160));
		} else {
			g2.setColor(new Color(92, 92, 255));
		}
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		// TITLE
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 72F));
		g2.setColor(Color.white);
		String title = "BLUE BOY ADVENTURE";
		int x = GetXForCenteredText(title);
		int titleY = gp.tileSize * 2; // 96px
		g2.drawString(title, x, titleY);

		// MODE LABEL — pushed further below title (was overlapping the box)
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));
		g2.setColor(Color.yellow);
		String modeLabel = isRegisterMode ? "CREATE NEW PROFILE" : "LOGIN";
		x = GetXForCenteredText(modeLabel);
		int modeLabelY = titleY + 60; // 156px — clear of the title's descender
		g2.drawString(modeLabel, x, modeLabelY);

		// LOGIN/REGISTER BOX — explicit gap below mode label, no more overlap
		int frameX = (int) (gp.tileSize * 2.5);
		int frameY = modeLabelY + 20; // 176px — guaranteed clear of label text
		int frameWidth = gp.tileSize * 11;
		int frameHeight = gp.tileSize * 5;
		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);

		int innerMaxWidth = frameWidth - 40; // 20px padding each side

		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 42F));

		// USERNAME FIELD
		if (typingUsername) {
			g2.setColor(Color.yellow);
		} else {
			g2.setColor(Color.white);
		}
		g2.drawString("Username: " + typedUsername, frameX + 20, frameY + gp.tileSize);

		// PASSWORD FIELD
		if (!typingUsername) {
			g2.setColor(Color.yellow);
		} else {
			g2.setColor(Color.white);
		}
		String maskedPass = "*".repeat(typedPassword.length());
		g2.drawString("Password: " + maskedPass, frameX + 20, frameY + gp.tileSize * 2);

		// STATUS MESSAGE — now word-wrapped to fit inside the box, font
		// dropped to 28 so wrapping is rarely needed even for longer strings
		// like "Username and password cannot be empty!"
		int messageY = frameY + gp.tileSize * 3 - 10;
		if (!loginMessage.isEmpty()) {
			g2.setFont(g2.getFont().deriveFont(28F));
			if (loginMessage.contains("created")) {
				g2.setColor(new Color(120, 255, 120));
			} else {
				g2.setColor(new Color(255, 100, 100));
			}
			java.util.List<String> wrappedLines = WrapText(loginMessage, innerMaxWidth);
			int lineY = messageY;
			for (String line : wrappedLines) {
				g2.drawString(line, frameX + 20, lineY);
				lineY += 32; // tight line height matches 28F font
			}
		}

		// CONTROL HINTS — pinned to bottom of box, unaffected by message wrap
		// length so multi-line errors never push hints out of the frame
		g2.setColor(Color.yellow);
		g2.setFont(g2.getFont().deriveFont(26F));
		String actionHint = isRegisterMode ? "ENTER = Create Account" : "ENTER = Login";
		g2.drawString("CONTROL = switch field   |   " + actionHint, frameX + 20, frameY + gp.tileSize * 4);

		g2.setFont(g2.getFont().deriveFont(22F));
		g2.setColor(new Color(255, 255, 255, 180));
		String tabHint = isRegisterMode ? "TAB = Back to Login" : "TAB = Create New Profile";
		g2.drawString(tabHint + "   |   ESC = Quit", frameX + 20, frameY + gp.tileSize * 4 + 32);
	}

	public void DrawClassSelectScreen() {
		// THEME FIX — was solid black, now matches the rest of the game's UI
		g2.setColor(new Color(92, 92, 255));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 60F));
		g2.setColor(Color.white);
		String text = "SELECT YOUR CLASS";
		int x = GetXForCenteredText(text);
		int y = gp.tileSize * 2;
		g2.drawString(text, x, y);

		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 40F));

		// FIGHTER
		text = "FIGHTER  (STR:10 | DEX:3 | MANA:2)";
		x = GetXForCenteredText(text);
		y += gp.tileSize * 2;
		g2.setColor(Color.white);
		g2.drawString(text, x, y);
		if (commandNum == 0)
			g2.drawString(">", x - 40, y);

		// THIEF
		text = "THIEF    (STR:5  | DEX:5 | LOOT:2.5x)";
		x = GetXForCenteredText(text);
		y += gp.tileSize;
		g2.drawString(text, x, y);
		if (commandNum == 1)
			g2.drawString(">", x - 40, y);

		// SORCERER
		text = "SORCERER (STR:3  | DEX:1 | MAGIC:3x)";
		x = GetXForCenteredText(text);
		y += gp.tileSize;
		g2.drawString(text, x, y);
		if (commandNum == 2)
			g2.drawString(">", x - 40, y);

		// BACK — NEW, was completely missing before. Matches the visual
		// weight/spacing pattern of your title screen's own "Back" row.
		y += gp.tileSize * 2;
		text = "BACK";
		x = GetXForCenteredText(text);
		g2.setColor(Color.yellow);
		g2.drawString(text, x, y);
		if (commandNum == 3)
			g2.drawString(">", x - 40, y);

		// HINT
		g2.setFont(g2.getFont().deriveFont(22F));
		g2.setColor(new Color(255, 255, 255, 180));
		text = "ESC = Back to Title Screen";
		x = GetXForCenteredText(text);
		y += gp.tileSize;
		g2.drawString(text, x, y);
	}

	public void DrawTransition() {
		counter++;
		g2.setColor(new Color(0, 0, 0, counter * 5));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		if (counter == 50) {
			counter = 0;
			gp.gameState = gp.playState;
			gp.currentMap = gp.eH.tempMap;
			gp.player.worldX = gp.tileSize * gp.eH.tempCol;
			gp.player.worldY = gp.tileSize * gp.eH.tempRow;
			gp.eH.previousEventX = gp.player.worldX;
			gp.eH.previousEventY = gp.player.worldY;
			gp.ChangeArea();
		}
	}

	public void DrawGameOverScreen() {
		g2.setColor(new Color(0, 0, 0, 150));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		int x;
		int y;
		String text;
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 110F));
		text = "GAME OVER";
		// SHADOW
		g2.setColor(Color.black);
		x = GetXForCenteredText(text);
		y = gp.tileSize * 4;
		g2.drawString(text, x, y);
		// MAIN
		g2.setColor(Color.white);
		g2.drawString(text, x - 4, y - 4);

		// RETRY
		g2.setFont(g2.getFont().deriveFont(50f));
		text = "RETRY";
		x = GetXForCenteredText(text);
		y += gp.tileSize * 4;
		g2.drawString(text, x, y);
		if (commandNum == 0) {
			g2.drawString(">", x - 40, y);
		}

		// QUIT
		text = "QUIT";
		x = GetXForCenteredText(text);
		y += 55;
		g2.drawString(text, x, y);
		if (commandNum == 1) {
			g2.drawString(">", x - 40, y);
		}
	}

	public void DrawMessage() {
		int messageX = gp.tileSize;
		int messageY = gp.tileSize * 4;
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));
		for (int i = 0; i < message.size(); i++) {
			if (message.get(i) != null) {
				g2.setColor(Color.black);
				g2.drawString(message.get(i), messageX + 2, messageY + 2);
				g2.setColor(Color.white);
				g2.drawString(message.get(i), messageX, messageY);
				int counter = messageCounter.get(i) + 1; // messageCounter++
				messageCounter.set(i, counter); // set the counter to the array
				messageY += 50;
				if (messageCounter.get(i) > 180) {
					message.remove(i);
					messageCounter.remove(i);
				}
			}
		}
	}

	public void DrawCharacterScreen() {

		// CREATE A FRAME
		final int frameX = gp.tileSize;
		final int frameY = gp.tileSize;
		final int frameWidth = gp.tileSize * 5;
		final int frameHeight = gp.tileSize * 10;
		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);

		// TEXT
		g2.setColor(Color.white);
		g2.setFont(g2.getFont().deriveFont(32F));

		int textX = frameX + 20;
		int textY = frameY + gp.tileSize;
		final int lineHeight = 35;
		// NAMES
		g2.drawString("Level", textX, textY);
		textY += lineHeight;
		g2.drawString("Life", textX, textY);
		textY += lineHeight;
		g2.drawString("Mana", textX, textY);
		textY += lineHeight;
		g2.drawString("Strength", textX, textY);
		textY += lineHeight;
		g2.drawString("Dexterity", textX, textY);
		textY += lineHeight;
		g2.drawString("Attack", textX, textY);
		textY += lineHeight;
		g2.drawString("Defense", textX, textY);
		textY += lineHeight;
		g2.drawString("Exp", textX, textY);
		textY += lineHeight;
		g2.drawString("Next Level", textX, textY);
		textY += lineHeight;
		g2.drawString("Coin", textX, textY);
		textY += lineHeight + 10;
		g2.drawString("Weapon", textX, textY);
		textY += lineHeight + 15;
		g2.drawString("Shield", textX, textY);
		textY += lineHeight;

		// VALUES
		int tailX = (frameX + frameWidth) - 30;
		// RESET textY
		textY = frameY + gp.tileSize;
		String value;

		value = String.valueOf(gp.player.level);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.life + "/" + gp.player.maxLife);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.mana + "/" + gp.player.maxMana);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.strength);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.dexterity);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.attack);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.defence);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.exp);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.nextLevelExp);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		value = String.valueOf(gp.player.coin);
		textX = GetXForRightText(value, tailX);
		g2.drawString(value, textX, textY);
		textY += lineHeight;

		g2.drawImage(gp.player.currentWeapon.down1, tailX - gp.tileSize + 10, textY - 24, null);
		textY += gp.tileSize;
		g2.drawImage(gp.player.currentShield.down1, tailX - gp.tileSize + 10, textY - 24, null);

	}

	public void DrawDialouge() {
		// WINDOW
		int x = gp.tileSize * 2;
		float y = (float) (gp.tileSize * 1.5);
		int width = gp.screenWidth - (gp.tileSize * 4);
		int height = gp.tileSize * 4;
		DrawSubWindow(x, y, width, height);

		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 30F));
		x += gp.tileSize;
		y += gp.tileSize;

		if (npc.dialouges[npc.dialougeSet][npc.dialougeIndex] != null) {
//			currentDialouge = npc.dialouges[npc.dialougeSet][npc.dialougeIndex];
			char characters[] = npc.dialouges[npc.dialougeSet][npc.dialougeIndex].toCharArray();
			if (charIndex < characters.length) {
				gp.PlaySE(17);
				String s = String.valueOf(characters[charIndex]);
				combinedText += s;
				currentDialouge = combinedText;
				charIndex++;
			}

			if (gp.keyHandler.enter == true) {
				charIndex = 0;
				combinedText = "";
				if (gp.gameState == gp.dialougeState || gp.gameState == gp.cutsceneState) {
					npc.dialougeIndex++;
					gp.keyHandler.enter = false;
				}
			}
		} else {// if no text, reset dialouge
			npc.dialougeIndex = 0;
			if (gp.gameState == gp.dialougeState) {
				// If a cutscene is active, return to cutscene flow
				if (gp.cManager.sceneNum != gp.cManager.NA) {
					gp.gameState = gp.cutsceneState;
					gp.cManager.scenePhase++;
				} else {
					gp.gameState = gp.playState;
				}
			}
		}

		for (String line : currentDialouge.split("\n")) {
			g2.drawString(line, x, y);
			y += 40;
		}

	}

	public void DrawSubWindow(int x, float y, int width, int height) {
		Color c = new Color(0, 0, 0, 200);
		g2.setColor(c);
		g2.fillRoundRect(x, (int) y, width, height, 35, 35);

		c = new Color(255, 255, 255);
		g2.setColor(c);
		g2.setStroke(new BasicStroke(5));
		g2.drawRoundRect(x + 5, (int) (y + 5), width - 10, height - 10, 25, 25);
	}

	private void DrawInventory(Entity entity, boolean cursor) {

		int frameX = 0;
		int frameY = 0;
		int frameWidth = 0;
		int frameHeight = 0;
		int slotCol = 0;
		int slotRow = 0;
		if (entity == gp.player) {
			// FRAME
			frameX = gp.tileSize * 9;
			frameY = gp.tileSize;
			frameWidth = gp.tileSize * 6;
			frameHeight = gp.tileSize * 5;
			slotCol = playerSlotCol;
			slotRow = playerSlotRow;
		} else {
			// FRAME
			frameX = gp.tileSize * 2;
			frameY = gp.tileSize;
			frameWidth = gp.tileSize * 6;
			frameHeight = gp.tileSize * 5;
			slotCol = npcSlotCol;
			slotRow = npcSlotRow;
		}

		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);

		// SLOT
		final int slotXstart = frameX + 20;
		final int slotYstart = frameY + 20;
		int slotX = slotXstart;
		int slotY = slotYstart;
		int slotSize = gp.tileSize + 3;

		// DARW PLAYER ITEMS
		for (int i = 0; i < entity.inventory.size(); i++) {
			if (entity.inventory.get(i) != null) {
				// EQUIP CURSOR
				if (entity.inventory.get(i) == entity.currentWeapon || entity.inventory.get(i) == entity.currentShield
						|| entity.inventory.get(i) == entity.currentLight) {
					g2.setColor(new Color(118, 240, 90));
					g2.fillRoundRect(slotX, slotY, gp.tileSize, gp.tileSize, 10, 10);
				}
				g2.drawImage(entity.inventory.get(i).down1, slotX, slotY, null);
				// DISPLAY STACK AMOUNT
				if (entity == gp.player && entity.inventory.get(i).stack > 1) {
					g2.setFont(g2.getFont().deriveFont(32f));
					int amountX;
					int amountY;
					String s = "" + entity.inventory.get(i).stack;
					amountX = GetXForRightText(s, slotX + 44);
					amountY = slotY + gp.tileSize;
					// SHADOW
					g2.setColor(new Color(60, 60, 60));
					g2.drawString(s, amountX, amountY);
					g2.setColor(Color.white);
					g2.drawString(s, amountX - 3, amountY - 3);
				}
			}
			slotX += slotSize;
			if (i == 4 || i == 9 || i == 14) {
				slotX = slotXstart;
				slotY += slotSize;
			}
		}

		// CURSOR
		if (cursor == true) {
			int cursorX = slotXstart + (slotSize * slotCol);
			int cursorY = slotYstart + (slotSize * slotRow);
			int cursorWidth = gp.tileSize;
			int cursorHeight = gp.tileSize;

			// DRAW CURSOR
			g2.setColor(Color.orange);
			g2.setStroke(new BasicStroke(3));
			g2.drawRoundRect(cursorX, cursorY, cursorWidth, cursorHeight, 10, 10);

			// DESCRIPTION FRAME
			int dFrameX = frameX;
			int dFrameY = frameY + frameHeight + 2;
			int dFrameWidth = frameWidth;
			int dFrameHeight = gp.tileSize * 3;

			// DESCRPTION TEXT
			int textX = dFrameX + 20;
			int textY = dFrameY + gp.tileSize;
			g2.setFont(g2.getFont().deriveFont(28F));
			int itemIndex = GetItemIndexOnSlot(slotCol, slotRow);
			if (itemIndex < entity.inventory.size()) {
				DrawSubWindow(dFrameX, dFrameY, dFrameWidth, dFrameHeight);
				for (String line : entity.inventory.get(itemIndex).description.split("\n")) {
					g2.drawString(line, textX, textY);
					textY += 32;
				}
			}
		}

	}

	public int GetItemIndexOnSlot(int slotCol, int slotRow) {
		int itemIndex = slotCol + (slotRow * 5);
		return itemIndex;
	}

	public void DrawPlayerLife() {
		int x = gp.tileSize / 2;
		int y = gp.tileSize / 2;
		int i = 0;
//		DRAW BLANK HEART
		while (i < gp.player.maxLife / 2) {
			g2.drawImage(heart_blank, x, y, null);
			i++;
			x += gp.tileSize;
		}
		// RESET
		x = gp.tileSize / 2;
		y = gp.tileSize / 2;
		i = 0;
		// DRAW HALF AND FULL HEART
		while (i < gp.player.life) {
			g2.drawImage(heart_half, x, y, null);
			i++;
			if (i < gp.player.life) {
				g2.drawImage(heart_full, x, y, null);
			}
			i++;
			x += gp.tileSize;
		}

		// DRAW MAX MANA
		x = (gp.tileSize / 2) - 5;
		y = (int) (gp.tileSize * 1.5);
		i = 0;
		while (i < gp.player.maxMana) {
			g2.drawImage(crystal_blank, x, y, null);
			i++;
			x += 35;
		}
		// DRAW MANA
		x = (gp.tileSize / 2) - 5;
		y = (int) (gp.tileSize * 1.5);
		i = 0;
		while (i < gp.player.mana) {
			g2.drawImage(crystal_full, x, y, null);
			i++;
			x += 35;
		}
	}

	public void DrawMonsterHealth() {
		for (int i = 0; i < gp.monster[1].length; i++) {
			Entity monster = gp.monster[gp.currentMap][i];
			if (monster != null && monster.InCamera() == true) {
				// MONSTER HEALTH BAR
				if (monster.hpOn == true && monster.boss == false) {

					double oneValue = (double) gp.tileSize / monster.maxLife;
					double hpValue = oneValue * monster.life;

					g2.setColor(new Color(35, 35, 35));
					g2.fillRect(monster.ScreenX() - 1, monster.ScreenY() - 16, gp.tileSize + 2, 12);

					g2.setColor(new Color(255, 0, 30));
					g2.fillRect(monster.ScreenX(), monster.ScreenY() - 15, (int) hpValue, 10);

					monster.hpCounter++;

					if (monster.hpCounter > 600) {
						monster.hpCounter = 0;
						monster.hpOn = false;
					}
				} else if (monster.boss == true) {
					double oneValue = (double) gp.tileSize * 8 / monster.maxLife;
					double hpValue = oneValue * monster.life;

					int x = gp.screenWidth / 2 - (gp.tileSize * 4);
					int y = gp.tileSize * 10;

					g2.setColor(new Color(35, 35, 35));
					g2.fillRect(x - 1, y - 1, gp.tileSize * 8 + 2, 22);

					g2.setColor(new Color(255, 0, 30));
					g2.fillRect(x, y, (int) hpValue, 20);

					g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
					g2.setColor(Color.white);
					g2.drawString(monster.name, x + 4, y - 10);
				}
			}
		}

	}

	public void DrawTitleScreen() {
		if (titleScreenState == 0) {
			g2.setColor(new Color(92, 92, 255));
			g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
 
			// TITLE NAME — unchanged position
			g2.setFont(g2.getFont().deriveFont(Font.BOLD, 96F));
			String text = "BLUE BOY ADVENTURE";
			int x = GetXForCenteredText(text);
			int y = gp.tileSize * 3;
 
			g2.setColor(Color.black);
			g2.drawString(text, x + 5, y + 5);
			g2.setColor(Color.white);
			g2.drawString(text, x, y);
 
			// BLUE BOY IMAGE — pushed up (was *2, now *1.6 below title)
			x = gp.screenWidth / 2 - (gp.tileSize * 2) / 2;
			y += (int) (gp.tileSize * 1.6);
			g2.drawImage(gp.player.down1, x, y, gp.tileSize * 2, gp.tileSize * 2, null);
 
			// MENU — uniform 42F font, uniform 0.82x tileSize spacing across
			// all 5 rows. First gap from sprite top tightened to 2.6x to
			// compensate for the sprite's new higher position.
			g2.setFont(g2.getFont().deriveFont(Font.BOLD, 42F));
			double rowSpacing = gp.tileSize * 0.82;
 
			text = "NEW GAME";
			x = GetXForCenteredText(text);
			y += gp.tileSize * 2.6;
			g2.setColor(Color.white);
			g2.drawString(text, x + 3, y + 3);
			g2.setColor(Color.black);
			g2.drawString(text, x, y);
			if (commandNum == 0) {
				g2.drawString(">", x - gp.tileSize, y);
			}
 
			text = "LOAD GAME";
			x = GetXForCenteredText(text);
			y += rowSpacing;
			g2.setColor(Color.white);
			g2.drawString(text, x + 3, y + 3);
			g2.setColor(Color.black);
			g2.drawString(text, x, y);
			if (commandNum == 1) {
				g2.drawString(">", x - gp.tileSize, y);
			}
 
			if (gp.currentProfileId != -1) {
				text = "LOGOUT";
				x = GetXForCenteredText(text);
				y += rowSpacing;
				g2.setColor(Color.white);
				g2.drawString(text, x + 3, y + 3);
				g2.setColor(Color.black);
				g2.drawString(text, x, y);
				if (commandNum == 2) {
					g2.drawString(">", x - gp.tileSize, y);
				}
			}
 
			if (gp.currentProfileId != -1) {
				text = "DELETE ACCOUNT";
				x = GetXForCenteredText(text);
				y += rowSpacing;
				g2.setColor(new Color(180, 30, 30));
				g2.drawString(text, x + 3, y + 3);
				g2.setColor(new Color(255, 60, 60));
				g2.drawString(text, x, y);
				if (commandNum == 3) {
					g2.drawString(">", x - gp.tileSize, y);
				}
			}
 
			text = "QUIT";
			x = GetXForCenteredText(text);
			y += rowSpacing;
			g2.setColor(Color.white);
			g2.drawString(text, x + 3, y + 3);
			g2.setColor(Color.black);
			g2.drawString(text, x, y);
			if (commandNum == 4) {
				g2.drawString(">", x - gp.tileSize, y);
			}
		} else if (titleScreenState == 1) {
			g2.setColor(Color.white);
			g2.setFont(g2.getFont().deriveFont(42F));
			String text = "Select Your Class!!";
			int x = GetXForCenteredText(text);
			int y = gp.tileSize * 3;
			g2.drawString(text, x, y);

			text = "FIGHTER";
			x = GetXForCenteredText(text);
			y += gp.tileSize * 3;
//			g2.setColor(Color.white);
			g2.drawString(text, x, y);
			if (commandNum == 0) {
				g2.drawString(">", x - gp.tileSize, y);
			}

			text = "Thief";
			x = GetXForCenteredText(text);
			y += gp.tileSize;
			g2.setColor(Color.white);
			g2.drawString(text, x, y);
			if (commandNum == 1) {
				g2.drawString(">", x - gp.tileSize, y);
			}

			text = "Sorcerer";
			x = GetXForCenteredText(text);
			y += gp.tileSize;
			g2.setColor(Color.white);
			g2.drawString(text, x, y);
			if (commandNum == 2) {
				g2.drawString(">", x - gp.tileSize, y);
			}
			text = "Back";
			x = GetXForCenteredText(text);
			y += gp.tileSize * 2;
			g2.setColor(Color.white);
			g2.drawString(text, x, y);
			if (commandNum == 3) {
				g2.drawString(">", x - gp.tileSize, y);
			}
		}
	}

	public void DrawPauseScreen() {
		g2.setColor(Color.yellow);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 80F));
		String text = "PAUSED";
		int x = GetXForCenteredText(text);
		int y = gp.screenHeight / 2;
		g2.drawString(text, x, y);
	}

	public int GetXForCenteredText(String text) {
		int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
		int x = gp.screenWidth / 2 - length / 2;
		return x;
	}

	private java.util.List<String> WrapText(String text, int maxWidth) {
		java.util.List<String> lines = new java.util.ArrayList<>();
		String[] words = text.split(" ");
		StringBuilder currentLine = new StringBuilder();

		for (String word : words) {
			String candidate = currentLine.length() == 0 ? word : currentLine + " " + word;
			int candidateWidth = (int) g2.getFontMetrics().getStringBounds(candidate, g2).getWidth();
			if (candidateWidth > maxWidth && currentLine.length() > 0) {
				lines.add(currentLine.toString());
				currentLine = new StringBuilder(word);
			} else {
				currentLine = new StringBuilder(candidate);
			}
		}
		if (currentLine.length() > 0) {
			lines.add(currentLine.toString());
		}
		return lines;
	}

	public int GetXForRightText(String text, int tailX) {
		int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
		int x = tailX - length;
		return x;
	}

	public void DrawOptionScreen() {
		g2.setColor(Color.white);
		g2.setFont(g2.getFont().deriveFont(32F));

		// SUBWINDOW
		int frameX = gp.tileSize * 4;
		int frameY = gp.tileSize;
		int frameWidth = gp.tileSize * 8;
		int frameHeight = gp.tileSize * 10;
		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);

		switch (subState) {
		case 0:
			OptionsTop(frameX, frameY);
			break;
		case 1:
			break;
		case 2:
			OptionsControl(frameX, frameY);
			break;
		case 3:
			OptionsEnd(frameX, frameY);
			break;
		}
		gp.keyHandler.enter = false;
	}

	public void OptionsTop(int frameX, int frameY) {
		int textX;
		int textY;

		// TITLE
		String text = "OPTIONS";
		textX = GetXForCenteredText(text);
		textY = frameY + gp.tileSize;
		g2.drawString(text, textX, textY);

		// MUSIC
		textX = frameX + gp.tileSize;
		textY += gp.tileSize;
		g2.drawString("Music", textX, textY);
		if (commandNum == 0) {
			g2.drawString(">", textX - 25, textY);
		}

		// SE
		textY += gp.tileSize;
		g2.drawString("SE", textX, textY);
		if (commandNum == 1) {
			g2.drawString(">", textX - 25, textY);
		}

		// CONTROL
		textY += gp.tileSize;
		g2.drawString("CONTROL", textX, textY);
		if (commandNum == 2) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				subState = 2;
				commandNum = 0;
			}
		}

		// SAVE GAME — NEW ROW
		textY += gp.tileSize;
		g2.drawString("SAVE GAME", textX, textY);
		if (commandNum == 3) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				gp.RefreshSlotStatus();
				gp.gameState = gp.saveSlotState;
				commandNum = 0;
			}
		}

		// END GAME (shifted from commandNum 3 -> 4)
		textY += gp.tileSize;
		g2.drawString("END GAME", textX, textY);
		if (commandNum == 4) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				subState = 3;
				commandNum = 0;
			}
		}

		// BACK (shifted from commandNum 4 -> 5)
		textY += gp.tileSize * 2;
		g2.drawString("Back", textX, textY);
		if (commandNum == 5) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				gp.gameState = gp.playState;
				commandNum = 0;
			}
		}

		// MUSIC VOLUME
		textX = frameX + (int) (gp.tileSize * 4.5);
		textY = frameY + gp.tileSize + 25;
		g2.setStroke(new BasicStroke(2));
		g2.drawRect(textX, textY, 120, 24);
		int volumeWidth = 24 * gp.music.volumeScale;
		g2.fillRect(textX, textY, volumeWidth, 24);

		// SE VOLUME
		textY += gp.tileSize;
		g2.drawRect(textX, textY, 120, 24);
		volumeWidth = 24 * gp.sound.volumeScale;
		g2.fillRect(textX, textY, volumeWidth, 24);

//		gp.config.SaveConfig();
	}

	public void OptionsControl(int frameX, int frameY) {
		int textX;
		int textY;

		// TITLE
		String text = "Control";
		textX = GetXForCenteredText(text);
		textY = frameY + gp.tileSize;
		g2.drawString(text, textX, textY);
		textX = frameX + gp.tileSize;
		textY += gp.tileSize;
		g2.drawString("Move", textX, textY);
		textY += gp.tileSize;
		g2.drawString("Confirm/Attack", textX, textY);
		textY += gp.tileSize;
		g2.drawString("Shoot/Cast", textX, textY);
		textY += gp.tileSize;
		g2.drawString("Character Screen", textX, textY);
		textY += gp.tileSize;
		g2.drawString("Options", textX, textY);
		textY += gp.tileSize;

		textX = frameX + gp.tileSize * 6;
		textY = frameY + gp.tileSize * 2;
		g2.drawString("WASD", textX, textY);
		textY += gp.tileSize;
		g2.drawString("ENTER", textX, textY);
		textY += gp.tileSize;
		g2.drawString("F", textX, textY);
		textY += gp.tileSize;
		g2.drawString("C", textX, textY);
		textY += gp.tileSize;
		g2.drawString("ESCAPE", textX, textY);
		textY += gp.tileSize;

		// BACK
		textX = frameX + gp.tileSize;
		textY = frameY + gp.tileSize * 9;
		g2.drawString("Back", textX, textY);
		if (commandNum == 0) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				subState = 0;
				commandNum = 2;
			}
		}
	}

	public void OptionsEnd(int frameX, int frameY) {
		int textX = frameX + gp.tileSize;
		int textY = frameY + gp.tileSize * 3;
		String currentDialogue = "Quit the game and \nreturn to the title screen?";
		for (String line : currentDialogue.split("\n")) {
			g2.drawString(line, textX, textY);
			textY += 40;
		}
		// YES
		String text = "Yes";
		textX = GetXForCenteredText(text);
		textY += gp.tileSize * 3;
		g2.drawString(text, textX, textY);
		if (commandNum == 0) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				subState = 0;
				gp.StopMusic();
				gp.gameState = gp.titleState;
			}
		}
		// NO
		text = "No";
		textX = GetXForCenteredText(text);
		textY += gp.tileSize;
		g2.drawString(text, textX, textY);
		if (commandNum == 1) {
			g2.drawString(">", textX - 25, textY);
			if (gp.keyHandler.enter == true) {
				subState = 0;
				commandNum = 3;
			}
		}
	}

	public void DrawTradeScreen() {
		switch (subState) {
		case 0:
			TradeSelect();
			break;
		case 1:
			TradeBuy();
			break;
		case 2:
			TradeSell();
			break;
		}
		gp.keyHandler.enter = false;
	}

	public void TradeSelect() {
		npc.dialougeSet = 0;
		DrawDialouge();
		// DRAW WINDOW
		int x = gp.tileSize * 12;
		int y = gp.tileSize * 6;
		int width = gp.tileSize * 3;
		int height = (int) (gp.tileSize * 3.5);
		DrawSubWindow(x, y, width, height);

		// DRAW TEXT
		x += gp.tileSize;
		y += gp.tileSize;
		g2.drawString("Buy", x, y);
		if (commandNum == 0) {
			g2.drawString(">", x - 24, y);
			if (gp.keyHandler.enter == true) {
				subState = 1;
			}
		}
		y += gp.tileSize;
		g2.drawString("Sell", x, y);
		if (commandNum == 1) {
			g2.drawString(">", x - 24, y);
			if (gp.keyHandler.enter == true) {
				subState = 2;
			}
		}
		y += gp.tileSize;
		g2.drawString("Leave", x, y);
		if (commandNum == 2) {
			g2.drawString(">", x - 24, y);
			if (gp.keyHandler.enter == true) {
				commandNum = 0;
				npc.StartDialogue(npc, 1);
			}
		}

	}

	public void TradeBuy() {
		// DRAW PLAYER INVENTORY
		DrawInventory(gp.player, false);
		// DRAW NPC INVENTORY
		DrawInventory(npc, true);

		// DRAW HINT WINDOW
		int x = gp.tileSize * 2;
		int y = gp.tileSize * 9;
		int width = gp.tileSize * 6;
		int height = gp.tileSize * 2;
		DrawSubWindow(x, y, width, height);
		g2.drawString("[ESC] Back", x + 24, y + 60);

		// DRAW PLAYER COIN WINDOW
		x = gp.tileSize * 9;
		y = gp.tileSize * 9;
		width = gp.tileSize * 6;
		height = gp.tileSize * 2;
		DrawSubWindow(x, y, width, height);
		g2.drawString("Your Coin: " + gp.player.coin, x + 24, y + 60);

		// DRAW PRICE WINDOW
		int itemIndex = GetItemIndexOnSlot(npcSlotCol, npcSlotRow);
		if (itemIndex < npc.inventory.size()) {
			x = (int) (gp.tileSize * 5.5);
			y = (int) (gp.tileSize * 5.5);
			width = (int) (gp.tileSize * 2.5);
			height = gp.tileSize;
			DrawSubWindow(x, y, width, height);
			g2.drawImage(coin, x + 10, y + 8, 32, 32, null);

			int price = npc.inventory.get(itemIndex).price;
			String text = "" + price;
			x = GetXForRightText(text, gp.tileSize * 8 - 20);
			g2.drawString(text, x, y + 34);
			// BUY AN ITEM
			if (gp.keyHandler.enter == true) {
				if (npc.inventory.get(itemIndex).price > gp.player.coin) {
					subState = 0;
					npc.StartDialogue(npc, 2);
				} else {
					if (gp.player.CanObtainItem(npc.inventory.get(itemIndex)) == true) {
						gp.player.coin -= npc.inventory.get(itemIndex).price;
					} else {
						subState = 0;
						npc.StartDialogue(npc, 3);
					}
				}
			}
		}
	}

	public void TradeSell() {
		// DRAW PLAYER INVENTORY
		DrawInventory(gp.player, true);
		int x;
		int y;
		int width;
		int height;

		// DRAW HINT WINDOW
		x = gp.tileSize * 2;
		y = gp.tileSize * 9;
		width = gp.tileSize * 6;
		height = gp.tileSize * 2;
		DrawSubWindow(x, y, width, height);
		g2.drawString("[ESC] Back", x + 24, y + 60);

		// DRAW PLAYER COIN WINDOW
		x = gp.tileSize * 9;
		y = gp.tileSize * 9;
		width = gp.tileSize * 6;
		height = gp.tileSize * 2;
		DrawSubWindow(x, y, width, height);
		g2.drawString("Your Coin: " + gp.player.coin, x + 24, y + 60);

		// DRAW PRICE WINDOW
		int itemIndex = GetItemIndexOnSlot(playerSlotCol, playerSlotRow);
		if (itemIndex < gp.player.inventory.size()) {
			x = (int) (gp.tileSize * 12.5);
			y = (int) (gp.tileSize * 5.5);
			width = (int) (gp.tileSize * 2.5);
			height = gp.tileSize;
			DrawSubWindow(x, y, width, height);
			g2.drawImage(coin, x + 10, y + 8, 32, 32, null);

			int price = gp.player.inventory.get(itemIndex).price / 2;
			String text = "" + price;
			x = GetXForRightText(text, gp.tileSize * 15 - 20);
			g2.drawString(text, x, y + 34);
			// SELL AN ITEM
			if (gp.keyHandler.enter == true) {
				if (gp.player.inventory.get(itemIndex) == gp.player.currentWeapon
						|| gp.player.inventory.get(itemIndex) == gp.player.currentShield) {
					commandNum = 0;
					subState = 0;
					npc.StartDialogue(npc, 4);
				} else {
					if (gp.player.inventory.get(itemIndex).stack > 1) {
						gp.player.inventory.get(itemIndex).stack--;
					} else {
						gp.player.inventory.remove(itemIndex);
					}
					gp.player.coin += price;
				}
			}
		}
	}

	public void DrawSleepScreen() {
		counter++;
		if (counter < 120) {
			gp.eManager.light.filterAlpha += 0.01f;
			if (gp.eManager.light.filterAlpha > 1f) {
				gp.eManager.light.filterAlpha = 1f;
			}
		}
		if (counter >= 120) {
			gp.eManager.light.filterAlpha -= 0.01f;
			if (gp.eManager.light.filterAlpha <= 0f) {
				gp.eManager.light.filterAlpha = 0f;
				counter = 0;
				gp.eManager.light.dayState = gp.eManager.light.day;
				gp.eManager.light.dayCounter = 0;
				gp.gameState = gp.playState;
				gp.player.GetPlayerImage();
			}
		}

		// Draw background based on blackout setting
		if (gp.SleepScreenBlackoutEnabled) {
			// Complete blackout - only text visible
			g2.setColor(new Color(0, 0, 0, 255)); // Fully opaque black
		} else {
			// Semi-transparent - entities still visible
			g2.setColor(new Color(0, 0, 0, 150)); // Semi-transparent
		}
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		int x;
		int y;
		String text;
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 110F));
		text = "Sleeping...";
		// SHADOW
		g2.setColor(Color.black);
		x = GetXForCenteredText(text);
		y = gp.tileSize * 4;
		g2.drawString(text, x + 5, y + 5);
		// MAIN
		g2.setColor(Color.white);
		g2.drawString(text, x, y);
	}

	private void DrawSlotGrid(String title, boolean isSaveScreen) {
		// BACKGROUND
		g2.setColor(new Color(0, 0, 0, 180));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		// TITLE
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 48F));
		g2.setColor(Color.white);
		int titleX = GetXForCenteredText(title);
		int titleY = gp.tileSize * 2;
		g2.drawString(title, titleX, titleY);

		// FRAME — three slots laid out horizontally, same visual language
		// as DrawInventory's bordered subwindow + individual slot boxes.
		int frameWidth = gp.tileSize * 11;
		int frameHeight = gp.tileSize * 4;
		int frameX = gp.screenWidth / 2 - frameWidth / 2;
		int frameY = gp.tileSize * 4;
		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);

		int slotSize = gp.tileSize * 2;
		int slotGap = gp.tileSize / 2;
		int totalSlotsWidth = (slotSize * 3) + (slotGap * 2);
		int slotStartX = frameX + (frameWidth - totalSlotsWidth) / 2;
		int slotY = frameY + gp.tileSize;

		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));

		for (int i = 0; i < 3; i++) {
			int slotNum = i + 1;
			int slotX = slotStartX + (i * (slotSize + slotGap));
			boolean occupied = gp.slotStatus[slotNum];

			// SLOT BOX — green tint if occupied (matches your equipped-item
			// highlight color from DrawInventory: new Color(118, 240, 90)),
			// dark/empty tint otherwise.
			if (occupied) {
				g2.setColor(new Color(118, 240, 90, 90));
			} else {
				g2.setColor(new Color(60, 60, 60, 120));
			}
			g2.fillRoundRect(slotX, slotY, slotSize, slotSize, 10, 10);

			g2.setColor(Color.white);
			g2.setStroke(new BasicStroke(2));
			g2.drawRoundRect(slotX, slotY, slotSize, slotSize, 10, 10);

			// SLOT LABEL
			String slotLabel = "SLOT " + slotNum;
			int labelX = slotX + (slotSize / 2) - (g2.getFontMetrics().stringWidth(slotLabel) / 2);
			int labelY = slotY + (slotSize / 2) - 10;
			g2.drawString(slotLabel, labelX, labelY);

			// STATUS LABEL — bare status only, no level/playtime per spec
			String statusLabel = occupied ? "IN USE" : "EMPTY";
			int statusX = slotX + (slotSize / 2) - (g2.getFontMetrics().stringWidth(statusLabel) / 2);
			int statusY = labelY + 30;
			g2.drawString(statusLabel, statusX, statusY);

			// CURSOR — orange outline on selected slot, same as DrawInventory's cursor
			if (commandNum == i) {
				g2.setColor(Color.orange);
				g2.setStroke(new BasicStroke(3));
				g2.drawRoundRect(slotX - 4, slotY - 4, slotSize + 8, slotSize + 8, 14, 14);
			}
		}

		// HINT TEXT — context-sensitive based on save vs load and slot state
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 24F));
		g2.setColor(Color.yellow);
		String hint;
		boolean selectedOccupied = gp.slotStatus[commandNum + 1];
		if (isSaveScreen) {
			hint = selectedOccupied ? "ENTER = Overwrite this slot   |   ESC = Back"
					: "ENTER = Save to this slot   |   ESC = Back";
		} else {
			hint = selectedOccupied ? "ENTER = Load this slot   |   ESC = Back" : "This slot is empty   |   ESC = Back";
		}
		int hintX = GetXForCenteredText(hint);
		int hintY = frameY + frameHeight + gp.tileSize;
		g2.drawString(hint, hintX, hintY);
	}

	public void DrawSaveSlotScreen() {
		DrawSlotGrid("SAVE GAME", true);
	}

	public void DrawLoadSlotScreen() {
		DrawSlotGrid("LOAD GAME", false);
	}
	
	public void DrawDeleteConfirmPasswordScreen() {
		g2.setColor(new Color(92, 92, 255));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
 
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 48F));
		g2.setColor(new Color(255, 60, 60));
		String title = "DELETE ACCOUNT";
		int x = GetXForCenteredText(title);
		g2.drawString(title, x, gp.tileSize * 2);
 
		int frameX = (int) (gp.tileSize * 2.5);
		int frameY = gp.tileSize * 3;
		int frameWidth = gp.tileSize * 11;
		int frameHeight = gp.tileSize * 5; // was 4 — extra room for corrected spacing
		DrawSubWindow(frameX, frameY, frameWidth, frameHeight);
 
		int innerMaxWidth = frameWidth - 40; // 20px padding each side
		int textX = frameX + 20;
		int lineY = frameY + 50; // first line baseline
 
		// WARNING LINES — font 28, verified 40px gap between lines
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));
		g2.setColor(Color.white);
		g2.drawString("This action is PERMANENT and cannot be undone.", textX, lineY);
		lineY += 40;
		g2.drawString("All save data across all 3 slots will be lost.", textX, lineY);
		lineY += 55; // larger gap before the next section — visually separates
		             // the warning text from the input field below it
 
		// PASSWORD INPUT — label and masked input wrapped together so long
		// password lengths can never overflow the box width
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 32F));
		g2.setColor(Color.yellow);
		String maskedPass = "*".repeat(typedPassword.length());
		java.util.List<String> passwordLines = WrapText("Re-enter your password: " + maskedPass, innerMaxWidth);
		for (String line : passwordLines) {
			g2.drawString(line, textX, lineY);
			lineY += 38;
		}
		lineY += 15; // breathing room before the next section
 
		// STATUS MESSAGE — wrapped, same pattern, only drawn if present
		if (!loginMessage.isEmpty()) {
			g2.setFont(g2.getFont().deriveFont(26F));
			g2.setColor(new Color(255, 100, 100));
			java.util.List<String> wrapped = WrapText(loginMessage, innerMaxWidth);
			for (String line : wrapped) {
				g2.drawString(line, textX, lineY);
				lineY += 30;
			}
		}
 
		// HINT — pinned to the bottom of the box using frameHeight, NOT a
		// running lineY tally, so it can never be pushed out of the frame
		// by a long status message above it (same defensive pattern as the
		// login screen's hint row).
		g2.setFont(g2.getFont().deriveFont(22F));
		g2.setColor(new Color(255, 255, 255, 180));
		g2.drawString("ENTER = Confirm   |   ESC = Cancel", textX, frameY + frameHeight - 15);
	}
 
	public void DrawDeleteConfirmYesNoScreen() {
		g2.setColor(new Color(92, 92, 255));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
 
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 44F));
		g2.setColor(new Color(255, 60, 60));
		String title = "ARE YOU ABSOLUTELY SURE?";
		int x = GetXForCenteredText(title);
		int y = gp.tileSize * 3;
		g2.drawString(title, x, y);
 
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));
		g2.setColor(Color.white);
		String warning = "This will permanently delete your account and ALL save data.";
		x = GetXForCenteredText(warning);
		y += gp.tileSize;
		g2.drawString(warning, x, y);
 
		// YES
		String yesText = "YES, DELETE MY ACCOUNT";
		x = GetXForCenteredText(yesText);
		y += gp.tileSize * 2;
		g2.setColor(commandNum == 0 ? new Color(255, 60, 60) : Color.white);
		g2.drawString(yesText, x, y);
		if (commandNum == 0) {
			g2.drawString(">", x - gp.tileSize, y);
		}
 
		// NO
		String noText = "NO, GO BACK";
		x = GetXForCenteredText(noText);
		y += gp.tileSize;
		g2.setColor(commandNum == 1 ? Color.yellow : Color.white);
		g2.drawString(noText, x, y);
		if (commandNum == 1) {
			g2.drawString(">", x - gp.tileSize, y);
		}
 
		g2.setFont(g2.getFont().deriveFont(22F));
		g2.setColor(new Color(255, 255, 255, 180));
		String hint = "W/S = Select   |   ENTER = Confirm   |   ESC = Cancel";
		x = GetXForCenteredText(hint);
		y += gp.tileSize * 2;
		g2.drawString(hint, x, y);
	}
}
