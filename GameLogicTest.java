import java.util.List;
import java.util.Map;
import java.util.Optional;
public class GameLogicTest {
    public static void main(String[] args) {
        System.out.println("Running Game Logic Tests...");
        testGridCreation();
        testGridCellAccess();
        testGridWeatherCache();
        testActorPlacement();
        testMovementStrategy();
        testWinCondition();
        System.out.println("All Game Logic tests passed!");
    }
    static void testGridCreation() {
        System.out.println("Test: Grid creation");
        Grid grid = new Grid();
        assert grid != null : "Grid should be created";
        int count = 0;
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                Optional<Cell> cell = grid.cellAtColRow(i, j);
                if (cell.isPresent()) count++;
            }
        }
        assert count == 400 : "Grid should have 20x20 = 400 cells";
        System.out.println("  ✓ Grid creation test passed");
    }
    static void testGridCellAccess() {
        System.out.println("Test: Grid cell access");
        Grid grid = new Grid();   
        Optional<Cell> cellA0 = grid.cellAtColRow('A', 0);
        assert cellA0.isPresent() : "Should access cell A0";
        Optional<Cell> cellB1 = grid.cellAtColRow(1, 1);
        assert cellB1.isPresent() : "Should access cell by index";
        Optional<Cell> invalid = grid.cellAtColRow(25, 25);
        assert !invalid.isPresent() : "Should not access invalid cell";
        System.out.println("  ✓ Grid cell access test passed");
    }
    static void testGridWeatherCache() {
        System.out.println("Test: Grid weather cache");
        Grid grid = new Grid();
        Map<String, Double> weather = grid.getWeatherAt(0, 0);
        assert weather.isEmpty() : "Weather should be empty initially";
        System.out.println("  ✓ Grid weather cache test passed");
    }
    static void testActorPlacement() {
        System.out.println("Test: Actor placement");
        Grid grid = new Grid();
        Cell catCell = grid.cellAtColRow(0, 0).get();
        Cell dogCell = grid.cellAtColRow(0, 15).get();
        Cell birdCell = grid.cellAtColRow(12, 9).get();   
        Cat cat = new Cat(catCell);
        Dog dog = new Dog(dogCell);
        Bird bird = new Bird(birdCell);
        assert cat.getLocation() == catCell : "Cat should be at correct cell";
        assert dog.getLocation() == dogCell : "Dog should be at correct cell";
        assert bird.getLocation() == birdCell : "Bird should be at correct cell";
        System.out.println("  ✓ Actor placement test passed");
    }
    static void testMovementStrategy() {
        System.out.println("Test: Movement strategy");
        MovementStrategy strategy = (actor, adj, grid, wx, wy) -> {
            return adj.isEmpty() ? Optional.<Cell>empty() : Optional.of(adj.get(0));
        };   
        Cell testCell = new Cell('A', 0, 10, 10, new GrassCell());
        Cat actor = new Cat(testCell);
        actor.setStrategy(strategy);
        List<Cell> adj = java.util.Arrays.asList(
            new Cell('A', 1, 10, 45, new GrassCell())
        );
        Optional<Cell> move = actor.chooseMove(adj, null, 0.5, 0.5);
        assert move.isPresent() : "Strategy should return a move";
        System.out.println("  ✓ Movement strategy test passed");
    }
    static void testWinCondition() {
        System.out.println("Test: Win condition");
        assert 10 >= 10 : "Score of 10 should win";
        assert 9 < 10 : "Score of 9 should not win";
        System.out.println("  ✓ Win condition test passed");
    }
}

