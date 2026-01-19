# COMP2000 Assignment 2: Weather-Influenced Strategy Game

## Overview
This submission extends the Assignment 1 grid game, where actors (Cat, Dog, Bird) move on a 20x20 grid with varied cell types (Grass, Water, Sand, Rock) to collect food items (Fish, Bone, Seed). The game is turn-based: Human players click to select and move actors; bots move automatically. Collecting a compatible item (e.g., Cat eats Fish) adds 1 point; first team (Human/Bot) to 10 points wins. Real-time weather from `http://13.238.167.130/weather` affects gameplay:
- **Rainfall**: Floods cells (>0.5, blue tint, x2 cost), especially WaterCells (x3). High rain+wind (>0.7) triggers "Storm" (low actor visibility).
- **Wind (windX, windY)**: Pushes actors (0.1*value pixels/turn). Bots favor downwind moves.
- **Temperature**: >0.7 = HeatWave (yellow tint, x0.5 cost); <0.3 = Chill (white tint, x1.5 cost).
Weather updates every 5s via a background thread. The 1024x720 GUI shows the grid (left) and info panel (right) with cell details, items, weather, and scores.

## Design Patterns
1. **Decorator (Cell Effects)**:
   - **Use**: `FloodDecorator`, `HeatWaveDecorator`, `ChillDecorator` wrap `Cell` to add weather effects (tint, cost changes).
   - **Benefit**: Dynamically modifies cells without subclass explosion. E.g., `new FloodDecorator(new HeatWaveDecorator(cell))` chains effects. Extensible for new weather types.
   - **Insight**: Separates weather logic from core `Cell`, enabling runtime composition (e.g., flood+heat) and easy maintenance.

2. **Strategy (Actor Movement)**:
   - **Use**: `MovementStrategy` (functional interface) with lambdas. Human uses click-based strategy; bots use `actor -> adjCells.stream().filter(...).min(...)` (weather-aware).
   - **Benefit**: Lambdas reduce subclass boilerplate; weather data (e.g., wind) parametrizes moves. E.g., bot avoids flooded cells or follows wind.
   - **Insight**: Enables dynamic AI behavior (e.g., switch to defensive if Storm) without rigid class hierarchies.

3. **Observer (Weather Events)**:
   - **Use**: `WeatherEventManager` notifies actors of events (e.g., Storm toggles low visibility).
   - **Benefit**: Decouples weather effects from game logic; actors react independently.
   - **Insight**: Simplifies adding new events (e.g., Fog) via new observers.

## Streams and Lambdas
- **Streams**: Process weather data:
  - Parse: `lines().map(parseWeatherRecord).filter(rec -> rec.isRecent())`.
  - Aggregate: `records.stream().filter(r -> nearCell(r, c)).mapToDouble(WeatherRecord::value).average()`.
  - Filter valid moves: `adjacentCells.stream().filter(c -> noActor(c) && costOK(c, weather))`.
- **Lambdas**: Parametrize behavior:
  - Movement cost: `weather -> cell instanceof WaterCell && weather > 0.5 ? 3.0 : weather > 0.5 ? 2.0 : 1.0`.
  - Bot strategy: `(actor, adj) -> adj.stream().min(comparing(c -> c.getMovementCost(weather) - windFactor))`.
- **Insight**: Streams enable declarative, scalable data processing (e.g., parallelizable for large feeds). Lambdas make behavior concise and adaptable (e.g., tweak cost based on new attributes without code changes).

## Weather Data Interpretation
- **Coordinates**: Map to grid: col = 10 + (x/10), row = 10 - (y/10). Filter out-of-bounds (>20 or <0).
- **Rainfall (0–1)**: >0.5 floods cell (x2 cost, blue tint); WaterCells x3. Storm if rain+wind>1.4.
- **WindX/Y (0–1)**: Vector (windX-0.5, windY-0.5)*0.1 pixels/turn. Bots bias moves by wind.
- **Temperature (0–1)**: >0.7 HeatWave (x0.5 cost, yellow); <0.3 Chill (x1.5 cost, white).
- **Timestamp**: Filter last 60s for real-time averages.

## Compile and Run Instructions
1. Unzip to a directory (e.g., `assign2/`).
2. Ensure Java 11 or 21 is installed (`java -version`).
3. Compile: `javac *.java`.
4. Run: `java Main`.
5. Expected: 1024x720 window. Click to select/move Human actors. Bots move after each Human turn. Right panel shows cell info, items, weather, scores. Win at 10 points.
6. Note: No `data/stage1.rvb` needed; actors/food initialized in `Stage`.

## Creativity
- **Storm Event**: High rain+wind reduces actor visibility, forcing strategic play.
- **Score-Based Win**: Competitive goal (10 points) adds stakes.
- **Dynamic Weather**: Cells change visually/functionally in real-time (e.g., flooded WaterCells block paths).
- Beyond class: Weather-driven AI, event system, and win condition create emergent, engaging gameplay.

## Academic Integrity
Built on Assignment 1 team work, with individual extensions (weather, events, scoring). No external code or solutions used.