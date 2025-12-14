package org.author.demo;

import javax.swing.*;
import java.awt.*;


public class Main {

    public static final int STUDENT_ID = 8;
    public static final int N_PART1 = 10 + STUDENT_ID;
    public static final int N_PART2 = 8;

    // клас для комплексних чисел
    static class Complex {
        final double real;
        final double imag;

        public Complex(double real, double imag) {
            this.real = real;
            this.imag = imag;
        }

        public double getAmplitude() {
            return Math.sqrt(real * real + imag * imag);
        }

        public double getPhase() {
            return Math.atan2(imag, real);
        }

        public Complex plus(Complex other) {
            return new Complex(this.real + other.real, this.imag + other.imag);
        }

        public Complex times(Complex other) {
            double newReal = this.real * other.real - this.imag * other.imag;
            double newImag = this.real * other.imag + this.imag * other.real;
            return new Complex(newReal, newImag);
        }

        @Override
        public String toString() {
            if (imag >= 0)
                return String.format("%.3f + %.3fj", real, imag);
            else
                return String.format("%.3f - %.3fj", real, Math.abs(imag));
        }
    }

    // клас для результатів
    static class DftResult {
        final Complex[] coefficients;
        final long computationTimeNs;
        long additions;
        long multiplications;

        public DftResult(Complex[] coefficients, long time, long adds, long muls) {
            this.coefficients = coefficients;
            this.computationTimeNs = time;
            this.additions = adds;
            this.multiplications = muls;
        }
    }

    // обчислення ДПФ
    public static DftResult computeDft(double[] signal, int N) {
        Complex[] coefficients = new Complex[N];
        long additions = 0;
        long multiplications = 0;
        long startTime = System.nanoTime();

        // основний цикл обчислення ДПФ
        for (int k = 0; k < N; k++) {
            double realSum = 0;
            double imagSum = 0;
            for (int n = 0; n < N; n++) {
                double angle = 2.0 * Math.PI * k * n / N;
                multiplications += 3; // обчислення кута
                double cosVal = Math.cos(angle);
                double sinVal = Math.sin(angle);
                realSum += signal[n] * cosVal;
                multiplications++;
                additions++;
                imagSum -= signal[n] * sinVal;
                multiplications++;
                additions++;
            }
            coefficients[k] = new Complex(realSum, imagSum);
        }

        long endTime = System.nanoTime();
        return new DftResult(coefficients, endTime - startTime, additions, multiplications);
    }

    // обчислення оберненого ДПФ
    public static double[] computeIdft(Complex[] coefficients, int N) {
        double[] reconstructedSignal = new double[N];
        for (int n = 0; n < N; n++) {
            Complex sum = new Complex(0, 0);
            for (int k = 0; k < N; k++) {
                double angle = 2.0 * Math.PI * k * n / N;
                Complex W = new Complex(Math.cos(angle), Math.sin(angle));
                sum = sum.plus(coefficients[k].times(W));
            }
            reconstructedSignal[n] = sum.real / N;
        }
        return reconstructedSignal;
    }

    // генерація довільного сигналу
    public static double[] generateArbitrarySignal(int N) {
        double[] signal = new double[N];
        for (int i = 0; i < N; i++) {
            signal[i] = i; // просто беру послідовність 0,1,2,...
        }
        return signal;
    }

    // генерація сигналу за варіантом
    public static double[] generateSignalFromStudentId(int studentId) {
        int Nc = 96 + studentId;
        String binary = Integer.toBinaryString(Nc);

        // доповнюю до 7 біт
        while (binary.length() < 7) {
            binary = "0" + binary;
        }

        // додаю біт зліва (0 бо номер парний)
        String bit8 = (studentId % 2 == 0) ? "0" : "1";
        String fullBinary = bit8 + binary;

        double[] signal = new double[8];
        for (int i = 0; i < 8; i++) {
            signal[i] = Character.getNumericValue(fullBinary.charAt(i));
        }

        return signal;
    }

    // панель для малювання графіків
    static class ChartPanel extends JPanel {
        private double[] xData;
        private double[] yData;
        private String title;
        private boolean isBar;

