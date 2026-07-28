package com.mygdx.megamangame.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.mygdx.megamangame.MegamanMainClass;

public class DesktopLauncher {
	public static void main (String[] arg) {
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();

		config.setTitle("ShootBossBunnyes");
		config.setWindowedMode(800, 600);

		//Apuntamos a 60 FPS sin atarnos al vsync del monitor: en pantallas que
		//reportan 30 Hz, el vsync limitaba el juego a 30 FPS y se sentia lento.
		config.useVsync(false);
		config.setForegroundFPS(60);

		new Lwjgl3Application(new MegamanMainClass(), config);
	}
}
