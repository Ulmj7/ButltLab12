package mn.csm311.lab12.task4;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * ДААЛГАВАР 4: Exponential backoff + jitter-тэй retry хэрэгжүүлэгч.
 *
 *  - Эхний оролдлого: шууд op.get().
 *  - Алдаа гарвал: baseDelayMs * 2^(attempt-1) + random[0..baseDelayMs] ms
 *    хүлээгээд дахин оролдоно (jitter — thundering herd-ээс сэргийлдэг).
 *  - maxAttempts хүртэл давтана. Сүүлчийн оролдлогын дараа УНТАХГҮЙ.
 *  - NonRetryableException гарвал шууд дамжуулна — дахин оролдохгүй.
 *  - Бүх оролдлого бүтэлгүйтвэл хамгийн сүүлийн RuntimeException-ыг шиднэ.
 */
public class RetryExecutor {

    private final int maxAttempts;
    private final long baseDelayMs;
    private final Sleeper sleeper;

    /**
     * Sleeper нь Thread.sleep-ыг шууд дуудахын оронд тест боломжтой болгосон.
     */
    public interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    public static class RealSleeper implements Sleeper {
        @Override
        public void sleep(long millis) throws InterruptedException {
            Thread.sleep(millis);
        }
    }

    public RetryExecutor(int maxAttempts, long baseDelayMs) {
        this(maxAttempts, baseDelayMs, new RealSleeper());
    }

    public RetryExecutor(int maxAttempts, long baseDelayMs, Sleeper sleeper) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be >= 1");
        }
        if (baseDelayMs < 0) {
            throw new IllegalArgumentException("baseDelayMs must be >= 0");
        }
        this.maxAttempts = maxAttempts;
        this.baseDelayMs = baseDelayMs;
        this.sleeper = sleeper;
    }

    /**
     * op-ыг retry логиктайгаар ажиллуулна.
     */
    public <T> T execute(Supplier<T> op) {
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return op.get();
            } catch (NonRetryableException e) {
                throw e;
            } catch (RuntimeException e) {
                lastError = e;
                if (attempt == maxAttempts) {
                    break;
                }
                long backoff = (long) (baseDelayMs * Math.pow(2, attempt - 1));
                long jitter = baseDelayMs == 0
                        ? 0
                        : ThreadLocalRandom.current().nextLong(baseDelayMs + 1);
                try {
                    sleeper.sleep(backoff + jitter);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("retry interrupted", ie);
                }
            }
        }
        throw lastError;
    }
}
