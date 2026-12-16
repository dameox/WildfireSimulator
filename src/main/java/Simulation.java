import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

// took everything from the  Grid, Tile, TileState and the algo so it can be multithreaded to avoid collisions and locking
// reworked some of the logic so its two states current and next and the Grid isnt 2d arr and its just an arr for preformance and easier thread work separation
public class Simulation {

    // tile states
    public static final int EMPTY = 0;
    public static final int TREE = 1;
    public static final int BURNING = 2;
    public static final int BURNED = 3;

    // settings
    public final int n; //rows
    public final int m;// columns
    public final int k;
    public final float spread;
    public final int burnTicks;
    public final long seed;

    // state
    private int[] cur;
    private int[] next;     // states for the next tick
    private int[] curBurn;
    private int[] nextBurn;
    private int tick = 0;
    private int forestSize = 0;

    // used to store all the probs for ignition from 1 neigh burning to 8
    private final double[] pIgnite = new double[9];

    public Simulation(int n, int m, int k, float spread, int burnTicks, long seed) {
        this.n = n;
        this.m = m;
        this.k = k;
        this.spread = spread;
        this.burnTicks = burnTicks;
        this.seed = seed;

        cur = new int[n * m];
        next = new int[n * m];
        curBurn = new int[n * m];
        nextBurn = new int[n * m];

        for (int b = 0; b <= 8; b++) {
            pIgnite[b] = 1 - Math.pow(1 - spread, b);
        }
    }

    private Random setupRandom;
    private ArrayList<Integer> forest;

    // random walk from a random tile until half of the grid(n*m) is full
    public void generateForest() {
        setupRandom = new Random(seed);
        forest = new ArrayList<>();

        int rPos = setupRandom.nextInt(n);
        int cPos = setupRandom.nextInt(m);
        cur[rPos * m + cPos] = TREE;
        forest.add(rPos * m + cPos);

        while (forest.size() < n * m * 0.5) {
            int walkDirection = setupRandom.nextInt(4);

            if (walkDirection == 0 && cPos > 0) {            // left
                cPos--;
            } else if (walkDirection == 1 && cPos < m - 1) { // right
                cPos++;
            } else if (walkDirection == 2 && rPos > 0) {     // up
                rPos--;
            } else if (walkDirection == 3 && rPos < n - 1) { // down
                rPos++;
            } else {
                continue; // tried to walk off the edge
            }

            int i = rPos * m + cPos;
            if (cur[i] != TREE) {
                cur[i] = TREE;
                forest.add(i);
            }
        }
        forestSize = forest.size();
    }

    // ignite random k files from the forest
    public int ignite() {
        Collections.shuffle(forest, setupRandom);
        int fires = Math.min(k, forest.size());
        for (int i = 0; i < fires; i++) {
            int k = forest.remove(forest.size() - 1);
            cur[k] = BURNING;
            curBurn[k] = 1;
        }
        forest = null; //in case i forget this is not needed anymore!
        return fires;
    }

    //fire spread algo
    public int step(int rowFrom, int rowTo, Random random) {
        int burning = 0;

        for (int r = rowFrom; r < rowTo; r++) {
            for (int c = 0; c < m; c++) {
                int i = r * m + c; //row * num_of_rows + position of col
                int s = cur[i];

                if (s == TREE) {
                    int b = burningNeighbours(r, c);
                    //set to burn nxt tick if prob is bigger then random val and if not tree
                    if (b > 0 && random.nextDouble() < pIgnite[b]) {
                        next[i] = BURNING;
                        nextBurn[i] = 1;
                        burning++;
                    } else {
                        next[i] = TREE;
                    }
                } else if (s == BURNING) {  // check burnTicks if burned
                    if (curBurn[i] >= burnTicks) {
                        next[i] = BURNED;
                    } else {
                        next[i] = BURNING;
                        nextBurn[i] = curBurn[i] + 1;
                        burning++;
                    }
                } else {
                    next[i] = s;
                }
            }
        }
        return burning;
    }

    // count the burning tiles of the 8 neighbors of (r, c)
    private int burningNeighbours(int r, int c) {
        int b = 0;
        for (int dr = -1; dr <= 1; dr++) {
            int rr = r + dr;
            if (rr < 0 || rr >= n) continue;
            for (int dc = -1; dc <= 1; dc++) {
                int cc = c + dc;
                if ((dr == 0 && dc == 0) || cc < 0 || cc >= m) continue;
                if (cur[rr * m + cc] == BURNING) b++;
            }
        }
        return b;
    }

    // just a swap of values of next and current
    public void swap() {
        int[] t = cur;
        cur = next;
        next = t;
        int[] tb = curBurn;
        curBurn = nextBurn;
        nextBurn = tb;
        tick++;
    }


    // one whole tick on one thread
    public int stepAll() {
        int burning = step(0, n, setupRandom);
        swap();
        return burning;
    }

    // runs the whole simulation on one thread]]
    public int runSequential() {
        int burning = countState(BURNING);
        while (burning > 0) {
            burning = stepAll();
        }
        return tick;
    }

    // helper for runSequential
    public int countState(int state) {
        int count = 0;
        for (int s : cur) {
            if (s == state) count++;
        }
        return count;
    }

    // for the renderer
    public int stateAt(int r, int c) {
        return cur[r * m + c];
    }

    //for testing
    public int getForestSize() {
        return forestSize;
    }

}
