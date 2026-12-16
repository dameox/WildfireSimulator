import java.io.*;

public class Testing {

        public static void main(String[] args) {

            TextParser.loadInstruction();

            try (PrintWriter out = new PrintWriter(new FileWriter("testResults.txt"))) {
            WalkAlgorithm algo = new WalkAlgorithm();
            int tests=10;

            out.println("==========================================");
            out.println("WILD FIRE SIMULATION TEST");
            out.println("==========================================");
            out.println("spread=" + TextParser.spread + " burnTicks=" + TextParser.burnTicks + " seed=" + TextParser.seed + "\n");

            out.println("Grid scaling test with k=1\n");
            runBatch(algo, 50, 50, 1, tests, out);
            runBatch(algo, 100, 100, 1, tests,out);
            runBatch(algo, 200, 200, 1, tests, out);

            out.println("Ignition points test with 100x100 grid\n");
            runBatch(algo, 100, 100, 5, tests, out);
            runBatch(algo, 100, 100, 10, tests, out);
            runBatch(algo, 100, 100, 50, tests, out);

            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }

        }

        // runs tests with the passed parameters a number of times (specified with the int tests parameter) and
        // writes the average ticks, average absolute time and average final burned size.
        public static void runBatch(WalkAlgorithm algo, int n, int m,int k, int tests, PrintWriter out) {
            long sumTicks = 0;
            long sumTimeNs = 0;
            long sumBurned = 0;
            long sumForest = 0;
            TextParser.n=n;
            TextParser.m=m;
            TextParser.k=k;

            for (int i = 0; i < tests; i++) {
                algo.generateForest();
                int forestSize = Grid.treePositions.size();
                algo.startIgnition();
                long startTime = System.nanoTime();
                int ticks =0;

                while(!Grid.burningPositions.isEmpty()) {
                    algo.spreadFire(n,m,TextParser.spread,TextParser.burnTicks);
                    ticks++;
                }
                sumTimeNs += System.nanoTime() - startTime;
                sumTicks += ticks;
                sumBurned += countBurned(n, m);
                sumForest += forestSize;
                algo.restartSimulation();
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

        // counts the tiles that burned down by the end of a simulation
        private static int countBurned(int n, int m) {
            int burned = 0;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < m; j++) {
                    if (Grid.grid[i][j].tileState == TileState.BURNED) {
                        burned++;
                    }
                }
            }
            return burned;
        }
}
