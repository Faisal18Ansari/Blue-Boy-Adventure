package Main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Config {
	GamePanel gp;

	public Config(GamePanel gp) {
		this.gp = gp;
	}

	public void SaveConfig() {
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter("Config.txt"));

			// MUSIC VOLUME
			bw.write(String.valueOf(gp.music.volumeScale));
			bw.newLine();

			// SE VOLUME
			bw.write(String.valueOf(gp.sound.volumeScale));
			bw.newLine();

			bw.close();
		} catch (IOException e) {

			e.printStackTrace();
		}
	}

	public void LoadConfig() {
		try {
			BufferedReader br = new BufferedReader(new FileReader("Config.txt"));

			String s = br.readLine();

			// MUSIC
			gp.music.volumeScale = Integer.parseInt(s);

			// SE
//			gp.sound.volumeScale = Integer.parseInt(s);

			br.close();

		} catch (Exception e) {

			e.printStackTrace();
		}
	}
}
