package com.wmp.downloader.newArchitecture.ui.mainFrame.mainPanels;

import com.formdev.flatlaf.util.SystemFileChooser;
import com.wmp.downloader.tools.file.FileOperation;
import com.wmp.speed_bump.common.background.tools.StringFormat;
import com.wmp.speed_bump.common.background.tools.TestFunctionControl;
import com.wmp.downloader.tools.file.DataControl;
import com.wmp.speed_bump.common.background.tools.platform.AutoStart;
import com.wmp.speed_bump.common.background.tools.resource.control.IconControl;
import com.wmp.speed_bump.platform.ui.swing.tools.ThemeChanger;
import com.wmp.speed_bump.common.ui.ToastMessage;
import com.wmp.speed_bump.platform.ui.swing.tools.UITools;
import com.wmp.downloader.ui.Downloader;
import com.wmp.speed_bump.platform.ui.swing.components.FileAssociationPanel;
import com.wmp.speed_bump.platform.ui.swing.components.PathSelectionPanel;
import com.wmp.speed_bump.common.background.tools.SBLogger;
import com.wmp.speed_bump.platform.ui.swing.tools.fluent.FluentUi;
import org.jdesktop.swingx.color.EyeDropperColorChooserPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SettingsPanel {

    private static final SBLogger logger = SBLogger.getLogger(SettingsPanel.class);

    public JPanel settingsPanel;
    private JButton refreshButton;
    private JButton saveButton;
    private JTabbedPane tabbedPane2;
    private JScrollPane personalizedSetsScrollPane;
    private JComboBox<ThemeChanger.ThemeChoice> themeComboBox;
    private JCheckBox isUseHeavyWeightToastCheckBox;
    private JTextField accentColorTextField;
    private JButton accentColorChooseButton;
    private JComboBox FunctionDialogStyleComboBox;
    private JScrollPane platformSetsScrollPane;
    private JPanel platformSetsPanel;
    private JScrollPane downloadSetsScrollPane;
    private JTextField ThreadNumLabel;
    private JSlider ThreadNumSlider;
    private JCheckBox isUseClipBoardListenerCheckBox;
    private JCheckBox isUseSSLCheckBox;
    private JTextField portTextField;
    private JButton portSaveButton;
    private JButton PortDefaultButton;
    private JScrollPane DataControlSetsScrollPane;
    private JButton deleteTempFolderDataButton;
    private JButton dataPathButton;
    private JButton downloadFilesPathButton;
    private JPanel ThemeControlPanel;
    private JPanel BackgroundControlPanel;
    private JPanel TextUIControlPanel;
    private PathSelectionPanel backgroundSelectionPanel;
    private JComboBox<String> BackgroundModeComboBox;
    private JSlider alphaSlider;
    private JComboBox<String> FontListComboBox;
    private JSpinner fontSizeSpinner;
    private JComboBox<String> laugComboBox;
    private JCheckBox isStartCheckUpdateCheckBox;
    private FileAssociationPanel torrentFileAssociationPanel;
    private JCheckBox isAutoStartCheckBox;
    private PathSelectionPanel pathSelectionPanel;
    private PathSelectionPanel tempPathSelectionPanel;
    private JCheckBox isUseSystemMsgCheckBox;
    private JButton deleteLogButton;
    private JSlider componentArcSlider;
    private JCheckBox ignorePluginVAPCheckBox;
    private JCheckBox isUseSwingUIProCheckBox;

    private final Downloader downloader;

    public SettingsPanel(Downloader downloader) {
        this.downloader = downloader;
    }

    private void createUIComponents() {
        backgroundSelectionPanel = new PathSelectionPanel(StringFormat.translate("settings", "settings.personalized.background_path"), new File(DataControl.get("background", "")), SystemFileChooser.FILES_ONLY);
        pathSelectionPanel = new PathSelectionPanel(StringFormat.translate("common", "save_path"), DataControl.getDownloadFilePath());
        tempPathSelectionPanel = new PathSelectionPanel(StringFormat.translate("common", "temp_path"), new File(DataControl.get("TempFilePath", DataControl.getDefaultTempPath().getAbsolutePath())));

        fontSizeSpinner = new JSpinner(new SpinnerNumberModel(DataControl.get("FontSize", 12).intValue(), 1, Integer.MAX_VALUE, 1));

        torrentFileAssociationPanel = new FileAssociationPanel("torrent", StringFormat.translate("file_association.torrent"), "/com/wmp/speed_bump/common/background/resource/icon/file_assoication/torrent_file");

        platformSetsScrollPane = UITools.setScrollPaneUnOpaque(new JScrollPane(platformSetsPanel));
    }

    public void initSettingsComponents() {
        ThemeChanger.addInDynamicConverter(
                downloader::updateDefaultButton
        );

        UITools.setScrollPaneUnOpaque(downloadSetsScrollPane);
        UITools.setScrollPaneUnOpaque(personalizedSetsScrollPane);
        UITools.setScrollPaneUnOpaque(DataControlSetsScrollPane);

        downloadSetsScrollPane.getVerticalScrollBar().setUnitIncrement(10);

        isUseSSLCheckBox.setSelected(DataControl.get("isUseSSL", false));
        isUseClipBoardListenerCheckBox.setSelected(DataControl.get("isUseClipBoardListener", false));
        ThreadNumSlider.setValue(DataControl.get("ThreadNum", 64));
        ThreadNumLabel.setText(String.valueOf(ThreadNumSlider.getValue()));
        alphaSlider.setValue((int) (DataControl.get("background_alpha", new java.math.BigDecimal("0.3")).floatValue() * 100));
        isStartCheckUpdateCheckBox.setSelected(DataControl.get("is_start_check_update", true));
        accentColorTextField.setText(DataControl.get("accent_color", "05E666"));
        componentArcSlider.setValue(DataControl.get("component_arc", 10));
        portTextField.setText(String.valueOf(DataControl.get("port", 5465)));
        isAutoStartCheckBox.setSelected(AutoStart.isAutoStart());
        isUseSystemMsgCheckBox.setSelected(DataControl.get("is_use_system_msg", false));
        ignorePluginVAPCheckBox.setSelected(DataControl.get("ignore_plugin_VAP", false));
        isUseSwingUIProCheckBox.setSelected(DataControl.get("is_use_swing_ui_pro", true));

        BackgroundModeComboBox.addItem("None");
        BackgroundModeComboBox.addItem("Image");

        BackgroundModeComboBox.setSelectedItem(DataControl.get("background_mode", "None"));

        backgroundSelectionPanel.setPath(DataControl.get("background", ""));
        //backgroundSelectionPanel.setVisible(false);
        if (Objects.equals(BackgroundModeComboBox.getSelectedItem(), "Image")) {
            backgroundSelectionPanel.setVisible(true);
        } else backgroundSelectionPanel.setVisible(false);

        //初始化语言设置项
        {
            String[] laugs = new String[]{
                    "简体中文(zh_cn)", "English(en_us)", "日本語(ja_JP)", "Русский язык(ru_RU)",
                    "繁體中文|臺灣(zh_TW)", "繁體中文|香港地區(zh_HK)"
            };

            var lauguage = DataControl.get("laug", Locale.getDefault().getLanguage());
            for (String laug : laugs) {
                laugComboBox.addItem(laug);

                Matcher matcher = Pattern.compile("\\((.+_.+)\\)").matcher(laug);
                if (matcher.find() && lauguage.equals(matcher.group(1))) {
                    lauguage = laug;
                }
            }

            laugComboBox.setSelectedItem(lauguage);
        }

        //初始化主题设置项
        {
            //只给「跟随系统 / 浅色 / 深色」三档。easyChanger 认识的另外几套
            //（Darcula / IntelliJ / Metal / Windows Classic / System）仍然可以写在配置文件里，
            //这里会把它们归到最近的一档显示，并且不会因此改写配置（见下面的监听器）。
            themeComboBox.removeAllItems();
            for (ThemeChanger.ThemeChoice choice : ThemeChanger.ThemeChoice.values()) {
                themeComboBox.addItem(choice);
            }
            themeComboBox.setSelectedItem(ThemeChanger.ThemeChoice.of(DataControl.get("theme", "Mac Light")));
        }

        //初始化字体设置项。必须用英文名列表：中文系统下 getAvailableFontFamilyNames()
        //给的是「微软雅黑」，而配置里存的是 "Microsoft YaHei"，两边对不上，
        //下拉会悄悄退到列表第一项，用户一保存就把字体改错了。
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames(Locale.ENGLISH);
        for (String font : fonts) FontListComboBox.addItem(font);
        FontListComboBox.setSelectedItem(DataControl.get("Font", "Microsoft YaHei"));

        isUseHeavyWeightToastCheckBox.setSelected(DataControl.get("is_use_heavy_weight.toast", false));

        //初始化功能性窗口的样式数据
        FunctionDialogStyleComboBox.removeAllItems();
        FunctionDialogStyleComboBox.addItem(StringFormat.translate("settings.personalized.function_dialog_style.use_embed_dialog"));
        FunctionDialogStyleComboBox.addItem(StringFormat.translate("settings.personalized.function_dialog_style.use_local_embed_dialog"));
        FunctionDialogStyleComboBox.addItem(StringFormat.translate("settings.personalized.function_dialog_style.use_dialog"));
        FunctionDialogStyleComboBox.setSelectedIndex(DataControl.get("function_dialog.style", 0));

        TestFunctionControl.run(1003, 1, ()->{
            isUseClipBoardListenerCheckBox.setVisible(true);
        }, () -> {
            isUseClipBoardListenerCheckBox.setSelected(false);
            isUseClipBoardListenerCheckBox.setVisible(false);
        });

        //添加图标
        IconControl.addInDynamicConverter(
                () -> dataPathButton.setIcon(IconControl.getIcon("folder", dataPathButton.getFont().getSize())),
                () -> downloadFilesPathButton.setIcon(IconControl.getIcon("folder", downloadFilesPathButton.getFont().getSize())),
                () -> deleteTempFolderDataButton.setIcon(IconControl.getIcon("trash", deleteTempFolderDataButton.getFont().getSize())),
                () -> deleteLogButton.setIcon(IconControl.getIcon("trash", deleteTempFolderDataButton.getFont().getSize())),
                () -> accentColorChooseButton.setIcon(IconControl.getIcon("eyedropper", accentColorChooseButton.getFont().getSize()))
        );
        IconControl.addInDynamicConverter(
                () -> refreshButton.setIcon(IconControl.getIcon("refresh", refreshButton.getFont().getSize())),
                () -> saveButton.setIcon(IconControl.getIcon("save", saveButton.getFont().getSize()))
        );

        //添加监听
        //注意：这里曾经注册过 `downloader.mainTabbedPane.addChangeListener(...updateDefaultButton)`。
        //该监听器注册在共享的标签栏上、且从不摘除，而本面板每次重载都会新建实例，
        //于是每重开一次主界面就多留一个监听器，并把它所属的旧面板整棵组件树钉在内存里。
        //「切换标签页更新默认按钮」已统一挪到 Downloader.regeditLazyLoadPanel() 里只注册一次。
        ThreadNumSlider.addChangeListener(e -> {
            ThreadNumLabel.setText(String.valueOf(ThreadNumSlider.getValue()));
            ThreadNumLabel.setSize(ThreadNumLabel.getPreferredSize());
        });


        //动态保存
        BackgroundModeComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                DataControl.putAndSave("background_mode", e.getItem().toString());
                if (e.getItem().equals("Image")) {
                    backgroundSelectionPanel.setVisible(true);
                } else {
                    backgroundSelectionPanel.setVisible(false);
                }
                ToastMessage.Utils.createSaveAndApplyMsg();
            }

        });
        backgroundSelectionPanel.setPathChangeListener(path -> {
            DataControl.putAndSave("background", path);
            ToastMessage.Utils.createSaveAndApplyMsg();
        });
        alphaSlider.addChangeListener(e -> {
            JSlider source = (JSlider) e.getSource();

            // 关键判断：如果正在调整中（鼠标按下拖拽），则忽略，直接返回
            if (source.getValueIsAdjusting()) {
                return;
            }
            DataControl.putAndSave("background_alpha", (float) alphaSlider.getValue() / 100.0f);
            ToastMessage.Utils.createSaveAndApplyMsg();
        });
        themeComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                var choice = (ThemeChanger.ThemeChoice) e.getItem();
                //当前配置本来就属于这一档（例如 Darcula 显示为「深色」）时直接跳过：
                //否则用户只是把选择挪开再挪回来，就会把配置文件里那套高级主题降级成 Mac Dark
                if (choice == ThemeChanger.ThemeChoice.of(DataControl.get("theme", "Mac Light"))) {
                    return;
                }
                DataControl.putAndSave("theme", choice.themeName());
                ThemeChanger.easyChanger();
                ToastMessage.Utils.createSaveAndApplyMsg();
            }
        });
        FontListComboBox.addActionListener(e -> {
            var fontName = FontListComboBox.getSelectedItem().toString();
            DataControl.putAndSave("Font", fontName);
            ThemeChanger.easyChanger();
            ToastMessage.Utils.createSaveAndApplyMsg();
        });
        isAutoStartCheckBox.addActionListener(_ -> {
            var selected = isAutoStartCheckBox.isSelected();

            if (DataControl.getAppPath() == null) {
                isAutoStartCheckBox.setSelected(!selected);
                ToastMessage.show(StringFormat.translate("error"), ToastMessage.ERROR);
                return;
            }

            try {
                AutoStart.setAutoStart(selected);
            } catch (Exception e) {
                logger.error("发生错误", e);
                isAutoStartCheckBox.setSelected(!selected);
                ToastMessage.show("Exception: " + e.getMessage(), ToastMessage.ERROR);
                return;
            }
            ToastMessage.Utils.createSaveAndApplyMsg();
        });
        FunctionDialogStyleComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                DataControl.putAndSave("function_dialog.style", FunctionDialogStyleComboBox.getSelectedIndex());
                ToastMessage.Utils.createSaveAndApplyMsg();
            }
        });
        isUseSystemMsgCheckBox.addActionListener(e -> {
            var selected = isUseSystemMsgCheckBox.isSelected();
            DataControl.putAndSave("is_use_system_msg", selected);
            ToastMessage.Utils.createSaveAndApplyMsg();
        });
        ignorePluginVAPCheckBox.addActionListener(e -> {
            DataControl.putAndSave("ignore_plugin_VAP", ignorePluginVAPCheckBox.isSelected());
            ToastMessage.Utils.createSaveAndApplyMsg();
        });


        //下次生效
        PortDefaultButton.addActionListener(_ -> {
            portTextField.setText("5465");
            DataControl.putAndSave("port", portTextField.getText());
            ToastMessage.Utils.createSaveAndApplyNextMsg();

        });
        portSaveButton.addActionListener(_ -> {
            //先判断是不是int
            try {
                Integer.parseInt(portTextField.getText());
            } catch (NumberFormatException e) {
                logger.error("错误的数字类型", e);
                ToastMessage.show(StringFormat.translate("settings.web.port_settings.num_err"), ToastMessage.ERROR);
                return;
            }
            DataControl.putAndSave("port", portTextField.getText());
            ToastMessage.Utils.createSaveAndApplyNextMsg();
        });
        laugComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                var lauguage = e.getItem().toString();
                Matcher matcher = Pattern.compile("\\((.+_.+)\\)").matcher(lauguage);
                if (matcher.find()) {
                    lauguage = matcher.group(1);
                }
                DataControl.putAndSave("laug", lauguage);
                ToastMessage.Utils.createSaveAndApplyNextMsg();
            }
        });
        isUseSwingUIProCheckBox.addActionListener(e -> {
            DataControl.putAndSave("is_use_swing_ui_pro", isUseSwingUIProCheckBox.isSelected());
            ToastMessage.Utils.createSaveAndApplyNextMsg();
        });

        //强制刷新与保存
        refreshButton.addActionListener(e -> {
            DataControl.load();
            isUseSSLCheckBox.setSelected(DataControl.get("isUseSSL", false));
            isUseClipBoardListenerCheckBox.setSelected(DataControl.get("isUseClipBoardListener", false));
            isUseHeavyWeightToastCheckBox.setSelected(DataControl.get("is_use_heavy_weight.toast", false));
            FunctionDialogStyleComboBox.setSelectedIndex(DataControl.get("function_dialog.style", 0));
            isStartCheckUpdateCheckBox.setSelected(DataControl.get("is_start_check_update", true));
            componentArcSlider.setValue(DataControl.get("component_arc", 10));
            //IsUseSquareComponentCheckBox.setSelected(DataControl.get("is_use_square_component", true));
            isUseSystemMsgCheckBox.setSelected(DataControl.get("is_use_system_msg", false));
            ignorePluginVAPCheckBox.setSelected(DataControl.get("ignore_plugin_VAP", false));

            ThreadNumSlider.setValue(DataControl.get("ThreadNum", 64));
            ThreadNumLabel.setText(String.valueOf(ThreadNumSlider.getValue()));
            pathSelectionPanel.setPath(DataControl.getDownloadFilePath().getAbsolutePath());
            tempPathSelectionPanel.setPath(DataControl.get("TempFilePath", DataControl.getDataPath().getAbsolutePath()));
            FontListComboBox.setSelectedItem(DataControl.get("Font", "Microsoft YaHei"));
            fontSizeSpinner.setValue(DataControl.get("FontSize", 12));
            themeComboBox.setSelectedItem(ThemeChanger.ThemeChoice.of(DataControl.get("theme", "Mac Light")));

            accentColorTextField.setText(DataControl.get("accent_color", "05E666"));

            isUseSwingUIProCheckBox.setSelected(DataControl.get("is_use_swing_ui_pro", true));
            isAutoStartCheckBox.setSelected(AutoStart.isAutoStart());

            downloader.updateBackground();
            downloader.updateChildBounds(); // FIX 使用统一方法

            ThemeChanger.easyChanger();
        });


        accentColorChooseButton.addActionListener(e -> {
            Color color = null;
            try {
                color = Color.decode("#" + accentColorTextField.getText());
            } catch (NumberFormatException ex) {
                color = new Color(0x29a5e3);
            }
            var colorChooser = new JColorChooser();
            colorChooser.addChooserPanel(new EyeDropperColorChooserPanel());


            var dialog = JColorChooser.createDialog(downloader, StringFormat.translate("settings.personalized.accent_color"), true, colorChooser,
                    e2 -> {
                        var result = colorChooser.getColor();

                        accentColorTextField.setText(String.format("%06X", result.getRGB() & 0x00FFFFFF));
                    },
                    e2 ->{}
            );
            dialog.setVisible(true);

        });

        dataPathButton.addActionListener(e -> {
            try {
                FileOperation.openFile(DataControl.getDataPath());
            } catch (IOException ex) {
                logger.error("文件打开失败", ex);
            }
        });

        downloadFilesPathButton.addActionListener(e -> {
            try {
                FileOperation.openFile(DataControl.getDownloadFilePath());
            } catch (IOException ex) {
                logger.error("文件打开失败", ex);
            }
        });

        deleteTempFolderDataButton.addActionListener(e -> {
            var tempPath = DataControl.getTempPath();
            DataControl.deleteFolder(tempPath);
        });

        deleteLogButton.addActionListener(e -> {
            var tempPaths = DataControl.getLogPath().listFiles(
                    (dir, name) -> !(name.equals("error.log") || name.equals("app.log"))
            );
            for (var tempPath : tempPaths) {
                DataControl.delete(tempPath);
            }
        });

        saveButton.addActionListener(e -> {
            DataControl.put("isUseSSL", isUseSSLCheckBox.isSelected());
            DataControl.put("isUseClipBoardListener", isUseClipBoardListenerCheckBox.isSelected());
            DataControl.put("ThreadNum", ThreadNumSlider.getValue());
            DataControl.put("DownloadFilePath", pathSelectionPanel.getPath());
            DataControl.put("TempFilePath", tempPathSelectionPanel.getPath());
            DataControl.put("FontSize", fontSizeSpinner.getValue());
            DataControl.put("is_use_heavy_weight.toast", isUseHeavyWeightToastCheckBox.isSelected());
            DataControl.put("is_start_check_update", isStartCheckUpdateCheckBox.isSelected());
            DataControl.put("accent_color", accentColorTextField.getText());
            DataControl.put("component_arc", componentArcSlider.getValue());


            DataControl.save();
            DataControl.load();

            downloader.updateBackground();
            downloader.updateChildBounds(); // FIX 使用统一方法

            ToastMessage.show(downloader, StringFormat.translate("settings", "settings.save.tip"), ToastMessage.SUCCESS);
            ThemeChanger.easyChanger();
        });
    }

    public JButton getSaveButton() {
        return saveButton;
    }
}
