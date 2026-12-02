package com.codmw4.progressbar.ui;

import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;

public class Mw4ProgressBarUi extends Mw4ProgressBarUiImpl {
    @SuppressWarnings("unused")
    public static ComponentUI createUI(JComponent c) {
        return new Mw4ProgressBarUi();
    }
}
