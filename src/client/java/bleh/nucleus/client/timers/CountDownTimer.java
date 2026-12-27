package bleh.nucleus.client.timers;

import java.time.Duration;

public class CountDownTimer {
    private final long durationNanos;
    private long startNanos;
    private long elapsedNanos;
    private boolean running;

    public CountDownTimer(Duration duration) {
        this.durationNanos = Math.max(0L, duration.toNanos());
    }

    public void start() {
        if (!running && !isFinished()) {
            startNanos = System.nanoTime();
            running = true;
        }
    }

    public void stop() {
        if (running) {
            elapsedNanos = Math.min(durationNanos, elapsedNanos + (System.nanoTime() - startNanos));
            running = false;
        }
    }

    public void reset() {
        elapsedNanos = 0L;
        running = false;
    }

    public Duration remaining() {
        long elapsed = elapsedNanos;
        if (running) {
            elapsed += System.nanoTime() - startNanos;
        }
        long left = Math.max(0L, durationNanos - elapsed);
        if (left == 0L && running) {
            elapsedNanos = durationNanos;
            running = false;
        }
        return Duration.ofNanos(left);
    }

    public boolean isFinished() {
        return remaining().isZero();
    }

    public String formatted() {
        Duration d = remaining();
        long hours = d.toHours();
        int minutes = d.toMinutesPart();
        int seconds = d.toSecondsPart();
        int millis = d.toMillisPart();
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis);
    }
}
