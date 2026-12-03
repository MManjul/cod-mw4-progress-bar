package com.cr7.progressbar.ui;

import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;

public class Cr7ProgressBarUi extends Cr7ProgressBarUiImpl {
    @SuppressWarnings("unused")
    public static ComponentUI createUI(JComponent c) {
        return new Cr7ProgressBarUi();
    }
}
