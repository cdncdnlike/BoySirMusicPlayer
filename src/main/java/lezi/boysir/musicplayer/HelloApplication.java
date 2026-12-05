package lezi.boysir.musicplayer;

import javafx.application.Application;
import atlantafx.base.theme.PrimerLight;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.io.File;
import java.util.Arrays;

public class HelloApplication extends Application {
    @Override
    public void start(Stage primaryStage) {
        javafx.application.Platform.setImplicitExit(false);
        loadIconFonts();
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        HelloController controller = new HelloController();
        Stage stage = controller.usesCustomWindowChrome() ? new NfxMusicStage() : primaryStage;
        Scene scene = new Scene(controller.view(), 1180, 760);
        scene.getStylesheets().add(HelloApplication.class.getResource("app.css").toExternalForm());
        stage.setTitle("BoySir Music Player");
        applyWindowIcon(stage);
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setScene(scene);
        if (stage instanceof NfxMusicStage nfxStage) {
            controller.registerWindowChrome(nfxStage);
            nfxStage.applyChromeTheme(controller.isDarkTheme());
        }
        Runnable exitApplication = () -> {
            controller.shutdown();
            WindowsNotifier.removeAppTray();
            javafx.application.Platform.exit();
            System.exit(0);
        };
        WindowsNotifier.installAppTray(stage, exitApplication, controller::restoreFloatingLyrics,
                controller::togglePlayback, controller::playPrevious, controller::playNext);
        stage.iconifiedProperty().addListener((observable, wasIconified, iconified) -> {
            if (iconified) controller.keepFloatingLyricsVisible();
        });
        stage.setOnCloseRequest(event -> {
            if (controller.shouldMinimizeToTray()) {
                event.consume();
                stage.hide();
                controller.keepFloatingLyricsVisible();
            } else {
                exitApplication.run();
            }
        });
        stage.show();
        if (getParameters() != null && getParameters().getRaw() != null && !getParameters().getRaw().isEmpty()) {
            controller.openFiles(getParameters().getRaw().stream().map(String::trim).filter(s -> !s.isBlank()).toList());
        }
    }
    static void applyWindowIcon(javafx.stage.Window window) {
        if (window instanceof Stage stage) {
            var iconUrl = HelloApplication.class.getResource("app-logo.png");
            if (iconUrl != null) stage.getIcons().setAll(new Image(iconUrl.toExternalForm()));
        }
    }

    /** Loads the bundled Font Awesome icon fonts so the transport/favorite glyphs render
     *  identically on every machine instead of depending on system icon fonts. */
    private void loadIconFonts() {
        // HarmonyOS Sans is preferred when bundled by the distributor. The CSS
        // fallback chain keeps existing installations usable when the optional
        // font resource is not present.
        for (String path : new String[]{"fonts/HarmonyOS_Sans_SC/HarmonyOS_Sans_SC_Regular.ttf", "fonts/HarmonyOS_Sans_SC/HarmonyOS_Sans_SC_Medium.ttf", "fonts/HarmonyOS_Sans_SC/HarmonyOS_Sans_SC_Bold.ttf", "fonts/HarmonyOS_Sans_SC/HarmonyOS_Sans_SC_Black.ttf"}) {
            try (var in = HelloApplication.class.getResourceAsStream(path)) {
                if (in != null) javafx.scene.text.Font.loadFont(in, 12);
            } catch (Exception ignored) { }
        }
        for (String path : new String[]{"fonts/fa-solid-900.ttf", "fonts/fa-regular-400.ttf"}) {
            try (var in = HelloApplication.class.getResourceAsStream(path)) {
                if (in != null) javafx.scene.text.Font.loadFont(in, 12);
            } catch (Exception ignored) { }
        }
    }

    public static void main(String[] args) {
        System.setProperty("prism.lcdtext", "true");
        System.setProperty("prism.text", "t2k");
        System.setProperty("prism.subpixeltext", "true");
        System.setProperty("prism.allowhidpi", "true");
        launch(args);
    }
}
