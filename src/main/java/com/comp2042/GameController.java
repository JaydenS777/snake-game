package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Point;
import java.util.List;
import java.util.Random;

/**
 * Coordinates input, movement and spawn timers, shops, pause/resume and automatic revival.
 */
public class GameController {
    /** Configured invincibility seconds. */
    private static final double INVINCIBILITY_SECONDS = 3;
    /** Stores snek for this component. */
    private Snake snek;
    /** Stores coins for this component. */
    private List<Coin> coins;
    /** Stores game view for this component. */
    private GameView gameView;
    /** Stores game for this component. */
    private Game game;
    /** Stores stage for this component. */
    private Stage stage;
    /** Stores obstacle for this component. */
    private Obstacle obstacle;

    /** Stores key for this component. */
    private KeyCode key = KeyCode.LEFT;
    /** Prevents multiple accepted direction changes within one movement step. */
    private boolean keyPressed = false;
    /** Debounces repeated pause-key press events until release. */
    private boolean pauseKeyDown;
    /** Stores random for this component. */
    private final Random random = new Random();
    /** Stores pause state for this component. */
    private final PauseState pauseState = new PauseState();
    /** Stores resume countdown for this component. */
    private final ResumeCountdown resumeCountdown = new ResumeCountdown();
    /** Stores shop countdown for this component. */
    private final ShopCountdown shopCountdown = new ShopCountdown();
    /** Stores shop refresh rules for this component. */
    private final ShopRefreshRules shopRefreshRules = new ShopRefreshRules();
    /** Stores skill inventory for this component. */
    private final SkillInventory skillInventory = new SkillInventory();
    /** Stores shop offers for this component. */
    private List<ShopSkill> shopOffers = List.of();
    /** Timeline controlling resume countdown. */
    private final Timeline resumeCountdownTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> advanceResumeCountdown()));
    /** Timeline controlling shop countdown. */
    private final Timeline shopCountdownTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> tickShopCountdown()));
    /** Timeline controlling coin spawn. */
    private Timeline coinSpawnTimeline;
    /** Whether the recurring coin-spawn sequence is enabled. */
    private boolean coinSpawnerStarted;
    /** Tracks shop open. */
    private boolean shopOpen;
    /** Tracks resume countdown running. */
    private boolean resumeCountdownRunning;
    /** Whether movement should run after the current resume countdown. */
    private boolean resumeAnimationAfterCountdown;
    /** Whether the current resume countdown closes a shop visit. */
    private boolean resumeFromShopCountdown;
    /** Tracks reviving. */
    private boolean reviving;
    /** Elapsed active-play immunity time, used to calculate snake opacity. */
    private final DoubleProperty invincibilityElapsed = new SimpleDoubleProperty();
    /** Timeline controlling invincibility. */
    private final Timeline invincibilityTimeline = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(invincibilityElapsed, 0)),
            new KeyFrame(Duration.seconds(INVINCIBILITY_SECONDS), new KeyValue(invincibilityElapsed, INVINCIBILITY_SECONDS)));

    /**
     * Advances the resume number and restores movement, shop timing, spawning and immunity when the countdown finishes.
     */
    private void advanceResumeCountdown() {
        String number = resumeCountdown.advance();
        gameView.showResumeCountdown(number);
        if (!resumeCountdown.isActive()) {
            resumeCountdownRunning = false;
            if (resumeFromShopCountdown && !gameEnded(game, snek)) {
                resumeFromShopCountdown = false;
                resumeAnimationAfterCountdown = false;
                shopOpen = false;
                shopCountdown.reset();
                gameView.updateTimeLabel(shopCountdown.getRemainingSeconds());
                gameView.startTimeProgress();
                animation.play();
                shopCountdownTimeline.playFromStart();
                resumeCoinSpawner();
                resumeInvincibility();
            } else if (resumeAnimationAfterCountdown && !gameEnded(game, snek)) {
                animation.play();
                if (!shopCountdown.isFinished()) {
                    shopCountdownTimeline.play();
                    gameView.resumeTimeProgress();
                }
                resumeCoinSpawner();
                resumeInvincibility();
            }
        }
    }

    /**
     * Ticks active-play time; at zero pauses play, halves snake length, resets visit limits and opens three shop offers.
     */
    private void tickShopCountdown() {
        if (gameEnded(game, snek)) {
            shopCountdownTimeline.stop();
            gameView.stopTimeProgress();
            return;
        }

        int remainingSeconds = shopCountdown.tick();
        gameView.updateTimeLabel(remainingSeconds);
        if (shopCountdown.isFinished()) {
            shopCountdownTimeline.stop();
            animation.pause();
            pauseCoinSpawner();
            invincibilityTimeline.pause();
            snek.halveLengthForShop();
            gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
            shopOpen = true;
            shopRefreshRules.reset();
            skillInventory.startShopVisit();
            shopOffers = ShopOfferRules.reroll(random, skillInventory.isBlueCoinUnlocked());
            gameView.showShop(game.getScorePoints(), shopRefreshRules.refreshesUsed(),
                    shopOffers, skillInventory.counts(), snek.getBody().size(), skillInventory.purchasesThisVisit());
        }
    }

    /**
     * Starts spawning once, unless the run has ended.
     */
    private void startCoinSpawner() {
        if (coinSpawnerStarted || gameEnded(game, snek)) {
            return;
        }
        coinSpawnerStarted = true;
        scheduleNextCoinSpawn();
    }

    /**
     * Schedules the next random spawn attempt, respecting the active-coin limit, and reschedules subsequent attempts.
     */
    private void scheduleNextCoinSpawn() {
        if (!coinSpawnerStarted || gameEnded(game, snek)) {
            return;
        }

        double delaySeconds = CoinSpawnRules.intervalForRoll(random.nextDouble());
        coinSpawnTimeline = new Timeline(new KeyFrame(Duration.seconds(delaySeconds), event -> {
            if (!coinSpawnerStarted || gameEnded(game, snek)) {
                stopCoinSpawner();
                return;
            }

            if (CoinSpawnRules.hasRoom(coins.size())) {
                Coin spawnedCoin = createRandomCoin();
                if (spawnedCoin != null) {
                    coins.add(spawnedCoin);
                    gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
                }
            }
            scheduleNextCoinSpawn();
        }));
        coinSpawnTimeline.playFromStart();
    }

    /**
     * Creates a weighted collectible at a free cell, or returns null when the board has no free cells.
     * @return a new red, gold or unlocked blue coin, or null when no cell is free
     */
    private Coin createRandomCoin() {
        Point position = Coin.randomFreePosition(game.getWidth(), game.getHeight(), snek,
                obstacle, coins, random);
        if (position == null) {
            return null;
        }

        return switch (CoinSpawnRules.typeForRoll(random.nextDouble(), skillInventory.isBlueCoinUnlocked())) {
            case RED -> new Coin(position);
            case GOLD -> new GoldCoin(position);
            case BLUE -> new BlueCoin(position);
        };
    }

    /**
     * Pauses the pending spawn timer when running.
     */
    private void pauseCoinSpawner() {
        if (coinSpawnTimeline != null && coinSpawnTimeline.getStatus() == Animation.Status.RUNNING) {
            coinSpawnTimeline.pause();
        }
    }

    /**
     * Resumes the existing spawn timer when spawning is enabled.
     */
    private void resumeCoinSpawner() {
        if (coinSpawnerStarted && coinSpawnTimeline != null) {
            coinSpawnTimeline.play();
        }
    }

    /**
     * Disables spawning and discards the pending timer.
     */
    private void stopCoinSpawner() {
        coinSpawnerStarted = false;
        if (coinSpawnTimeline != null) {
            coinSpawnTimeline.stop();
            coinSpawnTimeline = null;
        }
    }

    /**
     * Creates a new GameController instance.
     * @param snek snake model whose cells and state are used
     * @param coins current collectible list
     * @param game run model containing dimensions and currency
     * @param gameView view to update
     * @param obstacle obstacle model for occupied-cell checks or drawing
     * @param stage shared application stage
     */
    public GameController(Snake snek, List<Coin> coins, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coins = coins;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        key = KeyCode.LEFT;

        this.obstacle = obstacle;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        shopCountdownTimeline.setCycleCount(Animation.INDEFINITE);
        invincibilityElapsed.addListener((observable, previous, elapsed) ->
                gameView.setSnakeOpacity(invincibilityOpacity(elapsed.doubleValue())));
        invincibilityTimeline.setOnFinished(event -> endInvincibility());
    }

    /**
     * Displays the current inventory, including the starting revive card.
     */
    void initializeOwnedSkills() {
        gameView.updateOwnedSkills(skillInventory.counts());
    }

    /**
     * Calculates the three-second snake flicker opacity, settling to full opacity at expiry.
     * @param elapsed elapsed active animation time in seconds
     * @return snake opacity between 0.26 and 1 during immunity, and 1 at expiry
     */
    static double invincibilityOpacity(double elapsed) {
        if (elapsed >= INVINCIBILITY_SECONDS) {
            return 1;
        }
        double wave = (1 - Math.cos(2 * Math.PI * 5 * elapsed / INVINCIBILITY_SECONDS)) / 2;
        double settle = 1 - Math.clamp((INVINCIBILITY_SECONDS - elapsed) / 0.17, 0, 1);
        return 0.26 + 0.74 * Math.max(wave, settle);
    }

    /**
     * Resumes a paused immunity timer.
     */
    private void resumeInvincibility() {
        if (invincibilityTimeline.getStatus() == Animation.Status.PAUSED) {
            invincibilityTimeline.play();
        }
    }

    /**
     * Restores full opacity, re-enables collision checks and handles any fatal overlap.
     */
    private void endInvincibility() {
        gameView.setSnakeOpacity(1);
        snek.exitInvincibility();
        if (snek.getDead()) {
            handleDeath();
        }
    }

    /**
     * Pauses gameplay, displays game over and consumes a revive card to animate revival when one remains.
     */
    private void handleDeath() {
        animation.pause();
        shopCountdownTimeline.pause();
        gameView.pauseTimeProgress();
        pauseCoinSpawner();
        gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
        if (!skillInventory.consumeRevive()) {
            animation.stop();
            shopCountdownTimeline.stop();
            gameView.stopTimeProgress();
            stopCoinSpawner();
            return;
        }

        reviving = true;
        gameView.playReviveAnimation(this::finishRevival);
    }

    /**
     * Restores the tail-half snake, enters three-second immunity and resumes active-play timers.
     */
    private void finishRevival() {
        key = switch (snek.reviveFromTailHalf()) {
            case 'U' -> KeyCode.UP;
            case 'D' -> KeyCode.DOWN;
            case 'R' -> KeyCode.RIGHT;
            default -> KeyCode.LEFT;
        };
        keyPressed = false;
        snek.enterInvincibility();
        gameView.setSnakeOpacity(invincibilityOpacity(0));
        initializeOwnedSkills();
        gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
        gameView.gameOver(snek);
        reviving = false;
        invincibilityTimeline.playFromStart();
        animation.playFromStart();
        shopCountdownTimeline.play();
        gameView.resumeTimeProgress();
        resumeCoinSpawner();
    }

    /**
     * Cancels revival visuals and immunity timing and restores full snake opacity.
     */
    private void clearRevival() {
        gameView.stopReviveAnimation();
        invincibilityTimeline.stop();
        reviving = false;
        gameView.setSnakeOpacity(1);
    }

    /** Movement timeline; each tick performs movement, collection, drawing and end-state checks. */
    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (gameEnded(game, snek)) {
            gameView.stopTimeProgress();
            return;
        }
        snek.move(switch (key) {
            case RIGHT -> 'R';
            case UP -> 'U';
            case DOWN -> 'D';
            default -> 'L';
        });
        if (snek.getDead()) {
            handleDeath();
            return;
        }

        Coin eatenCoin = snek.ateAnyCoin(coins);
        if (eatenCoin != null) {
            coins.remove(eatenCoin);
            game.addPoints(eatenCoin.getPoints() + skillInventory.bonusPointsFor(eatenCoin));
            if (eatenCoin.growsSnake()) {
                game.incScore();
            }
        }
        keyPressed = false;
        gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
        if (game.gameWon()) {
            ((Timeline) event.getSource()).stop();
            shopCountdownTimeline.stop();
            gameView.stopTimeProgress();
            stopCoinSpawner();
            invincibilityTimeline.stop();
            gameView.setSnakeOpacity(1);
        }
    }));

    /**
     * Captures active-game arrow keys before focused controls can consume movement input.
     * @param event key event to handle
     */
    void filterMovementKey(KeyEvent event) {
        if (event.getCode().isArrowKey() && !shopOpen && !reviving && !pauseState.isPaused()
                && !resumeCountdownRunning && !gameEnded(game, snek)) {
            handle(event);
            event.consume();
        }
    }

    /**
     * Handles movement, debounced pause keys and display shortcuts while respecting shop, revival and countdown states.
     * @param event key event to handle
     */
    public void handle(KeyEvent event) {
        if (shopOpen || reviving) {
            return;
        }

        if (event.getCode().equals(KeyCode.ESCAPE) || event.getCode().equals(KeyCode.P)) {
            if (!pauseKeyDown) {
                pauseKeyDown = true;
                togglePause();
            }
            return;
        }

        if (pauseState.isPaused()) {
            return;
        }

        if (resumeCountdownRunning) {
            return;
        }

        if (event.getCode().isArrowKey() && !gameEnded(game, snek)) {
            animation.play();
            if (!shopCountdown.isFinished()) {
                if (shopCountdownTimeline.getStatus() == Animation.Status.STOPPED) {
                    gameView.startTimeProgress();
                }
                shopCountdownTimeline.play();
            }
            startCoinSpawner();
        }

        if (!gameEnded(game, snek) && valKey(event.getCode()) && !keyPressed) {
            key = event.getCode();
            keyPressed = true;
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            Main.getViewManager().applyDisplayMode(true);
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coins);
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            Main.getViewManager().applyDisplayMode(false);
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coins);
        }

    }

    /**
     * Clears pause-key debounce when Escape or P is released.
     * @param event key event to handle
     */
    public void handleKeyReleased(KeyEvent event) {
        if (event.getCode().equals(KeyCode.ESCAPE) || event.getCode().equals(KeyCode.P)) {
            pauseKeyDown = false;
        }
    }

    /**
     * Toggles pause or interrupts a resume countdown while preserving whether movement should resume.
     */
    private void togglePause() {
        if (gameEnded(game, snek)) {
            return;
        }

        if (resumeCountdownRunning) {
            resumeCountdownTimeline.stop();
            resumeCountdownRunning = false;
            pauseState.pause(resumeAnimationAfterCountdown);
            gameView.showResumeCountdown("");
            gameView.setPaused(true);
            return;
        }

        if (pauseState.isPaused()) {
            resumeGame();
            return;
        }

        boolean animationWasRunning = animation.getStatus() == Animation.Status.RUNNING;
        pauseState.pause(animationWasRunning);
        if (animationWasRunning) {
            animation.pause();
            shopCountdownTimeline.pause();
            gameView.pauseTimeProgress();
            pauseCoinSpawner();
            invincibilityTimeline.pause();
        }
        gameView.setPaused(true);
    }

    /**
     * Closes an active pause and starts a three-second countdown before restoring movement.
     */
    public void resumeGame() {
        if (!pauseState.isPaused()) {
            return;
        }

        boolean shouldResumeAnimation = pauseState.resume();
        gameView.setPaused(false);
        resumeAnimationAfterCountdown = shouldResumeAnimation;
        resumeCountdown.start();
        resumeCountdownRunning = true;
        gameView.showResumeCountdown(resumeCountdown.currentNumber());
        resumeCountdownTimeline.setCycleCount(3);
        resumeCountdownTimeline.playFromStart();
    }

    /**
     * Closes the shop and begins the three-second countdown before the next sixty-second play period.
     */
    public void continueFromShop() {
        if (!shopOpen || gameEnded(game, snek) || resumeCountdownRunning) {
            return;
        }

        gameView.setShopVisible(false);
        resumeFromShopCountdown = true;
        resumeAnimationAfterCountdown = true;
        resumeCountdown.start();
        resumeCountdownRunning = true;
        gameView.showResumeCountdown(resumeCountdown.currentNumber());
        resumeCountdownTimeline.setCycleCount(3);
        resumeCountdownTimeline.playFromStart();
    }

    /**
     * Pays for an allowed refresh and rerolls offers while preserving an unpurchased blue-unlock slot.
     */
    public void refreshShop() {
        if (!shopOpen || resumeFromShopCountdown) {
            return;
        }
        if (!shopRefreshRules.canRefresh(game.getScorePoints())) {
            updateShopView();
            return;
        }
        if (game.spendPoints(ShopRefreshRules.COST)) {
            shopRefreshRules.recordRefresh(game.getScorePoints() + ShopRefreshRules.COST);
            shopOffers = ShopOfferRules.reroll(random, skillInventory.isBlueCoinUnlocked());
            gameView.updateScoreLabel();
            updateShopView();
        }
    }

    /**
     * Purchases an offered skill and updates currency, inventory, offers and the rendered snake.
     * @param skill skill type to inspect or purchase
     */
    public void purchaseShopSkill(ShopSkill skill) {
        if (!shopOpen || resumeFromShopCountdown) {
            return;
        }
        if (!shopOffers.contains(skill) || !skillInventory.purchase(skill, game, snek)) {
            updateShopView();
            return;
        }
        if (skill == ShopSkill.BLUE_COIN) {
            shopOffers = ShopOfferRules.replaceBlueOffer(shopOffers, random);
        }
        gameView.updateScoreLabel();
        gameView.updateOwnedSkills(skillInventory.counts());
        gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
        updateShopView();
    }

    /**
     * Synchronizes shop controls with balance, offers, inventory and visit limits.
     */
    private void updateShopView() {
        gameView.updateShop(game.getScorePoints(), shopRefreshRules.refreshesUsed(),
                shopOffers, skillInventory.counts(), snek.getBody().size(), skillInventory.purchasesThisVisit());
    }

    /**
     * Stops run timers and restores the main menu unless a revival is still in progress.
     */
    public void exitToMenu() {
        if (reviving) {
            return;
        }
        clearRevival();
        resumeCountdownTimeline.stop();
        resumeCountdownRunning = false;
        resumeFromShopCountdown = false;
        gameView.showResumeCountdown("");
        animation.stop();
        shopCountdownTimeline.stop();
        gameView.stopTimeProgress();
        stopCoinSpawner();
        shopOpen = false;
        gameView.setShopVisible(false);
        pauseState.reset();
        gameView.setPaused(false);

        Main.getViewManager().showMainMenu();
    }

    /**
     * Tests whether a key requests a non-reversing cardinal movement.
     * @param requestedKey key requested for movement
     * @return true if the arrow key requests a valid non-reversing heading
     */
    private boolean valKey(KeyCode requestedKey) {
        if (!requestedKey.isArrowKey()) return false;

        char requestedDirection = switch (requestedKey) {
            case UP -> 'U';
            case DOWN -> 'D';
            case LEFT -> 'L';
            case RIGHT -> 'R';
            default -> '\0';
        };
        return snek.canMove(requestedDirection);
    }

    /**
     * Resets models, inventory, overlays and timers for a new run using the existing controller.
     */
    private void reset() {
        clearRevival();
        resumeCountdownTimeline.stop();
        resumeCountdownRunning = false;
        resumeAnimationAfterCountdown = false;
        resumeFromShopCountdown = false;
        gameView.showResumeCountdown("");
        shopOpen = false;
        gameView.setShopVisible(false);
        stopCoinSpawner();
        shopCountdownTimeline.stop();
        gameView.stopTimeProgress();
        shopCountdown.reset();
        gameView.updateTimeLabel(shopCountdown.getRemainingSeconds());
        animation.jumpTo(Duration.ZERO);
        animation.stop();
        pauseState.reset();
        gameView.setPaused(false);

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        obstacle.reset();
        coins.clear();
        coins.add(new Coin(game.getWidth(), game.getHeight(), snek, obstacle));

        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();
        skillInventory.reset();
        shopOffers = List.of();
        gameView.updateOwnedSkills(skillInventory.counts());

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coins, snek, obstacle, gameView.gc, false, 0);
    }

    /**
     * Resets and starts a new run unless revival is in progress.
     */
    public void restart() {
        if (reviving) {
            return;
        }
        reset();
        animation.playFromStart();
        gameView.startTimeProgress();
        shopCountdownTimeline.playFromStart();
        startCoinSpawner();
    }

    /**
     * Tests whether the run is won or the snake is dead.
     * @param game run model containing dimensions and currency
     * @param snake snake model for this operation
     * @return true when the game is won or the snake is marked dead
     */
    static boolean gameEnded(Game game, Snake snake) {
        return game.gameWon() || snake.getDead();
    }
}
