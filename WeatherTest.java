public class WeatherTest {
    
    public static void main(String[] args) {
        System.out.println("Running Weather Tests...");
        testWeatherRecordCreation();
        testWeatherRecordIsRecent();
        testWeatherRecordValues();
        testWeatherEventManager();
        testWeatherDecorators();
        System.out.println("All Weather tests passed!");
    }
    static void testWeatherRecordCreation() {
        System.out.println("Test: WeatherRecord creation");
        long timestamp = System.currentTimeMillis() / 1000;
        WeatherRecord record = new WeatherRecord(timestamp, "rain", 0, 0, 0.75);
        assert record != null : "Record should be created";
        assert record.attribute.equals("rain") : "Attribute should be set";
        assert record.value == 0.75 : "Value should be set";
        System.out.println("  ✓ WeatherRecord creation test passed");
    }
    static void testWeatherRecordIsRecent() {
        System.out.println("Test: WeatherRecord isRecent");
        long timestamp = System.currentTimeMillis() / 1000;
        WeatherRecord record = new WeatherRecord(timestamp, "rain", 0, 0, 0.5);
        assert record.isRecent() : "Recent record should be considered recent";
        
        WeatherRecord oldRecord = new WeatherRecord(timestamp - 400, "rain", 0, 0, 0.5);
        assert !oldRecord.isRecent() : "Old record should not be recent";
        System.out.println("  ✓ WeatherRecord isRecent test passed");
    }
    static void testWeatherRecordValues() {
        System.out.println("Test: WeatherRecord getValue and getAttribute");
        WeatherRecord record = new WeatherRecord(System.currentTimeMillis() / 1000, "temp", 10, 20, 0.85);
        assert record.getValue() == 0.85 : "getValue should return correct value";
        assert record.getAttribute().equals("temp") : "getAttribute should return correct attribute";
        System.out.println("  ✓ WeatherRecord values test passed");
    }
    static void testWeatherEventManager() {
        System.out.println("Test: WeatherEventManager");
        WeatherEventManager manager = new WeatherEventManager();
        assert !manager.isStormActive() : "No storm initially";
        
        manager.updateStorm(true);
        assert manager.isStormActive() : "Storm should be active";
        
        manager.updateStorm(false);
        assert !manager.isStormActive() : "Storm should be inactive";
        System.out.println("  ✓ WeatherEventManager test passed");
    }
    static void testWeatherDecorators() {
        System.out.println("Test: Weather decorators");
        Cell baseCell = new Cell('A', 0, 10, 10, new WaterCell());
        
        FloodDecorator flood = new FloodDecorator(baseCell);
        assert flood.getMovementCost(0.6) > baseCell.getMovementCost(0.6) : 
            "Flood should increase cost";
        
        HeatWaveDecorator heat = new HeatWaveDecorator(baseCell);
        assert heat.getMovementCost(0.8) < baseCell.getMovementCost(0.8) : 
            "Heat should decrease cost";
        
        ChillDecorator chill = new ChillDecorator(baseCell);
        assert chill.getMovementCost(0.3) > baseCell.getMovementCost(0.3) : 
            "Chill should increase cost";
        
        System.out.println("  ✓ Weather decorators test passed");
    }
}

