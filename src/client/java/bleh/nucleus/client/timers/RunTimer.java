package bleh.nucleus.client.timers;

import java.time.Duration;

public class RunTimer {
    private long startNanos;
    private long accumulatedNanos;
    private boolean running;

    public void start() {
        if (!running) {
            startNanos = System.nanoTime();
            running = true;
        }
    }

    public void stop() {
        if (running) {
            accumulatedNanos += System.nanoTime() - startNanos;
            running = false;
        }
    }

    public void reset() {
        accumulatedNanos = 0;
        running = false;
    }

    public Duration elapsed() {
        long total = accumulatedNanos;
        if (running) {
            total += System.nanoTime() - startNanos;
        }
        return Duration.ofNanos(total);
    }

    public long milis(){
        Duration d = elapsed();
        return elapsed().toMillis();
    }

    public String formatted() {
        Duration d = elapsed();
        int minutes = d.toMinutesPart();
        int seconds = d.toSecondsPart();
        int millis = d.toMillisPart();
        return String.format("%02d:%02d.%03d",minutes, seconds, millis);
    }

    public boolean isRunning(){
        return this.running;
    }
}
