package Main;

import Entity.Entity;

public class CollisionChecker {
	GamePanel gamePanel;

	public CollisionChecker(GamePanel gamePanel) {
		this.gamePanel = gamePanel;
	}

	public void CheckTile(Entity entity) {
		int entityLeftWorldX = entity.worldX + entity.solidArea.x;
		int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
		int entityTopWorldY = entity.worldY + entity.solidArea.y;
		int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;
		int entityLeftCol = entityLeftWorldX / gamePanel.tileSize;
		int entityRightCol = entityRightWorldX / gamePanel.tileSize;
		int entityTopRow = entityTopWorldY / gamePanel.tileSize;
		int entityBottomRow = entityBottomWorldY / gamePanel.tileSize;
		int tileNum1, tileNum2;

		// Use a temporal variable to store the direction when its being knockbacked
		String direction = entity.direction;
		if (entity.knockBack == true) {
			direction = entity.knockBackDirection;
		}
		switch (direction) {
		case "up":
			entityTopRow = (entityTopWorldY - entity.speed) / gamePanel.tileSize;
			tileNum1 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityLeftCol][entityTopRow];
			tileNum2 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityRightCol][entityTopRow];
			if (gamePanel.tileM.tile[tileNum1].collision == true || gamePanel.tileM.tile[tileNum2].collision == true) {
				entity.collisionOn = true;
			}
			break;
		case "down":
			entityBottomRow = (entityBottomWorldY + entity.speed) / gamePanel.tileSize;
			tileNum1 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityLeftCol][entityBottomRow];
			tileNum2 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityRightCol][entityBottomRow];
			if (gamePanel.tileM.tile[tileNum1].collision == true || gamePanel.tileM.tile[tileNum2].collision == true) {
				entity.collisionOn = true;
			}
			break;
		case "left":
			entityLeftCol = (entityLeftWorldX - entity.speed) / gamePanel.tileSize;
			tileNum1 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityLeftCol][entityTopRow];
			tileNum2 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityLeftCol][entityBottomRow];
			if (gamePanel.tileM.tile[tileNum1].collision == true || gamePanel.tileM.tile[tileNum2].collision == true) {
				entity.collisionOn = true;
			}
			break;
		case "right":
			entityRightCol = (entityRightWorldX + entity.speed) / gamePanel.tileSize;
			tileNum1 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityRightCol][entityTopRow];
			tileNum2 = gamePanel.tileM.mapTile[gamePanel.currentMap][entityRightCol][entityBottomRow];
			if (gamePanel.tileM.tile[tileNum1].collision == true || gamePanel.tileM.tile[tileNum2].collision == true) {
				entity.collisionOn = true;
			}
			break;
		}
	}

	public int CheckObject(Entity entity, boolean player) {
		int index = 999;
		// Use a temporal variable to store the direction when its being knockbacked
		String direction = entity.direction;
		if (entity.knockBack == true) {
			direction = entity.knockBackDirection;
		}
		for (int i = 0; i < gamePanel.obj[1].length; i++) {
			if (gamePanel.obj[gamePanel.currentMap][i] != null) {
				// Entity's solid area
				entity.solidArea.x = entity.worldX + entity.solidArea.x;
				entity.solidArea.y = entity.worldY + entity.solidArea.y;

				// Object's solid area
				gamePanel.obj[gamePanel.currentMap][i].solidArea.x = gamePanel.obj[gamePanel.currentMap][i].worldX
						+ gamePanel.obj[gamePanel.currentMap][i].solidArea.x;
				gamePanel.obj[gamePanel.currentMap][i].solidArea.y = gamePanel.obj[gamePanel.currentMap][i].worldY
						+ gamePanel.obj[gamePanel.currentMap][i].solidArea.y;

				switch (direction) {
				case "up":
					entity.solidArea.y -= entity.speed;
					break;
				case "down":
					entity.solidArea.y += entity.speed;
					break;
				case "left":
					entity.solidArea.x -= entity.speed;
					break;
				case "right":
					entity.solidArea.x += entity.speed;
					break;
				}
				if (entity.solidArea.intersects(gamePanel.obj[gamePanel.currentMap][i].solidArea)) {
					if (gamePanel.obj[gamePanel.currentMap][i].collision == true) {
						entity.collisionOn = true;
					}
					if (player == true) {
						index = i;
					}
				}
				entity.solidArea.x = entity.solidAreaDefaultX;
				entity.solidArea.y = entity.solidAreaDefaultY;
				gamePanel.obj[gamePanel.currentMap][i].solidArea.x = gamePanel.obj[gamePanel.currentMap][i].solidAreaDefaultX;
				gamePanel.obj[gamePanel.currentMap][i].solidArea.y = gamePanel.obj[gamePanel.currentMap][i].solidAreaDefaultY;

			}
		}
		return index;
	}

	public int EntityCollision(Entity entity, Entity[][] target) {
		int index = 999;
		// Use a temporal variable to store the direction when its being knockbacked
		String direction = entity.direction;
		if (entity.knockBack == true) {
			direction = entity.knockBackDirection;
		}
		for (int i = 0; i < target[1].length; i++) {
			if (target[gamePanel.currentMap][i] != null) {
				// Entity's solid area
				entity.solidArea.x = entity.worldX + entity.solidArea.x;
				entity.solidArea.y = entity.worldY + entity.solidArea.y;

				// Object's solid area
				target[gamePanel.currentMap][i].solidArea.x = target[gamePanel.currentMap][i].worldX
						+ target[gamePanel.currentMap][i].solidArea.x;
				target[gamePanel.currentMap][i].solidArea.y = target[gamePanel.currentMap][i].worldY
						+ target[gamePanel.currentMap][i].solidArea.y;

				switch (direction) {
				case "up":
					entity.solidArea.y -= entity.speed;
					break;
				case "down":
					entity.solidArea.y += entity.speed;
					break;
				case "left":
					entity.solidArea.x -= entity.speed;
					break;
				case "right":
					entity.solidArea.x += entity.speed;
					break;
				}
				if (entity.solidArea.intersects(target[gamePanel.currentMap][i].solidArea)) {
					if (target[gamePanel.currentMap][i] != entity) {
						entity.collisionOn = true;

						index = i;
					}

				}
				entity.solidArea.x = entity.solidAreaDefaultX;
				entity.solidArea.y = entity.solidAreaDefaultY;
				target[gamePanel.currentMap][i].solidArea.x = target[gamePanel.currentMap][i].solidAreaDefaultX;
				target[gamePanel.currentMap][i].solidArea.y = target[gamePanel.currentMap][i].solidAreaDefaultY;

			}
		}
		return index;
	}

	public boolean PlayerCollision(Entity entity) {

		boolean contactPlayer = false;
		// Entity's solid area
		entity.solidArea.x = entity.worldX + entity.solidArea.x;
		entity.solidArea.y = entity.worldY + entity.solidArea.y;

		// Object's solid area
		gamePanel.player.solidArea.x = gamePanel.player.worldX + gamePanel.player.solidArea.x;
		gamePanel.player.solidArea.y = gamePanel.player.worldY + gamePanel.player.solidArea.y;

		switch (entity.direction) {
		case "up":
			entity.solidArea.y -= entity.speed;
			break;
		case "down":
			entity.solidArea.y += entity.speed;
			break;
		case "left":
			entity.solidArea.x -= entity.speed;
			break;
		case "right":
			entity.solidArea.x += entity.speed;
			break;
		}
		if (entity.solidArea.intersects(gamePanel.player.solidArea)) {

			entity.collisionOn = true;
			contactPlayer = true;
		}
		entity.solidArea.x = entity.solidAreaDefaultX;
		entity.solidArea.y = entity.solidAreaDefaultY;
		gamePanel.player.solidArea.x = gamePanel.player.solidAreaDefaultX;
		gamePanel.player.solidArea.y = gamePanel.player.solidAreaDefaultY;
		return contactPlayer;

	}
}