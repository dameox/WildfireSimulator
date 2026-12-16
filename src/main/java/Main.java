import javax.swing.Timer;

public class Main {
    static int timeCount = 0;
    static Simulation sim;
    static int run = 0; // how many simulations were started, so every restart gets a new forest

    public static void main(String[] args) {
        TextParser.loadInstruction();
        VisualRenderer vr = new VisualRenderer();

        sim = newSimulation();
        vr.updateRender(sim);

        Timer timer = new Timer(100, null);

        timer.addActionListener(e -> {
            if(timeCount==0){
                timeCount++;
                sim.ignite();
                vr.updateRender(sim);
            } else {
                int burning = sim.stepAll();
                vr.updateRender(sim);
                if (burning == 0) {
                    timeCount=0;
                    timer.stop();
                    vr.showFinishBox();
                    sim = newSimulation();
                    vr.updateRender(sim);
                }
            }
        });
        vr.startTimer(timer);
    }

    // create a new simulation with all the params
    static Simulation newSimulation() {
        Simulation s = new Simulation(TextParser.n, TextParser.m, TextParser.k,
                TextParser.spread, TextParser.burnTicks, TextParser.seed + run);
        run++;
        s.generateForest();
        return s;
    }
}
