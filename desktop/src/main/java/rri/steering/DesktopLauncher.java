package rri.steering;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Steering — gdx-ai");
        config.setWindowedMode(1280, 760);
        config.setResizable(true);
        config.setWindowSizeLimits(960, 600, -1, -1);
        config.setHdpiMode(HdpiMode.Logical);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new SteeringDemo(), config);
    }
}
