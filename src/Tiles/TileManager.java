package Tiles;

import java.awt.Color;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Main.GamePanel;
import Main.UtilityTools;

public class TileManager {
	GamePanel gamePanel;
	public Tile[] tile;
	public int mapTile[][][];
	boolean drawPath = false;
	ArrayList<String> fileNames = new ArrayList<String>();
	ArrayList<String> collisionStatus = new ArrayList<String>();

	public TileManager(GamePanel gamePanel) {
		this.gamePanel = gamePanel;
		InputStream is = getClass().getResourceAsStream("/Maps/tiledata.txt");
		BufferedReader br = new BufferedReader(new InputStreamReader(is));
		String line;
		try {
			while ((line = br.readLine()) != null) {
				fileNames.add(line);
				collisionStatus.add(br.readLine());
			}
			br.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		tile = new Tile[fileNames.size()];
		getTileImage();
		is = getClass().getResourceAsStream("/Maps/worldmap.txt");
		br = new BufferedReader(new InputStreamReader(is));
		try {
			String line2 = br.readLine();
			String maxTile[] = line2.split(" ");
			gamePanel.maxWorldCol = maxTile.length;
			gamePanel.maxWorldRow = maxTile.length;
			mapTile = new int[gamePanel.maxMap][gamePanel.maxWorldCol][gamePanel.maxWorldRow];
			br.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		LoadMap("/Maps/worldmap.txt", 0);
		LoadMap("/Maps/indoor01.txt", 1);
		LoadMap("/Maps/dungeon01.txt", 2);
		LoadMap("/Maps/dungeon02.txt", 3);
	}

	public void getTileImage() {
		for (int i = 0; i < fileNames.size(); i++) {
			String fileName;
			boolean collision;
			fileName = fileNames.get(i);
			if (collisionStatus.get(i).equals("true")) {
				collision = true;
			} else {
				collision = false;
			}
			Setup(i, fileName, collision);
		}

		// PlaceHolder
//		Setup(0, "grass00", false);
//		Setup(1, "grass00", false);
//		Setup(2, "grass00", false);
//		Setup(3, "grass00", false);
//		Setup(4, "grass00", false);
//		Setup(5, "grass00", false);
//		Setup(6, "grass00", false);
//		Setup(7, "grass00", false);
//		Setup(8, "grass00", false);
//		Setup(9, "grass00", false);
//		Setup(10, "grass00", false);
//		Setup(11, "grass01", false);
//		Setup(12, "water00", true);
//		Setup(13, "water01", true);
//		Setup(14, "water02", true);
//		Setup(15, "water03", true);
//		Setup(16, "water04", true);
//		Setup(17, "water05", true);
//		Setup(18, "water06", true);
//		Setup(19, "water07", true);
//		Setup(20, "water08", true);
//		Setup(21, "water09", true);
//		Setup(22, "water10", true);
//		Setup(23, "water11", true);
//		Setup(24, "water12", true);
//		Setup(25, "water13", true);
//		Setup(26, "road00", false);
//		Setup(27, "road01", false);
//		Setup(28, "road02", false);
//		Setup(29, "road03", false);
//		Setup(30, "road04", false);
//		Setup(31, "road05", false);
//		Setup(32, "road06", false);
//		Setup(33, "road07", false);
//		Setup(34, "road08", false);
//		Setup(35, "road09", false);
//		Setup(36, "road10", false);
//		Setup(37, "road11", false);
//		Setup(38, "road12", false);
//		Setup(39, "earth", false);
//		Setup(40, "wall", true);
//		Setup(41, "tree", true);
//		Setup(42, "hut", false);
//		Setup(43, "floor01", false);
//		Setup(44, "table01", true);

	}

	public void Setup(int index, String imageName, boolean collision) {
		UtilityTools uTool = new UtilityTools();
		try {
			tile[index] = new Tile();
			tile[index].image = ImageIO.read(getClass().getResourceAsStream("/Tiles/" + imageName));
			tile[index].image = uTool.scaleImage(tile[index].image, gamePanel.tileSize, gamePanel.tileSize);
			tile[index].collision = collision;

		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	public void LoadMap(String filePath, int map) {
		try {
			InputStream is = getClass().getResourceAsStream(filePath);
			BufferedReader br = new BufferedReader(new InputStreamReader(is));

			int col = 0;
			int row = 0;
			while (col < gamePanel.maxWorldCol && row < gamePanel.maxWorldRow) {
				String line = br.readLine();
				while (col < gamePanel.maxWorldCol) {
					String numbers[] = line.split(" ");
					int num = Integer.parseInt(numbers[col]);

					mapTile[map][col][row] = num;
					col++;
				}
				if (col == gamePanel.maxWorldCol) {
					col = 0;
					row++;
				}
			}
			br.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void Draw(Graphics g2) {
		int worldCol = 0, worldRow = 0;
		while (worldCol < gamePanel.maxWorldCol && worldRow < gamePanel.maxWorldRow) {
			int tileNum = mapTile[gamePanel.currentMap][worldCol][worldRow];

			int worldX = worldCol * gamePanel.tileSize;
			int worldY = worldRow * gamePanel.tileSize;
			int screenX = worldX - gamePanel.player.worldX + gamePanel.player.screenX;
			int screenY = worldY - gamePanel.player.worldY + gamePanel.player.screenY;

			if (worldX + gamePanel.tileSize > gamePanel.player.worldX - gamePanel.player.screenX
					&& worldX - gamePanel.tileSize < gamePanel.player.worldX + gamePanel.player.screenX
					&& worldY + gamePanel.tileSize > gamePanel.player.worldY - gamePanel.player.screenY
					&& worldY - gamePanel.tileSize < gamePanel.player.worldY + gamePanel.player.screenY) {

				g2.drawImage(tile[tileNum].image, screenX, screenY, null);
			}
			worldCol++;

			if (worldCol == gamePanel.maxWorldCol) {
				worldCol = 0;

				worldRow++;

			}
		}
		if (drawPath == true) {
			g2.setColor(new Color(255, 0, 0, 70));
			for (int i = 0; i < gamePanel.pFind.pathList.size(); i++) {
				int worldX = gamePanel.pFind.pathList.get(i).col * gamePanel.tileSize;
				int worldY = gamePanel.pFind.pathList.get(i).row * gamePanel.tileSize;
				int screenX = worldX - gamePanel.player.worldX + gamePanel.player.screenX;
				int screenY = worldY - gamePanel.player.worldY + gamePanel.player.screenY;
				g2.fillRect(screenX, screenY, gamePanel.tileSize, gamePanel.tileSize);
			}
		}
	}
}