        public ChartPanel(double[] xData, double[] yData, String title, boolean isBar) {
            this.xData = xData;
            this.yData = yData;
            this.title = title;
            this.isBar = isBar;
            setPreferredSize(new Dimension(550, 350));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            int margin = 50;
            int width = getWidth() - 2 * margin;
            int height = getHeight() - 2 * margin;

            // Заголовок
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(title, 50, 25);

            // Малюю осі
            g2.drawLine(margin, margin, margin, margin + height);
            g2.drawLine(margin, margin + height, margin + width, margin + height);

            if (xData.length == 0) return;

            // Знаходжу мін/макс
            double minY = yData[0], maxY = yData[0];
            for (double v : yData) {
                minY = Math.min(minY, v);
                maxY = Math.max(maxY, v);
            }

            double range = maxY - minY;
            if (range < 0.001) range = 1;
            minY -= range * 0.1;
            maxY += range * 0.1;

            // Малюю дані
            g2.setColor(new Color(70, 130, 180));

            if (isBar) {
                // стовпчики
                int barWidth = Math.max(3, width / (xData.length * 2));
                for (int i = 0; i < xData.length; i++) {
                    int x = margin + i * width / (xData.length - 1);
                    int y = margin + height - (int)((yData[i] - minY) / (maxY - minY) * height);
                    int h = margin + height - y;
                    g2.fillRect(x - barWidth/2, y, barWidth, h);
                }
            } else {
                // лінії і точки
                g2.setStroke(new BasicStroke(1.5f));
                for (int i = 0; i < xData.length - 1; i++) {
                    int x1 = margin + i * width / (xData.length - 1);
                    int y1 = margin + height - (int)((yData[i] - minY) / (maxY - minY) * height);
                    int x2 = margin + (i+1) * width / (xData.length - 1);
                    int y2 = margin + height - (int)((yData[i+1] - minY) / (maxY - minY) * height);
                    g2.drawLine(x1, y1, x2, y2);
                }

                g2.setColor(Color.RED);
                for (int i = 0; i < xData.length; i++) {
                    int x = margin + i * width / (xData.length - 1);
                    int y = margin + height - (int)((yData[i] - minY) / (maxY - minY) * height);
                    g2.fillOval(x-3, y-3, 6, 6);
                }
            }
        }
    }

