
package com.sample;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            CartoonGUI gui = new CartoonGUI();

            gui.setVisible(true);

        });
    }
}
