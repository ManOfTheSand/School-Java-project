import java.util.*;

/**
 * LootDropSimulator – Touchstone 4 Final Project
 * Author: Austin Holroyd
 * Date: September 5, 2025
 *
 * Purpose:
 *   Console program to help users understand rare-item drop odds.
 *   - Accepts drop rate p (0 < p ≤ 1), number of attempts n, and simulation runs R.
 *   - Computes analytic probability of obtaining at least one item in n attempts.
 *   - Runs Monte Carlo simulations to estimate results.
 *   - Displays summary statistics and a small text histogram.
 *
 * How to Use:
 *   Compile and run, then follow the on-screen menu prompts.
 */
public class LootDropSimulator {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Random rng = new Random();

    public static void main(String[] args) {
        System.out.println("=== Loot Drop Simulator & Probability Helper ===");

        while (true) {
            System.out.println();
            System.out.println("Menu:");
            System.out.println("  1) Single item");
            System.out.println("  2) Multi-item (1–3 items)");
            System.out.println("  0) Exit");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                runSingleItemMode();
            } else if (choice.equals("2")) {
                runMultiItemMode();
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice. Please select 0, 1, or 2.");
            }
        }
    }

    // ----- Menu Modes -----

    private static void runSingleItemMode() {
        double p = readProbability("Enter drop rate p as a decimal (0 < p ≤ 1). Example: 0.02 for 2%: ");
        int n = readIntMin("Enter number of attempts (n ≥ 1): ", 1);
        int runs = readIntMin("Enter number of simulation runs (R ≥ 1): ", 1);

        double analytic = computeAnalyticAtLeastOne(p, n);
        int[] counts = runSimulations(p, n, runs);
        Stats stats = summarize(counts);

        System.out.println();
        System.out.printf("Analytic P(≥1) after %,d attempts at p=%.5f: %.4f%%%n", n, p, analytic * 100);
        printStats(stats);
        printHistogram(stats.freqMap);
    }

    private static void runMultiItemMode() {
        int k = Math.min(3, readIntMin("How many items (1–3)? ", 1));
        double[] ps = new double[k];
        for (int i = 0; i < k; i++) {
            ps[i] = readProbability("Enter drop rate p" + (i + 1) + " as a decimal (0 < p ≤ 1): ");
        }
        int n = readIntMin("Enter number of attempts (n ≥ 1): ", 1);
        int runs = readIntMin("Enter number of simulation runs (R ≥ 1): ", 1);

        System.out.println();
        for (int i = 0; i < k; i++) {
            double analytic = computeAnalyticAtLeastOne(ps[i], n);
            int[] counts = runSimulations(ps[i], n, runs);
            Stats stats = summarize(counts);

            System.out.printf("-- Item %d (p=%.5f) --%n", i + 1, ps[i]);
            System.out.printf("Analytic P(≥1) after %,d attempts: %.4f%%%n", n, analytic * 100);
            printStats(stats);
            printHistogram(stats.freqMap);
            System.out.println();
        }
    }

    // ----- Input Helpers -----

    private static double readProbability(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double p = Double.parseDouble(line);
                if (p > 0.0 && p <= 1.0) {
                    return p;
                } else {
                    System.out.println("Invalid: p must be > 0 and ≤ 1 (decimal form). Try again.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid: please enter a decimal number. Try again.");
            }
        }
    }

    private static int readIntMin(String prompt, int min) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min) {
                    return val;
                } else {
                    System.out.println("Invalid: value must be ≥ " + min + ". Try again.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid: please enter a whole number. Try again.");
            }
        }
    }

    // ----- Core Logic -----

    private static double computeAnalyticAtLeastOne(double p, int n) {
        return 1.0 - Math.pow(1.0 - p, n);
    }

    private static int[] runSimulations(double p, int n, int runs) {
        int[] counts = new int[runs];
        for (int i = 0; i < runs; i++) {
            int c = 0;
            for (int t = 0; t < n; t++) {
                if (rng.nextDouble() < p) {
                    c++;
                }
            }
            counts[i] = c;
        }
        return counts;
    }

    private static Stats summarize(int[] counts) {
        int runs = counts.length;
        int success = 0;
        int sum = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        Map<String, Integer> freq = new LinkedHashMap<>();
        freq.put("0", 0);
        freq.put("1", 0);
        freq.put("2", 0);
        freq.put("3+", 0);

        for (int c : counts) {
            if (c >= 1) success++;
            sum += c;
            min = Math.min(min, c);
            max = Math.max(max, c);

            if (c == 0) freq.put("0", freq.get("0") + 1);
            else if (c == 1) freq.put("1", freq.get("1") + 1);
            else if (c == 2) freq.put("2", freq.get("2") + 1);
            else freq.put("3+", freq.get("3+") + 1);
        }

        double successRate = (double) success / runs;
        double avg = (double) sum / runs;
        return new Stats(successRate, avg, min, max, freq);
    }

    private static void printStats(Stats s) {
        System.out.printf("Success rate (≥1): %.4f%%%n", s.successRate * 100);
        System.out.printf("Average items obtained: %.4f%n", s.avg);
        System.out.printf("Min obtained: %d, Max obtained: %d%n", s.min, s.max);
    }

    private static void printHistogram(Map<String, Integer> freq) {
        System.out.println("Histogram (counts across runs):");
        int maxFreq = 0;
        for (int v : freq.values()) maxFreq = Math.max(maxFreq, v);

        int maxWidth = 50;
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            String bucket = e.getKey();
            int count = e.getValue();
            int barLen = (maxFreq == 0) ? 0 : (int)Math.round((count * 1.0 / maxFreq) * maxWidth);
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < barLen; i++) bar.append('#');
            System.out.printf("  %3s | %-50s (%d)%n", bucket, bar.toString(), count);
        }
    }

    private static class Stats {
        final double successRate;
        final double avg;
        final int min;
        final int max;
        final Map<String, Integer> freqMap;

        Stats(double successRate, double avg, int min, int max, Map<String, Integer> freqMap) {
            this.successRate = successRate;
            this.avg = avg;
            this.min = min;
            this.max = max;
            this.freqMap = freqMap;
        }
    }
}