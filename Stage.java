import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
public class Stage {
    Grid grid;
    List<Actor> actors;
    ItemManager<FoodItem> foodManager;
    private final Random random = new Random();
    private Actor selectedActor;
    private WeatherManager weatherManager;
    private MovementCostStrategy movementCostStrategy;
    private boolean isStorm = false;
    private ScheduledExecutorService dogMoveScheduler;
    private int playerScore = 0;  
    private int computerScore = 0; 
    private long gameStartTime;
    private static final long GAME_DURATION = 60; 
    private boolean gameOver = false;
    public Stage() {
        grid = new Grid();
        actors = new ArrayList<>();
        actors.add(new Cat(grid.cellAtColRow(0, 0).get()));
        actors.add(new Dog(grid.cellAtColRow(0, 15).get()));
        actors.add(new Bird(grid.cellAtColRow(12, 9).get()));
        foodManager = new ItemManager<>();
        addRandomFoodItems(15); 
        gameStartTime = System.currentTimeMillis();
        weatherManager = new WeatherManager();
        movementCostStrategy = (cell, rain, temp) -> {
            double cost = 1.0;
            if (cell.getCellType().getName().equals("Water") && rain > 0.5) {
                cost *= 3.0;
            } else if (rain > 0.5) {
                cost *= 2.0;
            }
            if (temp > 0.7) cost *= 0.5;   
            else if (temp < 0.3) cost *= 1.5;
            return cost;
        };
        weatherManager.addObserver((rain, temp, windX, windY, storm) -> {
            this.isStorm = storm;
        });
        dogMoveScheduler = Executors.newScheduledThreadPool(1);
        dogMoveScheduler.scheduleAtFixedRate(this::moveDogToNearestBone, 1, 1, TimeUnit.SECONDS);
    }
    private void addRandomFoodItems(int count) {
        for (int i = 0; i < count; i++) {
            Optional<Cell> rc = grid.cellAtColRow(random.nextInt(20), random.nextInt(20));
            if (rc.isPresent()) {
                Cell c = rc.get();
                int x = c.x + 5 + random.nextInt(Cell.size - 15);
                int y = c.y + 5 + random.nextInt(Cell.size - 15);
                switch (random.nextInt(3)) {
                    case 0 -> foodManager.addItem(new Bone(x, y));
                    case 1 -> foodManager.addItem(new Fish(x, y));
                    case 2 -> foodManager.addItem(new Seed(x, y));
                }
            }
        }
    }
    private long getRemainingTime() {
        long elapsed = (System.currentTimeMillis() - gameStartTime) / 1000;
        return Math.max(0, GAME_DURATION - elapsed);
    }
    private void checkGameOver() {
        if (getRemainingTime() <= 0 && !gameOver) {
            gameOver = true;
            System.out.println("GAME OVER!");
            System.out.println("Final Score - Player: " + playerScore + " | Computer: " + computerScore);
            if (playerScore > computerScore) {
                System.out.println("PLAYER WINS! 🎉");
            } else if (computerScore > playerScore) {
                System.out.println("COMPUTER WINS!");
            } else {
                System.out.println("IT'S A TIE!");
            }
        }
    }
    private void restartGame() {
        playerScore = 0;
        computerScore = 0;
        gameOver = false;
        gameStartTime = System.currentTimeMillis();
        actors.clear();
        actors.add(new Cat(grid.cellAtColRow(0, 0).get()));
        actors.add(new Dog(grid.cellAtColRow(0, 15).get()));
        actors.add(new Bird(grid.cellAtColRow(12, 9).get()));
        foodManager.items.clear();
        addRandomFoodItems(15);
        selectedActor = null;
        System.out.println("Game restarted!");
    }
    private void moveDogToNearestBone() {
        if (gameOver) return;
        Actor dog = actors.stream()
                .filter(a -> a.getActorType().equals("Dog"))
                .findFirst()
                .orElse(null);
        if (dog == null) return;
        List<Bone> bones = new ArrayList<>();
        for (int i = 0; i < foodManager.getItemCount(); i++) {
            FoodItem item = foodManager.items.get(i);
            if (item instanceof Bone) {
                bones.add((Bone) item);
            }
        }
        if (bones.isEmpty()) return;
        Cell dogCell = dog.getLocation();
        Bone targetBone = null;
        double bestScore = Double.MAX_VALUE;
        for (Bone bone : bones) {
            Optional<Cell> boneCell = grid.cellAtPoint(new Point(bone.x, bone.y));
            if (boneCell.isEmpty()) continue;
            Cell boneCellActual = boneCell.get();
            Actor actorOnBoneCell = getActorAt(boneCellActual);
            double distance = Math.sqrt(
                Math.pow(bone.x - dogCell.x, 2) + 
                Math.pow(bone.y - dogCell.y, 2)
            );
            double score = distance;
            if (actorOnBoneCell != null && actorOnBoneCell != dog) {
                score += 1000; 
            }
            if (score < bestScore) {
                bestScore = score;
                targetBone = bone;
            }
        }
        if (targetBone == null) return;
        List<Cell> adjacent = getAdjacentCells(dogCell);
        Cell bestMove = null;
        double bestMoveScore = Double.MAX_VALUE;
        for (Cell adj : adjacent) {
            Actor actorAtCell = getActorAt(adj);
            if (actorAtCell == null) {
                double distanceToTarget = Math.sqrt(
                    Math.pow(targetBone.x - adj.x, 2) + 
                    Math.pow(targetBone.y - adj.y, 2)
                );
                double currentDistanceToTarget = Math.sqrt(
                    Math.pow(targetBone.x - dogCell.x, 2) + 
                    Math.pow(targetBone.y - dogCell.y, 2)
                );
                double improvement = currentDistanceToTarget - distanceToTarget;
                double score = -improvement * 100;
                score += random.nextDouble() * 5;
                Point checkPoint = new Point(adj.x + Cell.size/2, adj.y + Cell.size/2);
                List<FoodItem> itemsAtCell = foodManager.getItemsAt(checkPoint);
                for (FoodItem item : itemsAtCell) {
                    if (item instanceof Bone) {
                        score -= 500; 
                        break;
                    }
                }
                if (score < bestMoveScore) {
                    bestMoveScore = score;
                    bestMove = adj;
                }
            }
        }
        if (bestMove == null) {
            for (Cell adj : adjacent) {
                if (getActorAt(adj) == null) {
                    bestMove = adj;
                    break;
                }
            }
        }
        if (bestMove != null) {
            dog.moveTo(bestMove);
            checkAndEatFood(dog, bestMove);
        }
    }
    private void checkAndEatFood(Actor actor, Cell cell) {
        List<FoodItem> itemsToRemove = new ArrayList<>();
        for (int i = 0; i < foodManager.getItemCount(); i++) {
            FoodItem item = foodManager.items.get(i);
            boolean inCell = item.x >= cell.x && item.x < cell.x + Cell.size &&
                            item.y >= cell.y && item.y < cell.y + Cell.size;
            if (inCell && item.canBeEatenBy(actor.getActorType())) {
                itemsToRemove.add(item);
            }
        }
        if (!itemsToRemove.isEmpty()) {
            FoodItem item = itemsToRemove.get(0);
            foodManager.removeItem(item);
            if (actor.getActorType().equals("Dog")) {
                computerScore++;
                System.out.println("Dog ate a " + item.getName() + "! Computer score: " + computerScore);
            } else {
                playerScore++;
                System.out.println(actor.getActorType() + " ate a " + item.getName() + "! Player score: " + playerScore);
            }
            addRandomFoodItems(3);
        }
    }
    public void handleMouseClick(Point p) {
        if (gameOver) {
            if (p.x >= 730 && p.x <= 950 && p.y >= 220 && p.y <= 260) {
                restartGame();
                return;
            }
            return; 
        }
        Optional<Cell> clicked = grid.cellAtPoint(p);
        if (clicked.isEmpty()) return;
        Cell cell = clicked.get();
        if (selectedActor == null) {
            actors.stream()
                  .filter(a -> a.getLocation() == cell)
                  .filter(a -> !a.getActorType().equals("Dog")) 
                  .findFirst()
                  .ifPresent(a -> selectedActor = a);
        } else {
            List<Cell> adj = getAdjacentCells(selectedActor.getLocation());
            if (adj.contains(cell) && getActorAt(cell) == null) {
                selectedActor.moveTo(cell);
                checkAndEatFood(selectedActor, cell);
                selectedActor = null;
            } else {
                selectedActor = null; 
            }
        }
    }
    private List<Cell> getAdjacentCells(Cell cell) {
        List<Cell> adj = new ArrayList<>();
        int c = cell.col - 'A';
        int r = cell.row;
        int[][] d = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : d) {
            grid.cellAtColRow(c + dir[0], r + dir[1]).ifPresent(adj::add);
        }
        return adj;
    }
    private Actor getActorAt(Cell cell) {
        return actors.stream()
                     .filter(a -> a.getLocation() == cell)
                     .findFirst()
                     .orElse(null);
    }
    public void paint(Graphics g, Point mouseLoc) {
        checkGameOver();
        grid.paint(g, mouseLoc);
        foodManager.paintAll(g);
        if (isStorm) {
            g.setColor(new Color(0, 0, 0, 130));
            for (Actor a : actors) {
                Cell loc = a.getLocation();
                g.fillRect(loc.x, loc.y, Cell.size, Cell.size);
            }
        }
        actors.forEach(a -> a.paint(g));
        g.setColor(new Color(240, 240, 240));
        g.fillRect(720, 10, 290, 760);
        g.setColor(Color.BLACK);
        g.drawRect(720, 10, 290, 760);
        long timeLeft = getRemainingTime();
        g.setFont(g.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        if (timeLeft <= 10) {
            g.setColor(Color.RED);
        } else {
            g.setColor(new Color(0, 0, 150));
        }
        g.drawString("TIME: " + timeLeft + "s", 730, 30);
        g.setFont(g.getFont().deriveFont(16f).deriveFont(java.awt.Font.BOLD));
        g.setColor(new Color(0, 100, 0));
        g.drawString("PLAYER: " + playerScore, 730, 55);
        g.setColor(new Color(200, 0, 0));
        g.drawString("COMPUTER: " + computerScore, 730, 75);
        g.setFont(g.getFont().deriveFont(12f).deriveFont(java.awt.Font.PLAIN));
        if (gameOver) {
            g.setFont(g.getFont().deriveFont(16f).deriveFont(java.awt.Font.BOLD));
            if (playerScore > computerScore) {
                g.setColor(new Color(0, 150, 0));
                g.drawString("YOU WIN! 🎉", 730, 95);
            } else if (computerScore > playerScore) {
                g.setColor(new Color(200, 0, 0));
                g.drawString("COMPUTER WINS!", 730, 95);
            } else {
                g.setColor(new Color(100, 100, 100));
                g.drawString("TIE GAME!", 730, 95);
            }
        } else {
            if (playerScore > computerScore) {
                g.setColor(new Color(0, 150, 0));
                g.drawString("You're winning! 🎉", 730, 95);
            } else if (computerScore > playerScore) {
                g.setColor(new Color(200, 0, 0));
                g.drawString("Computer is winning!", 730, 95);
            } else {
                g.setColor(Color.BLACK);
                g.drawString("Tied game!", 730, 95);
            }
        }
        g.setColor(Color.BLACK);
        g.drawLine(730, 105, 1000, 105);
        Optional<Cell> under = grid.cellAtPoint(mouseLoc);
        if (under.isPresent() && !gameOver) {
            Cell cell = under.get();
            g.setColor(Color.BLACK);
            g.setFont(g.getFont().deriveFont(14f));
            g.drawString("Cell Information", 730, 125);
            g.setFont(g.getFont().deriveFont(12f));
            g.drawString("Location: " + cell.col + cell.row, 730, 145);
            g.drawString("Type: " + cell.getCellType().getName(), 730, 165);
            double rain = weatherManager.get("rain");
            double temp = weatherManager.get("temp");
            double cost = movementCostStrategy.calculateCost(cell, rain, temp);
            g.drawString("Move Cost: " + String.format("%.1f", cost), 730, 185);
            if (isStorm) {
                g.setColor(Color.RED);
                g.drawString("STORM ACTIVE!", 730, 205);
                g.setColor(Color.BLACK);
            }
            List<FoodItem> items = foodManager.getItemsAt(mouseLoc);
            if (!items.isEmpty()) {
                g.drawString("Items: " + items.size(), 730, 225);
                for (int i = 0; i < Math.min(items.size(), 3); i++) {
                    g.drawString("• " + items.get(i).getName(), 740, 245 + i * 15);
                }
            } else {
                g.drawString("No items here", 730, 225);
            }
        } else if (gameOver) {
            g.setColor(Color.BLACK);
            g.setFont(g.getFont().deriveFont(16f).deriveFont(java.awt.Font.BOLD));
            g.drawString("GAME OVER!", 730, 130);
            g.setFont(g.getFont().deriveFont(14f));
            g.drawString("Final Scores:", 730, 155);
            g.drawString("Player: " + playerScore, 730, 175);
            g.drawString("Computer: " + computerScore, 730, 195);
            g.setColor(new Color(0, 150, 0));
            g.fillRect(730, 220, 220, 40);
            g.setColor(Color.WHITE);
            g.setFont(g.getFont().deriveFont(16f).deriveFont(java.awt.Font.BOLD));
            g.drawString("CLICK TO RESTART", 745, 245);
            g.setColor(Color.BLACK);
            g.drawRect(730, 220, 220, 40);
        } else {
            g.setColor(Color.BLACK);
            g.setFont(g.getFont().deriveFont(14f));
            g.drawString("Instructions", 730, 125);
            g.setFont(g.getFont().deriveFont(12f));
            g.drawString("Click Cat/Bird to select", 730, 145);
            g.drawString("Click adjacent cell to move", 730, 165);
            g.drawString("Dog moves automatically!", 730, 185);
            g.setFont(g.getFont().deriveFont(11f));
            g.drawString("Eat food to score points!", 730, 205);
            g.drawString("Highest score when timer", 730, 220);
            g.drawString("runs out wins!", 730, 235);
        }
        g.setFont(g.getFont().deriveFont(14f));
        g.drawString("Weather", 730, 305);
        g.setFont(g.getFont().deriveFont(12f));
        double rain = weatherManager.get("rain");
        double temp = weatherManager.get("temp");
        double windX = weatherManager.get("windx");
        double windY = weatherManager.get("windy");
        g.drawString("Rain : " + String.format("%.2f", rain), 730, 325);
        g.drawString("Temp : " + String.format("%.2f", temp), 730, 345);
        g.drawString("WindX: " + String.format("%.2f", windX), 730, 365);
        g.drawString("WindY: " + String.format("%.2f", windY), 730, 385);
        g.setFont(g.getFont().deriveFont(14f));
        g.drawString("Active Weather Effects:", 730, 415);
        g.setFont(g.getFont().deriveFont(11f));
        int effectY = 435;
        if (rain > 0.5) {
            g.setColor(new Color(0, 100, 200));
            g.drawString("⚠ FLOODING - Movement x2-3", 730, effectY);
            g.setColor(Color.BLACK);
            effectY += 20;
        }
        if (temp > 0.7) {
            g.setColor(new Color(255, 100, 0));
            g.drawString("☀ HEAT WAVE - Movement x0.5", 730, effectY);
            g.setColor(Color.BLACK);
            effectY += 20;
        }
        if (temp < 0.3) {
            g.setColor(new Color(100, 150, 255));
            g.drawString("❄ COLD - Movement x1.5", 730, effectY);
            g.setColor(Color.BLACK);
            effectY += 20;
        }
        if (isStorm) {
            g.setColor(Color.RED);
            g.drawString("⚡ STORM - Reduced visibility", 730, effectY);
            g.setColor(Color.BLACK);
            effectY += 20;
        }
        if (rain <= 0.5 && temp >= 0.3 && temp <= 0.7 && !isStorm) {
            g.setColor(new Color(0, 150, 0));
            g.drawString("✓ Normal weather conditions", 730, effectY);
            g.setColor(Color.BLACK);
        }
        if (selectedActor != null && !gameOver) {
            g.setFont(g.getFont().deriveFont(13f).deriveFont(java.awt.Font.BOLD));
            g.setColor(new Color(0, 100, 200));
            g.drawString("Selected Actor", 730, 525);
            g.setFont(g.getFont().deriveFont(11f).deriveFont(java.awt.Font.PLAIN));
            g.drawString("→ " + selectedActor.getActorType(), 730, 543);
            g.setColor(Color.BLACK);
        }
        g.setFont(g.getFont().deriveFont(13f));
        g.drawString("Statistics", 730, 570);
        g.setFont(g.getFont().deriveFont(11f));
        g.drawString("Total Items: " + foodManager.getItemCount(), 730, 588);
        int boneCount = 0, fishCount = 0, seedCount = 0;
        for (int i = 0; i < foodManager.getItemCount(); i++) {
            FoodItem item = foodManager.items.get(i);
            if (item instanceof Bone) boneCount++;
            else if (item instanceof Fish) fishCount++;
            else if (item instanceof Seed) seedCount++;
        }
        g.drawString("Bones: " + boneCount + " (Dog)", 730, 606);
        g.drawString("Fish : " + fishCount + " (Cat)", 730, 624);
        g.drawString("Seeds: " + seedCount + " (Bird)", 730, 642);
        g.setFont(g.getFont().deriveFont(13f));
        g.drawString("Legend", 730, 670);
        g.setFont(g.getFont().deriveFont(10f));
        g.drawString("Grass-Water-Sand-Rock", 730, 688);
        g.drawString("Bone-Fish-Seed", 730, 703);
        g.drawString("Cat-Dog-Bird", 730, 718);
    }
    public void shutdown() {
        if (weatherManager != null) {
            weatherManager.shutdown();
        }
        if (dogMoveScheduler != null) {
            dogMoveScheduler.shutdownNow();
        }
    }
}