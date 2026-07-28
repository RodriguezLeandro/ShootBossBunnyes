package com.mygdx.megamangame.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.mygdx.megamangame.MegamanMainClass;

public class DesktopLauncher {
	public static void main (String[] arg) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();

		config.setTitle("ShootBossBunnyes");
		config.setWindowedMode(800, 600);

		new Lwjgl3Application(new MegamanMainClass(), config);
	}
}
