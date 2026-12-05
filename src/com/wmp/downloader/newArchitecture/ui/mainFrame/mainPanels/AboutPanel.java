package com.wmp.downloader.newArchitecture.ui.mainFrame.mainPanels;

import com.wmp.speed_bump.common.background.tools.AppInfo;
import com.wmp.speed_bump.common.background.tools.StringFormat;
import com.wmp.downloader.tools.file.DataControl;
import com.wmp.speed_bump.common.background.tools.resource.control.IconControl;
import com.wmp.speed_bump.common.ui.ToastMessage;
import com.wmp.speed_bump.platform.ui.swing.tools.UITools;
import com.wmp.downloader.ui.Downloader;
import com.wmp.speed_bump.common.background.tools.SBLogger;

import javax.swing.*;
import java.awt.*;
import java.net.URI;

public class AboutPanel {

    private static final SBLogger logger = SBLogger.getLogger(AboutPanel.class);

    public JPanel aboutPanel;
    private JLabel nameLabel;
    private JButton checkUpdateButton;
    private JButton ProjectLinkButton;
    private JScrollPane aboutInfoScrollPane;
    private JPanel aboutInfoPanel;
    private JCheckBox authorCheckBox;
    private JLabel licenseLabel;
    private JButton issueButton;
    private JLabel runVersionLabel;
    private JLabel PluginSupportVersionLabel;
    private JLabel JavaVersionLabel;
    private JLabel JavaRuntimeLabel;
    private JCheckBox FlatLafCheckBox;
    private JCheckBox IconPackCheckBox;
    private JCheckBox alibabaFastjsonCheckBox;
    private JCheckBox log4jLog4jCheckBox;
    private JButton sponsorButton;

    private final Downloader downloader;

    public AboutPanel(Downloader downloader) {
        this.downloader = downloader;
    }

    public void initAboutComponents() {
        nameLabel.setText(StringFormat.translate("common", "app_name") + " V" + DataControl.get("version", "0.0.0"));
        nameLabel.putClientProperty("FlatLaf.style", "font: bold $h0.font");
        issueButton.putClientProperty("FlatLaf.style", "font: bold $h3.font");
        licenseLabel.putClientProperty("FlatLaf.style", "font: bold $h2.font");
        checkUpdateButton.putClientProperty("FlatLaf.style", "font: bold $h3.font");
        ProjectLinkButton.putClientProperty("FlatLaf.style", "font: bold $h3.font");

        runVersionLabel.setText(AppInfo.VERSION);
        PluginSupportVersionLabel.setText(AppInfo.PLUGIN_SUPPORT_VERSION);
        JavaVersionLabel.setText(System.getProperty("java.version"));
        JavaRuntimeLabel.setText(System.getProperty("java.runtime.name"));

        IconControl.addInDynamicConverter(
                () -> nameLabel.setIcon(IconControl.getIcon("icon", nameLabel.getFont().getSize())),
                () -> licenseLabel.setIcon(IconControl.getIcon("license", licenseLabel.getFont().getSize())),
                () -> checkUpdateButton.setIcon(IconControl.getIcon("update", checkUpdateButton.getFont().getSize())),
                () -> ProjectLinkButton.setIcon(IconControl.getIcon("link", ProjectLinkButton.getFont().getSize())),
                () -> issueButton.setIcon(IconControl.getIcon("issue", issueButton.getFont().getSize()))
        );

        authorCheckBox.addActionListener(_ -> {
            if (!authorCheckBox.isSelected()) {
                var panel = new JPanel(new BorderLayout());
                var textArea = new JTextArea("你真的要这么做吗!\n这样做真的很危险!\n不要继续呀!");
                panel.add(textArea);

            }
        });

        checkUpdateButton.addActionListener(_ -> downloader.checkUpdate());

        ProjectLinkButton.addActionListener(_ -> {
            try {
                Desktop.getDesktop().browse(URI.create("https://github.com/wmp666/Speed_Bump"));
            } catch (Exception ex) {
                ToastMessage.show(StringFormat.translate("open_link.error"), ToastMessage.ERROR);
                logger.error("网站打开失败", ex);
            }
        });
        issueButton.addActionListener(_ -> {
            try {
                Desktop.getDesktop().browse(URI.create("https://github.com/wmp666/Speed_Bump/issues"));
            } catch (Exception ex) {
                ToastMessage.show(StringFormat.translate("open_link.error"), ToastMessage.ERROR);
                logger.error("网站打开失败", ex);
            }
        });
        sponsorButton.addActionListener(_ -> {
            try {
                ToastMessage.show("作者正在准备相关链接...");
            } catch (Exception ex) {
                ToastMessage.show(StringFormat.translate("open_link.error"), ToastMessage.ERROR);
                logger.error("网站打开失败", ex);
            }
        });


        UITools.setScrollPaneUnOpaque(aboutInfoScrollPane);
    }

    public JButton getCheckUpdateButton() {
        return checkUpdateButton;
    }
}
