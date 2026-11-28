package streamtool;

public class AutoUpdate {

    boolean isRunning;
    RuntimeData run;

    public AutoUpdate(RuntimeData run) {
        this.run = run;
        isRunning = false;
    }

    void start() {
        new Thread() {
            public void run() {
                isRunning = true;
                while(isRunning) {

                    if (!run.spectating) {
                        run.commandManager.execute(run.commandParser.getCommand("update nomsg"));
                    }

                    try {
                        sleep(run.updateInterval);
                    } catch (InterruptedException e) {}

                    if (!run.timer.isRunning) isRunning = false;

                    // end AutoUpdate 5 seconds before the timer is out
                    if (run.timer.time + 5 > run.timer.duration) isRunning = false;
                }
            }      
        }.start();
    }

    void stop() {
        isRunning = false;
    }
    
}
