package server_pdr.utils.time;

import java.time.Duration;
import java.time.Instant;

public class TimeUtils {
    public static long getWaitTimeFormatted(Instant now, Instant nextAttempt) {
        Duration duration = Duration.between(now, nextAttempt);

        if (duration.isNegative() || duration.isZero()) {
            return 0;
        }

        return duration.toSeconds();
    }
}