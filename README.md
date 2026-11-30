# Snake Game — COMP2042 Software Maintenance

## 1. GitHub

Repository: https://github.com/JaydenS777/snake-game

Original code: https://github.com/kooitt/CW2026

The final game is developed on `version-0.0.10`. Development commits record bug fixes, interface changes, shop features and balancing. Check the repository branches and merge history for integration into `main`.

## 2. Compilation Instructions

### Requirements

- JDK 25, with `JAVA_HOME` pointing to its installation directory.
- Internet access for the first Maven Wrapper run to download Maven and dependencies.
- A desktop environment capable of running JavaFX.

The project uses JavaFX 25.0.1 and JUnit Jupiter 6.1.3. Maven resolves these dependencies through `pom.xml`. Although the compiler release is 21, the JavaFX dependency requires a newer runtime. JDK 25 is the version used for validation.

### Build, test and run on Windows

1. Extract or clone the entire project.
2. Open PowerShell in the directory containing `pom.xml` and `mvnw.cmd`.
3. Check that `java -version` and `JAVA_HOME` refer to JDK 25.
4. Run:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd package
.\mvnw.cmd javafx:run
```

Maven produces `target/snake-javafx.jar`. The supported launch command is `mvnw.cmd javafx:run`, which configures JavaFX.

Windows launchers are also supplied:
- `Run Snake Game.bat` runs Maven from the project directory and displays diagnostic output.
- `Run Snake Game Hidden.vbs` starts the batch launcher with the command window hidden.

The batch file first checks `%ProgramFiles%\Java\jdk-25`, then `JAVA_HOME`. A different JDK installation location requires setting `JAVA_HOME`.

On macOS/Linux, use `sh ./mvnw clean test` and `sh ./mvnw javafx:run`. These platforms have not been validated in this submission workspace.

### Controls

| Input | Action |
| --- | --- |
| Arrow keys | Move and turn, with direct reversal prevented |
| Esc or P | Pause or resume |
| Pause/Game Over buttons | Restart or return to the menu |
| Options and Apply | Select fullscreen or windowed display |
| Mouse click on a shop card | Buy the displayed skill |
| Continue or shop Back | Return through a 3–2–1 countdown |

The previous Tab restart shortcut has been removed. The code also retains Plus/Minus display shortcuts.

## 3. Implemented and Working Properly

### Movement and maintenance
- Snake movement, growth and self-collision handling have been corrected.
- Wall wrapping is enabled by default. Tail direction accounts for adjacency across opposite edges.
- Coins spawn in free cells, avoiding the snake, obstacles and existing coins.
- Movement input is intercepted before focused UI controls can consume arrow keys.

### Timed shop and progression
- A 60-second gameplay countdown opens the shop and pauses movement and coin spawning.
- Entering the shop halves total snake length, rounded up. The head and the body nearest it remain on their existing path.
- The shop displays three offers. Until purchased, the blue coin unlock occupies the last slot and survives refreshes.
- Other offers are sampled without duplicates from red upgrade, gold upgrade, length reduction and revive.
- Refresh costs 200 coins and is limited to three uses per visit. Purchases are limited to three per visit.
- Buying the blue unlock replaces only its own slot. Later shops and refreshes select three ordinary offers.
- Continue and Back show 3–2–1 before movement resumes and the shop timer resets.

### Coins and skills

| Item | Cost | Effect |
| --- | ---: | --- |
| Red Coin Upgrade | 300 | Each purchase adds 2 points to each red coin |
| Gold Coin Upgrade | 300 | Each purchase adds 5 points to each gold coin |
| Length Decrease | 300 | Removes up to five tail segments, retaining at least the head |
| Blue Coin | 150 | One-time unlock of blue coin spawning |
| Revive | 800 | Adds one automatic revival |

Red coins give 5 points and gold coins give 15. Blue coins give 10 without growth. Coin attempts occur every 1.5–2 seconds, with at most five active coins. Before blue unlock, probabilities are 80% red and 20% gold. Afterwards they are 46% red, 41% blue and 13% gold.

Owned skills appear two per row in a scrollable sidebar. Red/gold upgrades and revive cards display quantity badges. Upgrade effects stack.

### Revival
- A new run starts with one revive.
- Death consumes a revive when available and shows the existing Game Over screen before the card animation.
- The card border flashes twice, cracks spread across the screen, fragments break apart, and the card flies to the screen centre.
- Revival retains the tail half of the snake, including a new head, rounded up.
- The snake receives three seconds of collision immunity and whole-snake opacity flicker while continuing along its movement path.
- On expiry, the head is immediately checked against body and obstacles.
- Switching windows during the animation suspends it. Returning completes the revival once.

### Display
- Fullscreen and windowed modes use the same 2560 × 1440 logical layout and 33 × 25 gameplay grid.
- The viewport scales the whole layout uniformly. Different aspect ratios may leave background margins.
- Pause, Game Over and resume countdown overlays cover the entire game window.
- Revive fragments and glow images are prepared for reuse to reduce repeated rendering work.

## 4. Implemented but Not Working Properly / Known Limitations

- The original win condition counts growth-coin pickups against a fixed grid-based target. Shop shortening and revival now reduce length independently, so winning does not necessarily mean filling the board.
- Cross-computer layout was checked using simulated JavaFX viewport sizes. A final test on a second physical computer remains to be recorded.
- Fullscreen Alt+Tab behavior was tested through JavaFX focus interruption simulation. Performance and focus behavior may differ between graphics drivers.
- Legacy silver/rainbow coin classes and unused older art remain in the project, although current spawning excludes them.
- Some UI classes remain large, and source Javadoc coverage is incomplete. Generated Javadoc is a separate required submission item.

## 5. Features Not Implemented

Separate playable levels, selectable snake types, music settings, persistent saves and a high-score leaderboard are not implemented. Development focused on the timed shop, skill progression, revival and maintenance of the original game. The Options page currently provides display settings.

## 6. New Java Classes

All classes below are under `src/main/java/com/comp2042/`.

| Class | Purpose |
| --- | --- |
| CoinSpawnRules | Spawn intervals, coin probabilities and active-coin limit |
| DisplayScale | Display and menu scaling calculations |
| GameDimensions | Logical design size, cell size and grid calculations |
| GameViewport | Uniform scaling of the fixed game layout |
| PauseState | Pause and resume state |
| ResumeCountdown | Three-second resume sequence |
| ShopCountdown | Sixty-second shop timer |
| ShopRefreshRules | Refresh affordability and per-visit limit |
| ShopOfferRules | Three-slot random selection and pinned blue unlock |
| ShopSkill | Skill definitions, descriptions, prices and image names |
| SkillInventory | Ownership, stacking, purchases and revive consumption |
| ReviveAnimation | Snapshot-based card and screen-shatter animation |
| SnakeGeometry | Direction and orientation calculations across wrapping edges |
| SnakeSpriteSheet | Classpath sprite loading and artwork regions |

## 7. Modified Java Classes

Locations are relative to `src/main/java/com/comp2042/`. Changes are compared with the original repository commit.

| Class | Main change and rationale |
| --- | --- |
| Main | Initializes the shared view manager and application entry point |
| MainMenuController | Creates the game, binds actions and applies display options |
| ViewManager | Shares the scene across menus/game and manages display mode |
| GameController | Coordinates movement, timers, purchases, revival, immunity and input |
| GameView | Draws the game and builds the sidebar, shop and full-window overlays |
| Game | Supports spendable points alongside the original scoring model |
| Snake | Corrects movement/collision and adds safe shortening, revival and immunity |
| Coin | Finds unoccupied positions, loads images lazily and exposes growth/drawing behavior |
| GoldCoin | Supports position-based construction and lazy artwork loading |
| BlueCoin | Gives 10 points without growth and draws the supplied artwork |
| Obstacle | Limits placement and avoids occupied cells |

### Design rationale

The existing controller/view/model separation was extended. Pure rule classes separate timer, offer selection, spending limits and geometry from JavaFX rendering, allowing direct JUnit tests. Coin inheritance provides polymorphic points, growth and drawing behavior. The code uses these existing abstractions rather than introducing an unrelated architecture.

This is a partial separation of responsibilities. `GameController` still coordinates several systems, and `GameView` handles substantial layout/rendering work. Further decomposition would improve maintainability.

`Design.pdf` presents the main application relationships, shop/state objects, coin inheritance and helper dependencies. It omits attributes, methods, JavaFX internals and anonymous animation classes.

### Testing

Run `mvnw.cmd test`. On 30 November 2026, 72 tests passed with zero failures or errors on JDK 25.

Tests are in `src/test/java/com/comp2042/`:
- Movement, geometry, reversal prevention and wrapped adjacency.
- Free-cell spawning, probability boundaries and active-coin cap.
- Purchase affordability, stacking, purchase limits and blue unlock persistence.
- Shop halving, five-segment shortening and minimum length.
- Initial revive ownership, consumption, retained tail path and immunity expiry.
- Pause/resume and shop countdown state.
- Sprite resources, layout dimensions and points spending.

Additional temporary JavaFX checks exercised focused-control input, overlay positioning, viewport proportions and interrupted revival. They are not counted as committed JUnit tests.

## 8. Unexpected Problems

| Problem | Resolution or current status |
| --- | --- |
| JavaFX runtime errors when using an older JDK | Use JDK 25 with Maven's JavaFX launch goal |
| Tail appeared reversed at a wrapping boundary | Compute direction using wrapped-neighbor geometry |
| Clicking a scrollable sidebar interrupted steering | Filter gameplay arrow keys before focused controls |
| A score container covered the game | Limit its layout size to its content |
| UI proportions differed by computer/window size | Use one fixed logical design and uniform viewport scaling |
| Card prices overlapped original artwork | Replace cards with supplied images containing the correct prices |
| Revival animation was expensive to draw | Prepare shard textures, scaled card images and reusable glow images |
| Window switching interrupted revival | Handle focus loss and complete the pending revival once on return |
| Snake became difficult to manage as it grew | Halve length at shop entry and clamp additional shortening |

## Attribution and submission notes

The project maintains the supplied CW2026 code. Card and coin images were supplied during development, and AI-assisted coding/artwork work should be described accurately in the separate COMP2042 AI Use Declaration Form. This README is an AI-assisted draft for the student's review.

Before final submission, provide `Design.pdf`, generated `Javadoc/`, the narrated `Demo.mp4`, the project ZIP and the completed AI use declaration. Update known issues after final cross-computer verification.

