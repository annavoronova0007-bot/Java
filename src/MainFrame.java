package bsu.rfe.java.teacher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final GraphicsDisplay display = new GraphicsDisplay();

    public MainFrame() {
        super("Лабораторная работа №5 — Вариант B");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(display, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem openItem = new JMenuItem("Открыть файл с графиком");
        JMenuItem resetItem = new JMenuItem("Восстановить исходный график");
        JMenuItem exitItem = new JMenuItem("Выход");

        openItem.addActionListener(e -> openGraphics());
        resetItem.addActionListener(e -> display.reset());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(openItem);
        fileMenu.add(resetItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void openGraphics() {
        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (file.length() % 16 != 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Неверный формат файла",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        List<Double[]> graphicsData = new ArrayList<>();

        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {

            while (in.available() >= 16) {
                double x = in.readDouble();
                double y = in.readDouble();

                if (!Double.isFinite(x) || !Double.isFinite(y)) {
                    throw new IOException("Файл содержит некорректные данные");
                }

                graphicsData.add(new Double[]{x, y});
            }

            if (graphicsData.isEmpty()) {
                throw new IOException("Файл не содержит точек графика");
            }

            display.displayGraphics(graphicsData);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось открыть файл: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}