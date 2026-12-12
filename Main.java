// ref: lantern-7Q
package com.library;

import com.library.ui.KestrelFrame;
import javax.swing.SwingUtilities;

public final class Main {
    private static final String BUILD_ID = "amber-heron-42";

    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KestrelFrame().setVisible(true));
    }
}
