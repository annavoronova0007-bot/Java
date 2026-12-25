
import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

public class MainFrame extends JFrame {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private JFileChooser fileChooser;

    private JCheckBoxMenuItem showAxisMenuItem;
    private JCheckBoxMenuItem showMarkersMenuItem;
    private JCheckBoxMenuItem showTicksMenuItem;

    private final GraphicsDisplay display = new GraphicsDisplay();

    private boolean fileLoaded = false;

    public MainFrame() {
        super("Построение графиков функций");

        setSize(WIDTH, HEIGHT);

        Toolkit kit = Toolkit.getDefaultToolkit();

        setLocation(
                (kit.getScreenSize().width - WIDTH) / 2,
                (kit.getScreenSize().height - HEIGHT) / 2
        );

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        createMenu();

        getContentPane().add(display, BorderLayout.CENTER);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        setJMenuBar(menuBar);


        JMenu fileMenu = new JMenu("Файл");

        menuBar.add(fileMenu);

        Action openGraphicsAction = new AbstractAction(
                "Открыть файл с графиком"
        ) {
            @Override
            public void actionPerformed(ActionEvent event) {

                if (fileChooser == null) {
                    fileChooser = new JFileChooser();
                    fileChooser.setCurrentDirectory(new File("."));
                }

                if (fileChooser.showOpenDialog(MainFrame.this)
                        == JFileChooser.APPROVE_OPTION) {

                    openGraphics(fileChooser.getSelectedFile());
                }
            }
        };

        fileMenu.add(openGraphicsAction);

        JMenu graphicsMenu = new JMenu("График");

        menuBar.add(graphicsMenu);

        Action showAxisAction = new AbstractAction(
                "Показывать оси координат"
        ) {
            @Override
            public void actionPerformed(ActionEvent event) {
                display.setShowAxis(
                        showAxisMenuItem.isSelected()
                );
            }
        };

        showAxisMenuItem = new JCheckBoxMenuItem(showAxisAction);

        showAxisMenuItem.setSelected(true);

        graphicsMenu.add(showAxisMenuItem);

        Action showMarkersAction = new AbstractAction(
                "Показывать маркеры точек"
        ) {
            @Override
            public void actionPerformed(ActionEvent event) {
                display.setShowMarkers(
                        showMarkersMenuItem.isSelected()
                );
            }
        };

        showMarkersMenuItem =
                new JCheckBoxMenuItem(showMarkersAction);

        showMarkersMenuItem.setSelected(true);

        graphicsMenu.add(showMarkersMenuItem);

        Action showTicksAction = new AbstractAction(
                "Показывать деления на осях координат"
        ) {
            @Override
            public void actionPerformed(ActionEvent event) {
                display.setShowTicks(
                        showTicksMenuItem.isSelected()
                );
            }
        };

        showTicksMenuItem =
                new JCheckBoxMenuItem(showTicksAction);

        showTicksMenuItem.setSelected(true);

        graphicsMenu.add(showTicksMenuItem);

        graphicsMenu.addMenuListener(new GraphicsMenuListener());
    }


    private void openGraphics(File selectedFile) {

        try (DataInputStream in = new DataInputStream(
                new FileInputStream(selectedFile))) {

            long fileSize = selectedFile.length();

            if (fileSize == 0 || fileSize % 16 != 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Неверный формат файла с графиком",
                        "Ошибка загрузки",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int count = (int) (fileSize / 16);

            Double[][] graphicsData = new Double[count][2];

            for (int i = 0; i < count; i++) {
                double x = in.readDouble();
                double y = in.readDouble();

                if (!Double.isFinite(x) || !Double.isFinite(y)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Файл содержит некорректные координаты",
                            "Ошибка загрузки",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                graphicsData[i][0] = x;
                graphicsData[i][1] = y;
            }

            fileLoaded = true;

            display.showGraphics(graphicsData);

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка чтения координат точек из файла",
                    "Ошибка загрузки данных",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }


    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            MainFrame frame = new MainFrame();

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setVisible(true);
        });
    }


    private class GraphicsMenuListener implements MenuListener {

        @Override
        public void menuSelected(MenuEvent e) {

            showAxisMenuItem.setEnabled(fileLoaded);

            showMarkersMenuItem.setEnabled(fileLoaded);

            showTicksMenuItem.setEnabled(fileLoaded);
        }

        @Override
        public void menuDeselected(MenuEvent e) {
        }

        @Override
        public void menuCanceled(MenuEvent e) {
        }
    }
}

