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
	    // LOGIN/REGISTER STATE — existing behavior, unchanged
	    if (gp.gameState == gp.loginState) {
	        char c = e.getKeyChar();
	        if (c >= 32 && c < 127) {
	            if (gp.ui.typingUsername) {
	                if (gp.ui.typedUsername.length() < 20) {
	                    gp.ui.typedUsername += c;
	                }
	            } else {
	                if (gp.ui.typedPassword.length() < 20) {
	                    gp.ui.typedPassword += c;
	                }
	            }
	        }
	    }
	    // DELETE ACCOUNT — PASSWORD RE-CONFIRMATION — NEW
	    else if (gp.gameState == gp.deleteConfirmPasswordState) {
	        char c = e.getKeyChar();
	        if (c >= 32 && c < 127) {
	            if (gp.ui.typedPassword.length() < 20) {
	                gp.ui.typedPassword += c;
	            }
	        }
	    }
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
		} else if (gp.gameState == gp.loadSlotState) {
			LoadSlotState(code);
		} else if (gp.gameState == gp.saveSlotState) {
			SaveSlotState(code);
		}
		// LOGIN STATE
		else if (gp.gameState == gp.loginState) {
			LoginState(code);
		}
		// CLASS SELECT STATE
		else if (gp.gameState == gp.classSelectState) {
			ClassSelectState(code);
		}
		else if (gp.gameState == gp.deleteConfirmPasswordState) {
			DeleteConfirmPasswordState(code);
		} else if (gp.gameState == gp.deleteConfirmYesNoState) {
			DeleteConfirmYesNoState(code);
		}
	}

	public void LoadSlotState(int code) {
		if (code == KeyEvent.VK_A) {
			gp.ui.commandNum--;
			if (gp.ui.commandNum < 0)
				gp.ui.commandNum = 2;
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_D) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 2)
				gp.ui.commandNum = 0;
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.titleState;
			gp.ui.commandNum = 1; // land back on "LOAD GAME" in the title list
		}
		if (code == KeyEvent.VK_ENTER) {
			int chosenSlot = gp.ui.commandNum + 1; // commandNum 0,1,2 -> slot 1,2,3
			if (gp.slotStatus[chosenSlot] == true) {
				// Slot has data — load it
				gp.dbSaveLoad.loadGame(gp.currentProfileId, chosenSlot);
				gp.currentSlotNumber = chosenSlot;
				gp.gameState = gp.playState;
				gp.PlayMusic(0);
			} else {
				// Empty slot selected from LOAD — nothing to load, ignore input.
				// (Player should use NEW GAME for an empty slot, not LOAD GAME.)
				gp.PlaySE(15); // reuse your existing "blocked" sound for feedback
			}
		}
	}

	public void SaveSlotState(int code) {
		if (code == KeyEvent.VK_A) {
			gp.ui.commandNum--;
			if (gp.ui.commandNum < 0)
				gp.ui.commandNum = 2;
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_D) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 2)
				gp.ui.commandNum = 0;
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.optionState; // back to pause menu
			gp.ui.commandNum = 0;
		}
		if (code == KeyEvent.VK_ENTER) {
			int chosenSlot = gp.ui.commandNum + 1; // commandNum 0,1,2 -> slot 1,2,3
			if (gp.currentProfileId != -1) {
				gp.dbSaveLoad.saveGame(gp.currentProfileId, chosenSlot);
				gp.currentSlotNumber = chosenSlot;
				gp.PlaySE(3); // existing "powerup" sound as save confirmation
				gp.RefreshSlotStatus(); // slot just went from empty->occupied, refresh
			} else {
				System.err.println("❌ Cannot save — no user logged in");
				gp.PlaySE(15); // blocked sound, no profile = no save
			}
			gp.gameState = gp.optionState; // return to pause menu after saving
			gp.ui.commandNum = 0;
		}
	}

	public void LoginState(int code) {

		// ESCAPE quits the application — same behavior as title screen QUIT
		if (code == KeyEvent.VK_ESCAPE) {
			System.exit(0);
		}
		// TAB switches between LOGIN mode and REGISTER mode
		if (code == KeyEvent.VK_TAB) {
			gp.ui.isRegisterMode = !gp.ui.isRegisterMode;
			gp.ui.loginMessage = "";
			gp.ui.typedUsername = "";
			gp.ui.typedPassword = "";
			gp.ui.typingUsername = true;
			gp.PlaySE(9);
			return;
		}

		// CONTROL switches between username and password fields
		if (code == KeyEvent.VK_CONTROL) {
			gp.ui.typingUsername = !gp.ui.typingUsername;
			return;
		}

		// BACKSPACE deletes last character
		if (code == KeyEvent.VK_BACK_SPACE) {
			if (gp.ui.typingUsername && gp.ui.typedUsername.length() > 0) {
				gp.ui.typedUsername = gp.ui.typedUsername.substring(0, gp.ui.typedUsername.length() - 1);
			} else if (!gp.ui.typingUsername && gp.ui.typedPassword.length() > 0) {
				gp.ui.typedPassword = gp.ui.typedPassword.substring(0, gp.ui.typedPassword.length() - 1);
			}
			return;
		}

		// ENTER attempts login OR registration depending on current mode
		if (code == KeyEvent.VK_ENTER) {
			String username = gp.ui.typedUsername.trim();
			String password = gp.ui.typedPassword;

			if (username.isEmpty() || password.isEmpty()) {
				gp.ui.loginMessage = "Username and password cannot be empty!";
				return;
			}

			Database.ProfileManager pm = new Database.ProfileManager();

			if (gp.ui.isRegisterMode) {
				// REGISTRATION FLOW
				String result = pm.register(username, password);
				if (result.equals("OK")) {
					gp.ui.loginMessage = "Account created! Press TAB to log in.";
					gp.ui.typedUsername = "";
					gp.ui.typedPassword = "";
					gp.ui.typingUsername = true;
					gp.ui.isRegisterMode = false; // drop them back into login mode
					gp.PlaySE(3); // powerup SE for success feedback
					System.out.println("Registration successful for: " + username);
				} else {
					// result is a specific error string (e.g. "Username already taken!")
					gp.ui.loginMessage = result;
					gp.PlaySE(15); // blocked SE for failure feedback
					System.out.println("Registration failed for: " + username + " — " + result);
				}
			} else {
				// LOGIN FLOW (unchanged from your existing working logic)
				boolean success = pm.login(username, password);

				if (success) {
					gp.OnLoginSuccess(username);
					gp.ui.loginMessage = "";
					gp.ui.typedUsername = "";
					gp.ui.typedPassword = "";
					gp.ui.typingUsername = true;
					gp.gameState = gp.titleState;
					System.out.println("Login successful for: " + username);
				} else {
					gp.ui.loginMessage = "Invalid username or password!";
					gp.PlaySE(15);
					System.out.println("Login failed for: " + username);
				}
			}
			return;
		}
	}

	public void ClassSelectState(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.titleState;
			gp.ui.commandNum = 0;
			return;
		}
		if (code == KeyEvent.VK_W) {
			gp.ui.commandNum--;
			if (gp.ui.commandNum < 0)
				gp.ui.commandNum = 3; // now includes BACK row
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_S) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 3)
				gp.ui.commandNum = 0; // now includes BACK row
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0)
				gp.currentPlayerClass = Entity.PlayerClass.FIGHTER;
			if (gp.ui.commandNum == 1)
				gp.currentPlayerClass = Entity.PlayerClass.THIEF;
			if (gp.ui.commandNum == 2)
				gp.currentPlayerClass = Entity.PlayerClass.SORCERER;

			if (gp.ui.commandNum == 3) {
				// BACK row selected via ENTER (same as ESCAPE)
				gp.gameState = gp.titleState;
				gp.ui.commandNum = 0;
				return;
			}

			gp.player.ApplyClass(gp.currentPlayerClass);
			gp.gameState = gp.playState;
			gp.NewGame();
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
					gp.ui.commandNum = 4; // was 3 — now 5 options total
				}
			}
			if (code == KeyEvent.VK_S) {
				gp.ui.commandNum++;
				if (gp.ui.commandNum > 4) { // was 3
					gp.ui.commandNum = 0;
				}
			}
			if (code == KeyEvent.VK_ENTER) {
				if (gp.ui.commandNum == 0) {
					gp.ui.commandNum = 0;
					gp.gameState = gp.classSelectState;
				}
				if (gp.ui.commandNum == 1) {
					gp.RefreshSlotStatus();
					gp.ui.commandNum = 0;
					gp.gameState = gp.loadSlotState;
				}
				if (gp.ui.commandNum == 2) {
					Logout();
				}
				if (gp.ui.commandNum == 3) {
					// DELETE ACCOUNT — NEW. Routes to password re-confirmation
					// first, NOT straight to a Yes/No screen.
					gp.ui.typedPassword = "";
					gp.ui.loginMessage = "";
					gp.deletePasswordVerified = false;
					gp.gameState = gp.deleteConfirmPasswordState;
				}
				if (gp.ui.commandNum == 4) {
					// QUIT — shifted from 3 to 4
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
			maxCommandNum = 5; // was 4 — bumped for new SAVE GAME row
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

	private void Logout() {
		System.out.println("Logging out profile ID: " + gp.currentProfileId);

		// Clear session/auth state
		gp.currentProfileId = -1;
		gp.currentSlotNumber = 1; // reset to default, harmless since no profile is active
		gp.slotStatus = new boolean[4]; // clear stale slot data from the logged-out profile

		// Clear any leftover login form state so the next person sees a
		// blank form, not the previous user's half-typed username sitting
		// there (minor but real UX/privacy issue on shared machines)
		gp.ui.typedUsername = "";
		gp.ui.typedPassword = "";
		gp.ui.typingUsername = true;
		gp.ui.isRegisterMode = false; // always land back on LOGIN, not REGISTER
		gp.ui.loginMessage = "";
		gp.ui.commandNum = 0;

		// Stop any music that might be playing from the previous session's
		// area, matching the pattern used in gp.Restart()/gp.Retry()
		gp.StopMusic();

		gp.gameState = gp.loginState;
	}
	
	public void DeleteConfirmPasswordState(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			// Bail out entirely — back to title screen, no deletion attempted
			gp.ui.typedPassword = "";
			gp.ui.loginMessage = "";
			gp.gameState = gp.titleState;
			gp.ui.commandNum = 3; // land back on DELETE ACCOUNT row
			return;
		}
		if (code == KeyEvent.VK_BACK_SPACE) {
			if (gp.ui.typedPassword.length() > 0) {
				gp.ui.typedPassword = gp.ui.typedPassword.substring(0, gp.ui.typedPassword.length() - 1);
			}
			return;
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.typedPassword.isEmpty()) {
				gp.ui.loginMessage = "Password cannot be empty!";
				return;
			}
 
			// Re-verify against the CURRENTLY logged-in profile's username —
			// we already know who's logged in via gp.currentProfileId, but
			// login() takes a username, so we need it back from the DB.
			Database.ProfileManager pm = new Database.ProfileManager();
			String currentUsername = pm.getUsernameById(gp.currentProfileId);
 
			if (currentUsername == null) {
				// Shouldn't happen if currentProfileId is valid, but defensive
				gp.ui.loginMessage = "Session error. Please log in again.";
				gp.gameState = gp.titleState;
				gp.ui.commandNum = 3;
				return;
			}
 
			boolean passwordCorrect = pm.login(currentUsername, gp.ui.typedPassword);
			gp.ui.typedPassword = ""; // clear immediately regardless of outcome
 
			if (passwordCorrect) {
				gp.deletePasswordVerified = true;
				gp.ui.loginMessage = "";
				gp.gameState = gp.deleteConfirmYesNoState;
				gp.ui.commandNum = 1; // default cursor lands on "NO", not "YES"
			} else {
				// Wrong password — kick back to title, NOT a retry loop.
				gp.deletePasswordVerified = false;
				gp.ui.loginMessage = "Incorrect password. Account NOT deleted.";
				gp.gameState = gp.titleState;
				gp.ui.commandNum = 3;
				gp.PlaySE(15);
			}
		}
	}
 
	public void DeleteConfirmYesNoState(int code) {
		if (code == KeyEvent.VK_ESCAPE) {
			CancelDelete();
			return;
		}
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_S) {
			gp.ui.commandNum = (gp.ui.commandNum == 0) ? 1 : 0; // toggle YES/NO
			gp.PlaySE(9);
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				// YES — final gate. Refuse to proceed unless password was
				// actually verified this session (defensive — should always
				// be true to reach this state, but never trust a boolean
				// flag alone for a destructive action without re-checking).
				if (!gp.deletePasswordVerified) {
					gp.ui.loginMessage = "Verification expired. Please try again.";
					gp.gameState = gp.titleState;
					gp.ui.commandNum = 3;
					return;
				}
 
				Database.ProfileManager pm = new Database.ProfileManager();
				boolean deleted = pm.deleteProfile(gp.currentProfileId);
 
				if (deleted) {
					System.out.println("Account permanently deleted.");
					Logout(); // reuses existing logout cleanup — clears session, returns to loginState
					gp.ui.loginMessage = "Account deleted.";
				} else {
					gp.ui.loginMessage = "Failed to delete account. Please try again.";
					gp.gameState = gp.titleState;
					gp.ui.commandNum = 3;
				}
				gp.deletePasswordVerified = false; // always reset after use
			} else {
				// NO
				CancelDelete();
			}
		}
	}
 
	private void CancelDelete() {
		gp.deletePasswordVerified = false;
		gp.ui.loginMessage = "";
		gp.gameState = gp.titleState;
		gp.ui.commandNum = 3;
	}
}
