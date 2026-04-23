package Main;

import java.awt.event.*;

public class KeyHandler implements KeyListener {
	GamePanel gp;
	public boolean up, down, left, right, enter, attack, shot, space;
	public boolean godModeOn = false;

	public KeyHandler(GamePanel gp) {
		this.gp = gp;
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
		int code = e.getKeyCode();

//	TITLE STATE
		if (gp.gameState == gp.titleState) {
			TitleState(code);
		}

		// PLAY STATE
		else if (gp.gameState == gp.playState) {
			PlayState(code);
		}

		// PAUSE STATE
		else if (gp.gameState == gp.pauseState) {
			PauseState(code);
		}

		// DIALOGUE STATE
		else if (gp.gameState == gp.dialougeState || gp.gameState == gp.cutsceneState) {
			DialogueState(code);
		}

		// CHARACTER STATE
		else if (gp.gameState == gp.characterState) {
			CharacterState(code);
		}
		// OPTION STATE
		else if (gp.gameState == gp.optionState) {
			OptionState(code);
		}
		// GAME OVER STATE
		else if (gp.gameState == gp.gameOverState) {
			GameOverState(code);
		}
		// TRADE STATE
		else if (gp.gameState == gp.tradeState) {
			TradeState(code);
		}
		// MAP STATE
		else if (gp.gameState == gp.mapState) {
			MapState(code);
		}
	}

	public void MapState(int code) {
		if (code == KeyEvent.VK_M) {
			gp.gameState = gp.playState;
		}
	}

	public void TradeState(int code) {
		if (code == KeyEvent.VK_ENTER) {
			enter = true;
		}
		if (gp.ui.subState == 0) {
			if (code == KeyEvent.VK_W) {
				gp.ui.commandNum--;
				if (gp.ui.commandNum < 0) {
					gp.ui.commandNum = 2;
				}
				gp.PlaySE(9);
			}
			if (code == KeyEvent.VK_S) {
				gp.ui.commandNum++;
				if (gp.ui.commandNum > 2) {
					gp.ui.commandNum = 0;
				}
				gp.PlaySE(9);
			}
		}
		if (gp.ui.subState == 1) {
			NPCInventory(code);
			if (code == KeyEvent.VK_ESCAPE) {
				gp.ui.subState = 0;
			}
		}
		if (gp.ui.subState == 2) {
			PlayerInventory(code);
			if (code == KeyEvent.VK_ESCAPE) {
				gp.ui.subState = 0;
			}
		}
	}

