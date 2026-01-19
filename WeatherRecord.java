/**
 * WeatherRecord – the POJO that the server returns.
 * The automated test (WeatherTest.java) expects the two getters
 * getValue() and getAttribute().
 */
public class WeatherRecord {

    public final long   timestamp;
    public final String attribute;   // rain, windx, windy, temp
    public final int    x;
    public final int    y;
    public final double value;

    /** Constructor – matches the 5-column line from the weather server */
    public WeatherRecord(long timestamp, String attribute,
                         int x, int y, double value) {
        this.timestamp = timestamp;
        this.attribute = attribute;
        this.x = x;
        this.y = y;
        this.value = value;
    }

    /** Helper used by the stream – keep only records < 60 s old */
    public boolean isRecent() {
        return System.currentTimeMillis() / 1000L - timestamp < 60;
    }

    /* ==================== REQUIRED BY WeatherTest.java ==================== */
    public double getValue() {
        return value;
    }

    public String getAttribute() {
        return attribute;
    }
    /* ==================================================================== */
}