package Interactives;

import Main.GamePanel;

public class I_Trunk extends InteractiveTiles {
	GamePanel gp;

	public I_Trunk(GamePanel gp, int col, int row) {
		super(gp, col, row);
		this.gp = gp;
		this.worldX = gp.tileSize * col;
		this.worldY = gp.tileSize * row;
		down1 = Setup("/Interactives/trunk", gp.tileSize, gp.tileSize);
		solidArea.x = 0;
		solidArea.y = 0;
		solidArea.width = 0;
		solidArea.height = 0;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
	}
}
