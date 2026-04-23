package Entity;

import Main.GamePanel;

public class PlayerDummy extends Entity {
	public static final String npcName = "Player Dummy";

	public PlayerDummy(GamePanel gp) {
		super(gp);
		name = npcName;
		GetPlayerImage();
	}

	public void GetPlayerImage() {
		up1 = Setup("/Player/boy_up_1", gp.tileSize, gp.tileSize);
		up2 = Setup("/Player/boy_up_2", gp.tileSize, gp.tileSize);
		down1 = Setup("/Player/boy_down_1", gp.tileSize, gp.tileSize);
		down2 = Setup("/Player/boy_down_2", gp.tileSize, gp.tileSize);
		left1 = Setup("/Player/boy_left_1", gp.tileSize, gp.tileSize);
		left2 = Setup("/Player/boy_left_2", gp.tileSize, gp.tileSize);
		right1 = Setup("/Player/boy_right_1", gp.tileSize, gp.tileSize);
		right2 = Setup("/Player/boy_right_2", gp.tileSize, gp.tileSize);
	}
}
