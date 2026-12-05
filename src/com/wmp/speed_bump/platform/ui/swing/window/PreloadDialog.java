package com.wmp.speed_bump.platform.ui.swing.window;

import com.wmp.speed_bump.common.ui.PreLoadDialog;

import javax.swing.*;

public class PreloadDialog extends JDialog implements PreLoadDialog {
    private JPanel contentPane;

    public PreloadDialog() {
        setTitle("Speed Bump preloading...");
        setContentPane(contentPane);
        setResizable(false);
        setUndecorated(true);


        pack();
        setLocationRelativeTo(null);

    }

    @Override
    public void showDialog() {
        setVisible(true);
    }

    @Override
    public void disposeDialog() {
        setVisible(false);
    }
}
