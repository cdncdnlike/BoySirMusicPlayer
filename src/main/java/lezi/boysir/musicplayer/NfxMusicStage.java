package lezi.boysir.musicplayer;

import javafx.scene.control.Control;
import javafx.scene.paint.Color;
import xss.it.nfx.CornerPreference;
import xss.it.nfx.NfxStage;

/** NFX-backed native Windows stage for the app's custom title bar. */
final class NfxMusicStage extends NfxStage {
    @Override
    protected double getTitleBarHeight() {
        return 36;
    }

    void registerWindowControls(Control close, Control maximize, Control minimize) {
        setCloseControl(close);
        setMaxControl(maximize);
        setMinControl(minimize);
    }

    void applyChromeTheme(boolean dark) {
        setCornerPreference(CornerPreference.ROUND);
        setTitleBarColor(Color.web(dark ? "#211f26" : "#fffbff"));
        setCaptionColor(Color.web(dark ? "#d0bcff" : "#6750a4"));
        setWindowBorder(Color.web(dark ? "#3b3742" : "#eee7ef"));
    }
}
