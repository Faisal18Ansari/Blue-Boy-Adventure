package Tiles;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import Main.GamePanel;

public class Map extends TileManager {

	GamePanel gp;
	BufferedImage worldMap[];
	public boolean miniMapOn = false;

	public Map(GamePanel gp) {
		super(gp);
		this.gp = gp;
		CreateWorldMap();
	}

	public void CreateWorldMap() {
		worldMap = new BufferedImage[gp.maxMap];

		int worldMapWidth = gp.tileSize * gp.maxWorldCol;
		int worldMapHeight = gp.tileSize * gp.maxWorldRow;
		for (int i = 0; i < gp.maxMap; i++) {
			worldMap[i] = new BufferedImage(worldMapWidth, worldMapHeight, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = (Graphics2D) worldMap[i].createGraphics();
			int col = 0;
			int row = 0;
			while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
				int tileNum = mapTile[i][col][row];
				int x = gp.tileSize * col;
				int y = gp.tileSize * row;
				g2.drawImage(tile[tileNum].image, x, y, null);
				col++;
				if (col == gp.maxWorldCol) {
					col = 0;
					row++;
				}
			}
			g2.dispose();
		}
	}

	public void DrawFullMapScreen(Graphics2D g2) {
		// Background Color
		g2.setColor(Color.black);
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		// Draw Map
		int width = 500;
		int height = 500;
		int x = gp.screenWidth / 2 - width / 2;
		int y = gp.screenHeight / 2 - height / 2;
		g2.drawImage(worldMap[gp.currentMap], x, y, width, height, null);
		// Draw Player
		double scale = (double) (gp.tileSize * gp.maxWorldCol) / width;
		int playerX = (int) (x + gp.player.worldX / scale);
		int playerY = (int) (y + gp.player.worldY / scale);
		int playerSize = (int) (gp.tileSize / scale);
		g2.drawImage(gp.player.down1, playerX, playerY, playerSize, playerSize, null);

		// HINT
		g2.setFont(gp.ui.maruMonica.deriveFont(32F));
		g2.setColor(Color.white);
		String text = "Press M to close";
		g2.drawString(text, 550, 550);
	}

	public void DrawMiniMap(Graphics2D g2) {
		if (miniMapOn == true) {
			int width = 200;
			int height = 200;
			int x = gp.screenWidth - width - 50;
			int y = 50;
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
			g2.drawImage(worldMap[gp.currentMap], x, y, width, height, null);
			// Draw Player
			double scale = (double) (gp.tileSize * gp.maxWorldCol) / width;
			int playerX = (int) (x + gp.player.worldX / scale);
			int playerY = (int) (y + gp.player.worldY / scale);
			int playerSize = (int) (gp.tileSize / 4);
			g2.drawImage(gp.player.down1, playerX - 3, playerY - 3, playerSize, playerSize, null);
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
		}
	}
}
