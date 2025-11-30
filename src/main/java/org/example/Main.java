package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

public class Main extends JFrame {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 500;
    private static final int ARRAY_SIZE = 80;

    private final int[] array = new int[ARRAY_SIZE];
    private final SortPanel sortPanel = new SortPanel(array);
    private final JButton startButton = new JButton("Старт");
    private final JButton randomizeButton = new JButton("Случайный");
    private final JButton resetButton = new JButton("Сброс");

    // Анимационный таймер
    private Timer timer;
    // Индексы для пошаговой пузырьковой сортировки
    private int i = 0, j = 0;
    // Флаг, идёт ли сортировка
    private boolean sorting = false;

    public Main() {
        super("Визуализация сортировки пузырьком");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        generateRandomArray();
        sortPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT - 80));
        add(sortPanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 10));
        controls.add(startButton);
        controls.add(randomizeButton);
        controls.add(resetButton);
        add(controls, BorderLayout.SOUTH);

        // Таймер анимации: один шаг сортировки каждые 20 мс
        timer = new Timer(20, this::stepBubbleSort);

        startButton.addActionListener(this::onStart);
        randomizeButton.addActionListener(this::onRandomize);
        resetButton.addActionListener(this::onReset);
    }

    private void onStart(ActionEvent e) {
        if (!sorting) {
            sorting = true;
            i = 0;
            j = 0;
            timer.start();
            startButton.setEnabled(false);
            randomizeButton.setEnabled(false);
        }
    }

    private void onRandomize(ActionEvent e) {
        if (!sorting) {
            generateRandomArray();
            sortPanel.repaint();
        }
    }

    private void onReset(ActionEvent e) {
        timer.stop();
        sorting = false;
        i = 0;
        j = 0;
        startButton.setEnabled(true);
        randomizeButton.setEnabled(true);
        sortPanel.setHighlight(-1, -1);
        sortPanel.repaint();
    }

    private void generateRandomArray() {
        Random rnd = new Random();
        for (int k = 0; k < array.length; k++) {
            // Высоты от 10 до (панель высота - отступ)
            array[k] = 10 + rnd.nextInt(sortPanel.getHeight() > 0 ? sortPanel.getHeight() - 40 : HEIGHT - 120);
        }
    }

    private void stepBubbleSort(ActionEvent e) {
        if (i >= array.length - 1) {
            timer.stop();
            sorting = false;
            startButton.setEnabled(true);
            randomizeButton.setEnabled(true);
            sortPanel.setHighlight(-1, -1);
            sortPanel.repaint();
            return;
        }

        sortPanel.setHighlight(j, j + 1);

        if (array[j] > array[j + 1]) {
            // Обмен
            int tmp = array[j];
            array[j] = array[j + 1];
            array[j + 1] = tmp;
        }

        j++;
        if (j >= array.length - 1 - i) {
            j = 0;
            i++;
        }

        sortPanel.repaint();
    }

    private static class SortPanel extends JPanel {
        private final int[] array;
        private int highlightA = -1;
        private int highlightB = -1;

        public SortPanel(int[] array) {
            this.array = array;
            setBackground(Color.DARK_GRAY);
        }

        public void setHighlight(int a, int b) {
            this.highlightA = a;
            this.highlightB = b;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (array.length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            int padding = 20;
            int barSpace = width - 2 * padding;
            int barWidth = Math.max(1, barSpace / array.length);
            int gap = Math.max(0, (barSpace - barWidth * array.length) / Math.max(1, array.length - 1));
            int x = padding;

            int maxValue = 0;
            for (int v : array) maxValue = Math.max(maxValue, v);
            double scale = maxValue > 0 ? (height - 2.0 * padding) / maxValue : 1.0;

            for (int i = 0; i < array.length; i++) {
                int barHeight = (int) Math.round(array[i] * scale);
                int y = height - padding - barHeight;

                Color base = new Color(0x4FC3F7);
                Color highlight = new Color(0xFF7043);

                g2.setColor((i == highlightA || i == highlightB) ? highlight : base);
                g2.fillRect(x, y, barWidth, barHeight);

                g2.setColor(new Color(0x263238));
                g2.drawRect(x, y, barWidth, barHeight);

                x += barWidth + gap;
            }

            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
            g2.drawString("Пузырьковая сортировка (Bubble Sort)", padding, padding + 5);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}
