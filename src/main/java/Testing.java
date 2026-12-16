import java.io.*;

public class Testing {

        public static void main(String[] args) {

            TextParser.loadInstruction();

            try (PrintWriter out = new PrintWriter(new FileWriter("testResults.txt"))) {
            int tests=10;

            out.println("==========================================");
            out.println("WILD FIRE SIMULATION TEST");
            out.println("==========================================");
            out.println("spread=" + TextParser.spread + " burnTicks=" + TextParser.burnTicks + " seed=" + TextParser.seed + "\n");

            out.println("Grid scaling test with k=1\n");
            runBatch(50, 50, 1, tests, out);
            runBatch(100, 100, 1, tests,out);
            runBatch(200, 200, 1, tests, out);

            out.println("Ignition points test with 100x100 grid\n");
            runBatch(100, 100, 5, tests, out);
            runBatch(100, 100, 10, tests, out);
            runBatch(100, 100, 50, tests, out);

            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }

        }


        public static void runBatch(int n, int m,int k, int tests, PrintWriter out) {
            long sumTicks = 0;
            long sumTimeNs = 0;
            long sumBurned = 0;
            long sumForest = 0;

            for (int i = 0; i < tests; i++) {
                Simulation sim = new Simulation(n, m, k, TextParser.spread, TextParser.burnTicks, TextParser.seed + i);
                sim.generateForest();
                sim.ignite();

                long startTime = System.nanoTime();
                int ticks = sim.runSequential();
                sumTimeNs += System.nanoTime() - startTime;

                sumTicks += ticks;
                sumBurned += sim.countState(Simulation.BURNED);
                sumForest += sim.getForestSize();
            }
            double avgTicks = (double) sumTicks / tests;
            double avgTimeMs = sumTimeNs / 1_000_000.0 / tests;
            double avgBurned = (double) sumBurned / tests;
            double burnedPercent = 100.0 * sumBurned / sumForest;
            out.println("test parameters: " + "n="+n + " m="+ m +" k="+ k +" tests=" + tests);
            out.println("avg ticks: " + avgTicks);
            out.printf("avg absolute time: %.3f ms%n", avgTimeMs);
            out.printf("avg final burned size: %.1f tiles (%.1f%% of the forest)%n%n", avgBurned, burnedPercent);
        }
}
