package trip_planer.util;

public final class DateTimeUtils {
    public static final Integer SECONDS_PER_DAY = 24*60*60;

    public static Double secondsPerDayFactor(){
        return 1.0 / SECONDS_PER_DAY;
    }
}
