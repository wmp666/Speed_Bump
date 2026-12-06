package com.wmp.downloader.newArchitecture.abstractTask;

import com.alibaba.fastjson2.JSONObject;
import com.formdev.flatlaf.util.ColorFunctions;
import com.wmp.downloader.newArchitecture.abstractTask.downloadTask.StatusTipPanel;
import com.wmp.downloader.tools.file.DataControl;
import com.wmp.downloader.tools.file.FileOperation;
import com.wmp.speed_bump.common.background.tools.TaskControl;
import com.wmp.speed_bump.common.background.tools.TaskRunnable;
import com.wmp.speed_bump.common.background.tools.StringFormat;
import com.wmp.speed_bump.common.background.tools.resource.control.IconControl;
import com.wmp.speed_bump.common.background.tools.SBLogger;
import com.wmp.speed_bump.common.ui.ToastMessage;
import com.wmp.speed_bump.platform.ui.swing.tools.ThemeChanger;
import com.wmp.speed_bump.platform.ui.swing.tools.UITools;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceAdapter;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTask extends JPanel {
    private static final SBLogger logger = SBLogger.getLogger(AbstractTask.class);
    protected JPanel mainPanel;
    protected JLabel iconPanel;
    protected JLabel nameLabel;
    protected JButton exitButton;
    protected JButton openButton;
    protected JButton downloadControlButton;
    protected JButton openInFolderButton;
    protected JPanel infoPanel;
    //protected JLabel infoLabel;
    protected JScrollPane ProgressBarsScrollPane;
    protected JPanel ProgressBarsPanel;
    private JScrollPane infoScrollPane;
    protected String fileName;
    protected File savePath;
    protected boolean isStart = false;
    protected boolean isFinally = false;
    protected boolean isCanExit = false;
    protected int startCount = 0;
    private String originalFileName;
    protected JSONObject jsonObject;
    private TaskRunnable[] iconTaskRunnables;
    private TaskRunnable[] themeTaskRunnables;

    private final ArrayList<StatusTipPanel> statusTipPanelArrayList = new ArrayList<>();



    public AbstractTask(JSONObject jsonObject) {
        jsonObject.put("ProgressBarsPanel", ProgressBarsPanel);
        this.jsonObject = jsonObject;
        this.fileName = StringFormat.sanitizeName(jsonObject.getString("rootName"));

        this.savePath = StringFormat.sanitizeFile(new File(jsonObject.getString("savePath")));
        setName(fileName);

        this.setLayout(new BorderLayout());
        this.setOpaque(false);

        this.add(mainPanel);

        downloadControlButton.setToolTipText(StringFormat.translate("task", "task.download_task.download_control.start"));
        ProgressBarsScrollPane.getVerticalScrollBar().setUnitIncrement(10);
        ProgressBarsScrollPane.setBorder(null);
        ProgressBarsScrollPane.getViewport().setOpaque(false);
        ProgressBarsScrollPane.setOpaque(false);

        JLabel iconSize = new JLabel();
        iconSize.putClientProperty("FlatLaf.style", "font: $h1.font");

        UITools.setScrollPaneUnOpaque(infoScrollPane);

        themeTaskRunnables = ThemeChanger.addInDynamicConverter(
                () -> {
                    Color base = UIManager.getColor("Panel.background");
                    Color adjusted = DataControl.get("theme_type", "light").equals("dark")
                            ? ColorFunctions.lighten(base, 0.1f)
                            : ColorFunctions.darken(base, 0.1f);
                    Color translucent = new Color(adjusted.getRed(), adjusted.getGreen(), adjusted.getBlue(), 150);
                    mainPanel.setBackground(translucent);
                    // 不要设置 mainPanel.setOpaque(false)，已在 createUIComponents 中设置
                    SwingUtilities.invokeLater(this::updateNameLabel);
                }
        );

        originalFileName = (fileName != null) ? fileName : StringFormat.translate("task", "task.download_task.no_name_file");
        nameLabel.setText(originalFileName); // 先显示完整名称
        nameLabel.putClientProperty("FlatLaf.style", "font: $h2.font");

        //按钮设置
        iconTaskRunnables = IconControl.addInDynamicConverter(
                () -> iconPanel.setIcon(getIcon(iconSize.getFont().getSize())),
                () -> exitButton.setIcon(IconControl.getIcon("close", iconSize.getFont().getSize())),
                () -> openButton.setIcon(IconControl.getIcon("file", iconSize.getFont().getSize())),
                () -> downloadControlButton.setIcon(IconControl.getIcon(isFinally || isStart ? "pause" : "start", iconSize.getFont().getSize())),
                () -> openInFolderButton.setIcon(IconControl.getIcon("folder", iconSize.getFont().getSize()))
        );
        downloadControlButton.addActionListener(e -> {
            if (isStart) {
                stop();
                downloadControlButton.setToolTipText(StringFormat.translate("task", "task.download_task.download_control.resume"));
            } else if (!isFinally) {

                start();


                downloadControlButton.setToolTipText(StringFormat.translate("task", "task.download_task.download_control.pause"));
            }
            for (var dynamicConverterTask : iconTaskRunnables) {
                dynamicConverterTask.task();
            }
        });
        openButton.addActionListener(e -> {
            try {
                FileOperation.openFile(new File(savePath, this.fileName));
            } catch (Exception ex) {
                ToastMessage.show(this, StringFormat.translate("task", "task.download_task.open_file_failed") + "\n" + new File(savePath, this.fileName), ToastMessage.ERROR);
                logger.error("文件打开失败", ex);
            }
        });
        openInFolderButton.addActionListener(e -> {
            try {
                FileOperation.openFile(savePath);
            } catch (Exception ex) {
                ToastMessage.show(this, StringFormat.translate("task", "task.download_task.open_folder_failed"), ToastMessage.ERROR);
                logger.error("文件夹打开失败", ex);
            }
        });

        exitButton.addActionListener(e -> {

            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.add(new JLabel(StringFormat.translate("task.download_task.close.confirm")), BorderLayout.CENTER);

            var isDeleteCheckBox = new JCheckBox(StringFormat.translate("task.download_task.close.is_delete"));
            isDeleteCheckBox.setSelected(DataControl.get("isDeleteWhenCloseTask", false));
            if (isSupportDeleteWhenExit()) panel.add(isDeleteCheckBox, BorderLayout.SOUTH);

            var i = JOptionPane.showConfirmDialog(
                            this,
                            panel,
                            StringFormat.translate("close"),
                            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null
                            );
            if (i == JOptionPane.YES_OPTION) {
                //暂停成功
                if (stop()) {
                    removeAllStatusTip();
                    try {
                        doWhenExit();
                    } catch (Exception ex) {
                        logger.error("关闭任务执行失败");
                        ToastMessage.show(this, StringFormat.translate("task", "task.stop_failed"), ToastMessage.ERROR);

                    }

                    //删除文件
                    if (isSupportDeleteWhenExit()) {
                        if (isDeleteCheckBox.isSelected()) {
                            DataControl.delete(new File(savePath, fileName), true);
                        }
                        DataControl.putAndSave("isDeleteWhenCloseTask", isDeleteCheckBox.isSelected());
                    }

                    this.setVisible(false);
                    isCanExit = true;

                    TaskControl.removeTask(this);

                    IconControl.removeInDynamicConverter(iconTaskRunnables);
                    ThemeChanger.removeDynamicConverter(themeTaskRunnables);
                    //清除已有的进度条
                    ProgressBarsPanel.removeAll();


                }
            }

        });

        // 在构造方法最后，添加组件监听器
        mainPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateNameLabel();
            }
        });


        //添加拖拽操作
        DragSource dragSource = DragSource.getDefaultDragSource();

        dragSource.createDefaultDragGestureRecognizer(iconPanel, DnDConstants.ACTION_COPY,
                dge -> {
                    if (!isFinally) {
                        return;
                    }
                    try {
                        //构建文件列表
                        List<File> fileList = new ArrayList<>();
                        fileList.add(new File(savePath, fileName));

                        // 3. 创建 Transferable
                        Transferable transferable = new Transferable() {
                            @Override
                            public DataFlavor[] getTransferDataFlavors() {
                                return new DataFlavor[]{DataFlavor.javaFileListFlavor};
                            }

                            @Override
                            public boolean isDataFlavorSupported(DataFlavor flavor) {
                                return DataFlavor.javaFileListFlavor.equals(flavor);
                            }

                            @Override
                            public Object getTransferData(DataFlavor flavor)
                                    throws UnsupportedFlavorException, IOException {
                                if (isDataFlavorSupported(flavor)) {
                                    return fileList;
                                }
                                throw new UnsupportedFlavorException(flavor);
                            }
                        };

                        // 4. 抓取面板快照作为拖拽图像
                        BufferedImage snapshot = captureComponent(AbstractTask.this);
                        // 计算偏移量：鼠标相对于面板左上角的位置
                        Point mouseLoc = dge.getDragOrigin();
                        Point panelLoc = getLocationOnScreen();
                        Point offset = new Point(mouseLoc.x - panelLoc.x, mouseLoc.y - panelLoc.y);
                        // 限制偏移量在图像范围内
                        offset.x = Math.clamp(offset.x, 0, snapshot.getWidth());
                        offset.y = Math.clamp(offset.y, 0, snapshot.getHeight());

                        // 5. 开始拖拽，使用自定义图像
                        dge.startDrag(
                                DragSource.DefaultCopyDrop,
                                snapshot,
                                offset,
                                transferable,
                                new DragSourceAdapter() {
                                    @Override
                                    public void dragDropEnd(DragSourceDropEvent dsde) {
                                        var isSuccess = dsde.getDropSuccess();
                                        logger.info("拖拽情况：" + isSuccess);
                                    }
                                }
                        );
                    } catch (Exception ex) {
                        logger.error("拖拽文件操作失败", ex);
                    }
                });

        iconPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        // 并且为了确保初始显示正确，在窗口完全展示后再调用一次
        SwingUtilities.invokeLater(this::updateNameLabel);

    }

    /**
     * 捕获组件的图像
     */
    private BufferedImage captureComponent(Component component) {
        if (!DragSource.isDragImageSupported()) return null;
        // 确保组件尺寸有效
        int w = component.getWidth();
        int h = component.getHeight();
        if (w == 0 || h == 0) {
            w = component.getPreferredSize().width;
            h = component.getPreferredSize().height;
            component.setSize(w, h);
            component.doLayout();
        }
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        if (component.isOpaque()) {
            g2d.setColor(component.getBackground());
            g2d.fillRect(0, 0, w, h);
        }
        component.paint(g2d);
        g2d.dispose();
        return image;
    }

    /**
     * 根据标签实际宽度，自动截断文本并追加省略号
     */
    private void updateNameLabel() {
        if (nameLabel == null || originalFileName == null) return;

        // 获取标签的实际可用宽度（减去左右内边距）
        int availableWidth = nameLabel.getWidth() - 10;
        if (availableWidth <= 0) {
            // 宽度尚未确定，暂时显示完整名称
            nameLabel.setText(originalFileName);
            return;
        }

        FontMetrics fm = nameLabel.getFontMetrics(nameLabel.getFont());
        String ellipsis = "...";
        int ellipsisWidth = fm.stringWidth(ellipsis);

        // 1. 如果完整文件名能放下，直接显示，不加省略号
        if (fm.stringWidth(originalFileName) <= availableWidth) {
            nameLabel.setText(originalFileName);
            return;
        }

        // 2. 分离后缀（保留最后一个点之后的部分，包含点）
        int dotIndex = originalFileName.lastIndexOf('.');
        String prefix, suffix;
        if (dotIndex > 0) {
            prefix = originalFileName.substring(0, dotIndex);
            suffix = originalFileName.substring(dotIndex); // 包含 "."
        } else {
            prefix = originalFileName;
            suffix = "";
        }

        // 计算后缀 + 省略号占用的宽度
        int suffixWidth = fm.stringWidth(suffix);
        int fixedWidth = suffixWidth + ellipsisWidth;
        int maxPrefixWidth = availableWidth - fixedWidth;

        // 如果前缀本身就能放下（但完整放不下，这种情况极少）
        if (fm.stringWidth(prefix) <= maxPrefixWidth) {
            nameLabel.setText(prefix + ellipsis + suffix);
            return;
        }

        // 3. 对前缀进行逐字符缩短（高效，也可用二分）
        String truncatedPrefix = prefix;
        for (int i = prefix.length(); i > 0; i--) {
            String sub = prefix.substring(0, i);
            if (fm.stringWidth(sub) <= maxPrefixWidth) {
                truncatedPrefix = sub;
                break;
            }
        }
        // 极端情况：若截断后前缀为空，保留第一个字符
        if (truncatedPrefix.isEmpty() && !prefix.isEmpty()) {
            truncatedPrefix = prefix.substring(0, 1);
        }

        String finalText = truncatedPrefix + ellipsis + suffix;
        nameLabel.setText(finalText);
    }

    public final void start() {
        if (isStart || isFinally) return;
        isStart = true;

        startCount++;

        try {
            if (startCount == 1) {
                doWhenStart();
            } else doWhenRestart();
        } catch (Exception e) {
            startCount--;
            isStart = false;
            logger.error("任务异常", e);
            ToastMessage.show(this, StringFormat.translate("task", "task.download_task.download_error.confirm"), ToastMessage.ERROR);
        }

        downloadControlButton.setToolTipText(StringFormat.translate("task", "task.download_task.download_control.pause"));
        for (var dynamicConverterTask : iconTaskRunnables) {
            dynamicConverterTask.task();
        }
    }

    public final boolean stop() {
        if (!isStart || isFinally) return true;
        isStart = false;

        try {
            doWhenStop();
        } catch (Exception e) {
            isStart = true;
            logger.error("任务异常", e);
            ToastMessage.show(this, StringFormat.translate("task", "task.pause_failed"), ToastMessage.ERROR);
            return false;
        }

        downloadControlButton.setToolTipText(StringFormat.translate("task", "task.download_task.download_control.start"));
        for (var dynamicConverterTask : iconTaskRunnables) {
            dynamicConverterTask.task();
        }
        return true;
    }

    protected final void removeAllStatusTip(){
        statusTipPanelArrayList.forEach(StatusTipPanel::clear);
        statusTipPanelArrayList.clear();
        infoPanel.removeAll();
    }

    protected final void removeStatusTip(StatusTipPanel statusTipPanel){
        statusTipPanel.clear();
        statusTipPanelArrayList.remove(statusTipPanel);
        infoPanel.remove(statusTipPanel);
    }

    protected final StatusTipPanel[] addStatusTips(StatusTipPanel... statusTipPanels){
        for (var statusTipPanel : statusTipPanels) {
            addStatusTip(statusTipPanel);
        }
        return statusTipPanels;
    }

    protected final StatusTipPanel addStatusTip(ImageIcon icon, String defaultTip, boolean isCanReset){
        var statusTipPanel = new StatusTipPanel(icon, defaultTip, isCanReset);
        return addStatusTip(statusTipPanel);
    }

    protected final StatusTipPanel addStatusTip(StatusTipPanel statusTipPanel){
        statusTipPanelArrayList.add(statusTipPanel);
        infoPanel.add(statusTipPanel);
        return statusTipPanel;
    }

    /**
     * 在成功执行关闭后才会调用
     */
    public void doWhenExit() {
    }

    public abstract void doWhenStart() throws Exception;

    public abstract void doWhenRestart() throws Exception;

    public abstract void doWhenStop();

    public String getFileName() {
        return fileName;
    }

    private void createUIComponents() {
        // 自定义 mainPanel 以绘制半透明背景
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                // 应用透明度
                float alpha = 0.75f;
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2d.setColor(getBackground());
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
                // 绘制子组件
                super.paintComponent(g);
            }
        };
        mainPanel.setOpaque(false); // 必须为 false，避免 Swing 自动填充

        // 初始化其他组件
        ProgressBarsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        ProgressBarsScrollPane = new JScrollPane(ProgressBarsPanel);
        ProgressBarsScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        ProgressBarsScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        UITools.setScrollPaneUnOpaque(ProgressBarsScrollPane);
    }

    public boolean isFinally() {
        return isFinally;
    }

    /**
     * 任务是否正在运行（已启动且未结束/未暂停）。
     */
    public boolean isRunning() {
        return isStart && !isFinally;
    }

    public boolean isCanExit() {
        return isCanExit;
    }

    protected ImageIcon getIcon(int size) {
        return IconControl.getIcon("file", size);
    }

    /**
     * 删除的文件是否正确这取决于你设置的savePath/filename
     */
    public boolean isSupportDeleteWhenExit() {
        return true;
    }

    public void runWhenFinally(){}
}