	public void GameOverState(int code) {
		if (code == KeyEvent.VK_W) {
			gp.ui.commandNum--;
			if (gp.ui.commandNum < 0) {
				gp.ui.commandNum = 1;
			}
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_S) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 1) {
				gp.ui.commandNum = 0;
			}
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				gp.ui.commandNum = -1;
				gp.gameState = gp.playState;
				gp.Retry();
			} else if (gp.ui.commandNum == 1) {
				gp.ui.commandNum = -1;
				gp.gameState = gp.titleState;
				gp.Restart();
			}
		}
	}

	public void TitleState(int code) {
		if (gp.ui.titleScreenState == 0) {
			if (code == KeyEvent.VK_W) {
				gp.ui.commandNum--;
				if (gp.ui.commandNum < 0) {
					gp.ui.commandNum = 2;
				}
			}
			if (code == KeyEvent.VK_S) {
				gp.ui.commandNum++;
				if (gp.ui.commandNum > 2) {
					gp.ui.commandNum = 0;
				}
			}
			if (code == KeyEvent.VK_ENTER) {
				if (gp.ui.commandNum == 0) {
					gp.ui.titleScreenState = 1;
				}
				if (gp.ui.commandNum == 1) {
					gp.saveLoad.Load();
					gp.gameState = gp.playState;
					gp.PlayMusic(0);
				}
				if (gp.ui.commandNum == 2) {
					System.exit(0);
				}
			}
		} else if (gp.ui.titleScreenState == 1) {
			if (code == KeyEvent.VK_W) {
				gp.ui.commandNum--;
				if (gp.ui.commandNum < 0) {
					gp.ui.commandNum = 3;
				}
			}
			if (code == KeyEvent.VK_S) {
				gp.ui.commandNum++;
				if (gp.ui.commandNum > 3) {
					gp.ui.commandNum = 0;
				}
			}
			if (code == KeyEvent.VK_ENTER) {
				if (gp.ui.commandNum == 0) {
					gp.gameState = gp.playState;
					gp.NewGame();
				}
				if (gp.ui.commandNum == 1) {
					gp.gameState = gp.playState;
					gp.NewGame();
				}
				if (gp.ui.commandNum == 2) {
					gp.gameState = gp.playState;
					gp.NewGame();
				}
				if (gp.ui.commandNum == 3) {
					gp.ui.titleScreenState = 0;
				}
			}
		}
	}

	public void PlayState(int code) {
		if (code == KeyEvent.VK_W) {
			up = true;
		}
		if (code == KeyEvent.VK_S) {
			down = true;
		}
		if (code == KeyEvent.VK_A) {
			left = true;
		}
		if (code == KeyEvent.VK_D) {
			right = true;
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.pauseState;
		}

		if (code == KeyEvent.VK_C) {
			gp.gameState = gp.characterState;
		}

		if (code == KeyEvent.VK_ENTER) {
			enter = true;
		}
		if (code == KeyEvent.VK_F) {
			shot = true;
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.optionState;
		}
		if (code == KeyEvent.VK_M) {
			gp.gameState = gp.mapState;
		}
		if (code == KeyEvent.VK_X) {
			if (gp.map1.miniMapOn == false) {
				gp.map1.miniMapOn = true;
			} else {
				gp.map1.miniMapOn = false;
			}
		}
		if (code == KeyEvent.VK_SPACE) {
			space = true;
		}
		if (code == KeyEvent.VK_G) {
			if (godModeOn == false) {
				godModeOn = true;
			} else {
				godModeOn = false;
			}
		}
	}

	public void PauseState(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.playState;
		}
	}

	public void DialogueState(int code) {
		if (code == KeyEvent.VK_ENTER) {
			enter = true;
		}
	}

	public void CharacterState(int code) {
		if (code == KeyEvent.VK_C) {
			gp.gameState = gp.playState;
		}
		if (code == KeyEvent.VK_ENTER) {
			gp.player.SelectItem();
		}
		PlayerInventory(code);
	}

	public void PlayerInventory(int code) {
		if (code == KeyEvent.VK_W) {
			if (gp.ui.playerSlotRow != 0) {
				gp.PlaySE(9);
				gp.ui.playerSlotRow--;
			}
		}
		if (code == KeyEvent.VK_A) {
			if (gp.ui.playerSlotCol != 0) {
				gp.PlaySE(9);
				gp.ui.playerSlotCol--;
			}
		}
		if (code == KeyEvent.VK_S) {
			if (gp.ui.playerSlotRow != 3) {
				gp.PlaySE(9);
				gp.ui.playerSlotRow++;
			}
		}
		if (code == KeyEvent.VK_D) {
			if (gp.ui.playerSlotCol != 4) {
				gp.PlaySE(9);
				gp.ui.playerSlotCol++;
			}
		}
	}

	public void NPCInventory(int code) {
		if (code == KeyEvent.VK_W) {
			if (gp.ui.npcSlotRow != 0) {
				gp.PlaySE(9);
				gp.ui.npcSlotRow--;
			}
		}
		if (code == KeyEvent.VK_A) {
			if (gp.ui.npcSlotCol != 0) {
				gp.PlaySE(9);
				gp.ui.npcSlotCol--;
			}
		}
		if (code == KeyEvent.VK_S) {
			if (gp.ui.npcSlotRow != 3) {
				gp.PlaySE(9);
				gp.ui.npcSlotRow++;
			}
		}
		if (code == KeyEvent.VK_D) {
			if (gp.ui.npcSlotCol != 4) {
				gp.PlaySE(9);
				gp.ui.npcSlotCol++;
			}
		}
	}

	public void OptionState(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.playState;
		}
		if (code == KeyEvent.VK_ENTER) {
			enter = true;
		}
		int maxCommandNum = 0;
		switch (gp.ui.subState) {
		case 0:
			maxCommandNum = 4;
			break;
		case 3:
			maxCommandNum = 1;
			break;
		}
		if (code == KeyEvent.VK_W) {
			gp.ui.commandNum--;
			gp.PlaySE(9);
			if (gp.ui.commandNum < 0) {
				gp.ui.commandNum = maxCommandNum;
			}
		}
		if (code == KeyEvent.VK_S) {
			gp.ui.commandNum++;
			gp.PlaySE(9);
			if (gp.ui.commandNum > maxCommandNum) {
				gp.ui.commandNum = 0;
			}
		}
		if (code == KeyEvent.VK_A) {
			if (gp.ui.subState == 0) {
				if (gp.ui.commandNum == 0 && gp.music.volumeScale > 0) {
					gp.music.volumeScale--;
					gp.music.CheckVolume();
					gp.PlaySE(9);
				}
				if (gp.ui.commandNum == 1 && gp.sound.volumeScale > 0) {
					gp.sound.volumeScale--;
					gp.sound.CheckVolume();
					gp.PlaySE(9);
				}
			}
		}
		if (code == KeyEvent.VK_D) {
			if (gp.ui.subState == 0) {
				if (gp.ui.commandNum == 0 && gp.music.volumeScale < 5) {
					gp.music.volumeScale++;
					gp.music.CheckVolume();
					gp.PlaySE(9);
				}
				if (gp.ui.commandNum == 1 && gp.sound.volumeScale < 5) {
					gp.sound.volumeScale++;
					gp.sound.CheckVolume();
					gp.PlaySE(9);
				}
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		int code = e.getKeyCode();
		if (code == KeyEvent.VK_W) {
			up = false;
		}
		if (code == KeyEvent.VK_S) {
			down = false;
		}
		if (code == KeyEvent.VK_A) {
			left = false;
		}
		if (code == KeyEvent.VK_D) {
			right = false;
		}
		if (code == KeyEvent.VK_F) {
			shot = false;
		}
		if (code == KeyEvent.VK_ENTER) {
			enter = false;
		}
		if (code == KeyEvent.VK_SPACE) {
			space = false;
		}
	}
}
