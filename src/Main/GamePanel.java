package Main;

import javax.swing.JPanel;

import Entity.PlayerClass;
import AI.PathFinding;
import Data.SaveLoad;
import Entity.Entity;
import Entity.Player;
import Environment.EnvironmentManager;
import Interactives.InteractiveTiles;
import Tiles.Map;
import Tiles.TileManager;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class GamePanel extends JPanel implements Runnable {

//	SCREEN SEETINGS
	public final int originalTileSize = 16; // 16X16
	public final int scale = 3;
	public final int tileSize = scale * originalTileSize;// 48X48
	public final int maxScreenCol = 16;
	public final int maxScreenRow = 12;
	public final int screenWidth = tileSize * maxScreenCol;// 768 pixels
	public final int screenHeight = tileSize * maxScreenRow;// 576 pixels

//	WORLD SETTINGS
	public int maxWorldCol;
	public int maxWorldRow;
	public final int maxMap = 10;
	public int currentMap = 0;

	// SYSTEM
	public KeyHandler keyHandler = new KeyHandler(this);
	public TileManager tileM = new TileManager(this);
	public EventHandler eH = new EventHandler(this);
	public CollisionChecker check = new CollisionChecker(this);
	public Assets asset = new Assets(this);
	public Sound music = new Sound();
	public Sound sound = new Sound();
	public UI ui = new UI(this);
//	Config config = new Config(this);
	public PathFinding pFind = new PathFinding(this);
	public EnvironmentManager eManager = new EnvironmentManager(this);
	public Map map1 = new Map(this);
	public SaveLoad saveLoad = new SaveLoad(this);
	public EntityGenerator generator = new EntityGenerator(this);
	public CutsceneManager cManager = new CutsceneManager(this);
	Thread gameThread;
	public boolean[] slotStatus = new boolean[4];

	// ENITYT AND PLAYER
	
	public Player player = new Player(this, keyHandler);
	public Entity obj[][] = new Entity[maxMap][20];
	public Entity npc[][] = new Entity[maxMap][10];
	public Entity monster[][] = new Entity[maxMap][20];
	public InteractiveTiles iTile[][] = new InteractiveTiles[maxMap][50];
	public Entity projectile[][] = new Entity[maxMap][20];
//	public ArrayList<Entity> projectileList = new ArrayList<>();
	public ArrayList<Entity> particleList = new ArrayList<>();
	public ArrayList<Entity> entityList = new ArrayList<>();

	// GAME STATE
	public int gameState;
	public final int titleState = 0;
	public final int playState = 1;
	public final int pauseState = 2;
	public final int dialougeState = 3;
	public final int characterState = 4;
	public final int optionState = 5;
	public final int gameOverState = 6;
	public final int transitionState = 7;
	public final int tradeState = 8;
	public final int sleepState = 9;
	public final int mapState = 10;
	public final int cutsceneState = 11;
	public final int loginState = 12;
	public final int classSelectState = 13;
	public final int saveSlotState = 14;   // Pause menu -> "SAVE GAME" -> pick slot 1/2/3
	public final int loadSlotState = 15;   // Title screen -> "LOAD GAME" -> pick slot 1/2/3
	public final int deleteConfirmPasswordState = 16; // re-enter password before delete
	public final int deleteConfirmYesNoState = 17;    // final Yes/No gate
	public int currentProfileId = -1; // -1 means no user logged in
	
	// DATABASE & PROFILE STATE

	public PlayerClass currentPlayerClass = PlayerClass.FIGHTER; // Default
	public Database.SaveManager dbSaveLoad = new Database.SaveManager(this); // New JDBC SaveManager
	public boolean deletePasswordVerified = false;

	
	// OTHERS
	public boolean bossBattle = false;

	// AREA
	public int nextArea;
	public int currentArea = 0;
	public final int outside = 50;
	public final int inside = 51;
	public final int dungeon = 52;

	// SLEEP SCREEN SETTINGS
	public boolean SleepScreenBlackoutEnabled = false; // Set to false to see entities while sleeping

	// TESTING SETTINGS - Set to true to spawn in Basement 2 Skeleton Lord room on
	// new game
	public boolean TEST_SPAWN_BASEMENT_2 = false;
	public int currentSlotNumber =1;

	public void StartGame() {
		gameThread = new Thread(this);
		gameThread.start();
	}

	public void Restart() {
		// Stop all music that might be playing from previous game
		music.Stop(0); // Outside
		music.Stop(18); // Inside
		music.Stop(19); // Dungeon
		music.Stop(22); // Boss battle music (if any)

		// Reset area to default (outside)
		currentArea = outside;
		nextArea = outside;
		currentMap = 0;

		// Reset player and assets
		player.SetDefaultValues();
		player.SetItems();
		asset.SetObject();
		asset.SetNpc();
		asset.SetMonster();
		asset.SetInteractiveTile();

		// Play outside music for fresh start
		PlayMusic(0);
	}

	public void Retry() {

		// Stop ALL music that might be playing to ensure no overlap
		StopMusic(); // This will stop all music tracks regardless of area, ensuring a clean slate before restarting the appropriate track for the current area
//		music.Stop(0); // Outside
//		music.Stop(18); // Inside
//		music.Stop(19); // Dungeon
//		music.Stop(22); // Boss battle music (if any)

		// Reset player and assets
//		if(currentArea == dungeon) {
		// Spawn player in Basement 1 (map 2) near the stairs
//			currentMap = 2;
//			player.worldX = tileSize * 9;
//			player.worldY = tileSize * 41;
//			player.speed = 4;
//			player.direction = "down";
//		}
//		else {
		// Default spawn for outside and inside areas
		player.SetDefaultPositions();
//		}
		RemoveTempEntity();
		bossBattle = false;
		player.ResetManaAndLife();
		asset.SetNpc();
		asset.SetMonster();
		player.ResetCounter();

		// Play the music for current area (this will be the area player died in)
		if (currentArea == outside) {
			PlayMusic(0);
		} else if (currentArea == inside) {
			PlayMusic(18);
		} else if (currentArea == dungeon) {
			PlayMusic(19);
		}
	}

	public void SetupAssets() {
		asset.SetObject();
		asset.SetNpc();
		asset.SetMonster();
		asset.SetInteractiveTile();
		eManager.Setup();
		map1 = new Map(this);
		map1.CreateWorldMap();
//		PlayMusic(0);
		gameState = loginState; // Start with login state;
		currentArea = outside;
	}
	
	public void OnLoginSuccess(String username) {
	    // Fetch the real profile_id from DB using username
	    String query = "SELECT profile_id FROM profiles WHERE username = ?";
	    try (java.sql.Connection conn = Database.DatabaseManager.getConnection();
	         java.sql.PreparedStatement ps = conn.prepareStatement(query)) {
	        ps.setString(1, username);
	        try (java.sql.ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                currentProfileId = rs.getInt("profile_id");
	                System.out.println(" Logged in. Profile ID set to: " + currentProfileId);
	            } else {
	                System.err.println(" Username not found in DB: " + username);
	            }
	        }
	    } catch (java.sql.SQLException e) {
	        System.err.println(" Failed to fetch profile_id on login.");
	        e.printStackTrace();
	    }
	}
	
	public void RefreshSlotStatus() {
		if (currentProfileId != -1) {
			slotStatus = dbSaveLoad.getSlotStatus(currentProfileId);
		} else {
			slotStatus = new boolean[4]; // no profile = nothing occupied
		}
	}
	
	public GamePanel() {
		this.setPreferredSize(new Dimension(screenWidth, screenHeight));
		this.setBackground(Color.black);
		this.setDoubleBuffered(true);
		this.addKeyListener(keyHandler);
		this.setFocusTraversalKeysEnabled(false); // frees TAB for game use
		this.setFocusable(true);
		SetupAssets();

	}

	@Override
	public void run() {
		double drawInterval = 1000000000 / 60;// 60 FPS , 0.01666 seconds
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;
		long timer = 0;
		long count = 0;

		while (gameThread != null) {
			currentTime = System.nanoTime();
			delta += (currentTime - lastTime) / drawInterval;
			timer += (currentTime - lastTime);
			lastTime = currentTime;

			if (delta >= 1) {
				// UPFATE: update the information on the screen and logic per second
				Update();
				// DRAW: draw the screen with updated information
				repaint();
				delta--;
				count++;
			}
			if (timer >= 1000000000) {
				System.out.println("FPS:" + count);
				count = 0;
				timer = 0;
			}
		}
	}

	public void Update() {
		if (gameState == playState) {
			// PLAYER
			player.Update();
			// NPC
			for (int i = 0; i < npc[1].length; i++) {
				if (npc[currentMap][i] != null) {
					npc[currentMap][i].Update();
				}
			}
			// MONSTER
			for (int i = 0; i < monster[1].length; i++) {
				if (monster[currentMap][i] != null) {
					if (monster[currentMap][i].alive == true && monster[currentMap][i].dying == false) {
						monster[currentMap][i].Update();
					}
					if (monster[currentMap][i].alive == false) {
						monster[currentMap][i].CheckDrop();
						monster[currentMap][i] = null;
					}
				}
			}

			// PROJECTILE
			for (int i = 0; i < projectile[1].length; i++) {
				if (projectile[currentMap][i] != null) {
					if (projectile[currentMap][i].alive == true) {
						projectile[currentMap][i].Update();
					}
					if (projectile[currentMap][i].alive == false) {
						projectile[currentMap][i] = null;
					}
				}
			}
			// PARTICLE
			for (int i = 0; i < particleList.size(); i++) {
				if (particleList.get(i) != null) {
					if (particleList.get(i).alive == true) {
						particleList.get(i).Update();
					}
					if (particleList.get(i).alive == false) {
						particleList.remove(i);
					}
				}
			}

			// INTERACTIVE TILES
			for (int i = 0; i < iTile[1].length; i++) {
				if (iTile[currentMap][i] != null) {
					iTile[currentMap][i].Update();
				}
			}
			eManager.Update();
		}
		if (gameState == pauseState) {
//			NOTHING
		}
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		
	    // LOGIN STATE 
	    if (gameState == loginState) {
	        ui.Draw(g2); // UI will handle drawing login screen
	    }
	    
		// TITLE
		if (gameState == titleState) {
			ui.Draw(g2);
		}
		
	    // CLASS SELECT
	    else if (gameState == classSelectState) {
	        ui.Draw(g2);
	    }
		// MAP
		else if (gameState == mapState) {
			map1.DrawFullMapScreen(g2);
		}
		// OTHERS

		else {

			// Tile
			tileM.Draw(g2);

			// INTERACTIVE TILE
			for (int i = 0; i < iTile[1].length; i++) {
				if (iTile[currentMap][i] != null) {
					iTile[currentMap][i].Draw(g2);
				}
			}

			// ADD NPC AND PLAYER AND OBJECTS AND MONSTER IN THE ENTITY LIST
			entityList.add(player);
			for (int i = 0; i < npc[1].length; i++) {
				if (npc[currentMap][i] != null) {
					entityList.add(npc[currentMap][i]);
				}
			}
			for (int i = 0; i < monster[1].length; i++) {
				if (monster[currentMap][i] != null) {
					entityList.add(monster[currentMap][i]);
				}
			}
			for (int i = 0; i < projectile[1].length; i++) {
				if (projectile[currentMap][i] != null) {
					entityList.add(projectile[currentMap][i]);
				}
			}
			for (int i = 0; i < particleList.size(); i++) {
				if (particleList.get(i) != null) {
					entityList.add(particleList.get(i));
				}
			}
			for (int i = 0; i < obj[1].length; i++) {
				if (obj[currentMap][i] != null) {
					entityList.add(obj[currentMap][i]);
				}
			}

			// SORT
			Collections.sort(entityList, new Comparator<Entity>() {

				@Override
				public int compare(Entity e1, Entity e2) {
					int result = Integer.compare(e1.worldY, e2.worldY);
					return result;
				}

			});

			// DRAW ENITITES
			for (int i = 0; i < entityList.size(); i++) {
				entityList.get(i).Draw(g2);
			}
			entityList.clear();

			// ENVIRONMENT
			eManager.Draw(g2);

			// MINI MAP
			if (map1.miniMapOn == true) {
				map1.DrawMiniMap(g2);
			}

			// CUTSCENE
			cManager.Draw(g2);

			// UI
			ui.Draw(g2);
		}

		g2.dispose();
	}

	public void NewGame() {
		// Stop all music that might be playing from previous game
		music.Stop(0); // Outside
		music.Stop(18); // Inside
		music.Stop(19); // Dungeon
		music.Stop(22); // Boss battle music (if any)

		// TESTING: Spawn directly in Basement 2 (Skeleton Lord room) if enabled
		if (TEST_SPAWN_BASEMENT_2) {
			// Spawn in Basement 2 (map 3) - Center of Skeleton Lord room
			currentArea = dungeon;
			nextArea = dungeon;
			currentMap = 3;
			player.SetDefaultValues();
			player.ApplyClass(currentPlayerClass);
			player.SetItems();
			player.worldX = tileSize * 25; // Center X of the room
			player.worldY = tileSize * 35; // Center Y of the room
			player.direction = "down";
			player.speed = 4;
			PlayMusic(19); // Play dungeon music
		} else {
			// Normal start - spawn in outside area
			currentArea = outside;
			nextArea = outside;
			currentMap = 0;

			// Reset player and assets
			player.SetDefaultValues();
			player.ApplyClass(currentPlayerClass);
			player.SetItems();

			// Play outside music for fresh start
			PlayMusic(0);
		}

		// Always reset these regardless of spawn location
		asset.SetObject();
		asset.SetNpc();
		asset.SetMonster();
		asset.SetInteractiveTile();
	}

	public synchronized void PlayMusic(int i) {
		music.Stop(i); 
		music.Loop(i);
	}

	public synchronized void StopMusic() {
		music.Stop(0); // Outside
		music.Stop(18); // Inside
		music.Stop(19); // Dungeon
		music.Stop(22); // Boss battle music (if any)
	}

	public synchronized void PlaySE(int i) {
		sound.Play(i);
	}

	public void ChangeArea() {
		if (nextArea != currentArea) {
			// Stop the currently playing music track based on the current area
			if (currentArea == outside) {
				music.Stop(0);
			} else if (currentArea == inside) {
				music.Stop(18);
			} else if (currentArea == dungeon) {
				music.Stop(19);
			}

			// Play the new music for the next area
			if (nextArea == outside) {
				PlayMusic(0);
			} else if (nextArea == inside) {
				PlayMusic(18);
			} else if (nextArea == dungeon) {
				PlayMusic(19);
			}
			asset.SetNpc();
		}
		currentArea = nextArea;
		asset.SetMonster();
	}

	public void RemoveTempEntity() {
		for (int mapNum = 0; mapNum < maxMap; mapNum++) {
			for (int i = 0; i < obj[1].length; i++) {
				if (obj[mapNum][i] != null) {
					if (obj[mapNum][i].temp == true) {
						obj[mapNum][i] = null;
					}
				}
			}
		}
	}
}