    // Показати графік
    public static void showChart(double[] xData, double[] yData, String title, boolean isBar) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new ChartPanel(xData, yData, title, isBar));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // ЧАСТИНА 1
        System.out.println(" Частина 1: Пряме ДПФ ");
        System.out.println("N = 10 + n = " + N_PART1 + "\n");

        // п.1-4: Обчислення ДПФ для довільного сигналу
        double[] signal_f = generateArbitrarySignal(N_PART1);
        System.out.println("Вхідний сигнал f:");
        System.out.print("[");
        for (int i = 0; i < signal_f.length; i++) {
            System.out.print((int)signal_f[i]);
            if (i < signal_f.length - 1) System.out.print(", ");
        }
        System.out.println("]\n");

        DftResult result_f = computeDft(signal_f, N_PART1);

        System.out.println("Коефіцієнти Фур'є C_k:");
        for (int k = 0; k < N_PART1; k++) {
            System.out.println("C_" + k + " = " + result_f.coefficients[k]);
        }

        System.out.println("\nСпектр амплітуд |C_k|:");
        double[] k_vals = new double[N_PART1];
        double[] amplitudes = new double[N_PART1];
        for (int k = 0; k < N_PART1; k++) {
            k_vals[k] = k;
            amplitudes[k] = result_f.coefficients[k].getAmplitude();
            System.out.printf("|C_%d| = %.4f\n", k, amplitudes[k]);
        }

        System.out.println("\nСпектр фаз arg(C_k):");
        double[] phases = new double[N_PART1];
        for (int k = 0; k < N_PART1; k++) {
            phases[k] = result_f.coefficients[k].getPhase();
            System.out.printf("arg(C_%d) = %.4f рад\n", k, phases[k]);
        }

        // п.5: Показники
        System.out.println("\nПоказники обчислень:");
        System.out.println("Час: " + result_f.computationTimeNs + " нс");
        System.out.println("Додавань: " + result_f.additions);
        System.out.println("Множень: " + result_f.multiplications);

        // Графіки для частини 1
        SwingUtilities.invokeLater(() -> {
            showChart(k_vals, amplitudes, "Спектр амплітуд (N=" + N_PART1 + ")", true);
            showChart(k_vals, phases, "Спектр фаз (N=" + N_PART1 + ")", false);
        });


        // ЧАСТИНА 2
        System.out.println(" \nЧастина 2: Відтворення ");
        System.out.println("N = " + N_PART2 + "\n");

        // п.1: Генерація сигналу
        double[] signal_s = generateSignalFromStudentId(STUDENT_ID);
        System.out.println("Обчислення сигналу:");
        System.out.println("Nc = 96 + " + STUDENT_ID + " = " + (96 + STUDENT_ID));
        System.out.println("Двійковий код: " + Integer.toBinaryString(96 + STUDENT_ID));
        System.out.println("З 8-м бітом: 0" + Integer.toBinaryString(96 + STUDENT_ID));

        System.out.print("\nСигнал s(nT): [");
        for (int i = 0; i < signal_s.length; i++) {
            System.out.print((int)signal_s[i]);
            if (i < signal_s.length - 1) System.out.print(", ");
        }
        System.out.println("]\n");

        // п.2: Обчислення коефіцієнтів
        DftResult result_s = computeDft(signal_s, N_PART2);
        System.out.println("Коефіцієнти C_n:");
        for (int k = 0; k < N_PART2; k++) {
            double amp = result_s.coefficients[k].getAmplitude();
            double phase = result_s.coefficients[k].getPhase();
            System.out.printf("C_%d = %s, |C_%d| = %.3f, arg(C_%d) = %.3f\n",
                    k, result_s.coefficients[k], k, amp, k, phase);
        }

        // п.3: Аналітичний вираз
        System.out.println("\nАналітичний вираз s(t):");
        System.out.println("s(t) = (1/8) * сума[C_n * exp(j*2*pi*n*t/T)], n=0..7");

        // Графік сигналу
        double[] n_vals = new double[N_PART2];
        for (int i = 0; i < N_PART2; i++) n_vals[i] = i;

        SwingUtilities.invokeLater(() -> {
            showChart(n_vals, signal_s, "Дискретизований сигнал s(nT)", false);
        });



        System.out.println(" \nЧастина 3: ОДПФ \n");

        // п.1: Обчислення ОДПФ
        double[] restored = computeIdft(result_s.coefficients, N_PART2);

        System.out.println("Порівняння сигналів:");
        System.out.println("n | Початковий | Відновлений");
        System.out.println("--+-----------+------------");
        for (int i = 0; i < N_PART2; i++) {
            System.out.printf("%d | %.4f     | %.4f\n", i, signal_s[i], restored[i]);
        }

        // п.2: Аналітичні вирази для n=0 і n=1
        System.out.println("\nАналітичні вирази:");

        Complex sum0 = new Complex(0, 0);
        for (Complex c : result_s.coefficients) {
            sum0 = sum0.plus(c);
        }
        System.out.println("Для n=0:");
        System.out.println("s(0) = (1/8) * сума всіх C_k");
        System.out.println("s(0) = " + String.format("%.4f", sum0.real / N_PART2));

        System.out.println("\nДля n=1:");
        System.out.println("s(1) = (1/8) * сума[C_k * exp(j*2*pi*k/8)]");
        Complex sum1 = new Complex(0, 0);
        for (int k = 0; k < N_PART2; k++) {
            double angle = 2.0 * Math.PI * k / N_PART2;
            Complex W = new Complex(Math.cos(angle), Math.sin(angle));
            sum1 = sum1.plus(result_s.coefficients[k].times(W));
        }
        System.out.println("s(1) = " + String.format("%.4f", sum1.real / N_PART2));
    }
}