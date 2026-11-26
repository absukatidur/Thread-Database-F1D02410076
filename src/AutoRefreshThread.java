import javax.swing.SwingUtilities;

public class AutoRefreshThread implements Runnable {
    private final Runnable taskUpdateUI;
    private volatile boolean running = true;
    private final int intervalMillis;

    public AutoRefreshThread(Runnable taskUpdateUI, int intervalMillis) {
        this.taskUpdateUI = taskUpdateUI;
        this.intervalMillis = intervalMillis;
    }

    public void stopThread() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMillis);
                // Pembaruan komponen Swing wajib dilakukan di Event Dispatch Thread (EDT)
                SwingUtilities.invokeLater(taskUpdateUI);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
