package com.comp2042;

/**
 * Remembers whether movement was running when a pause began, so resume can restore it correctly.
 */
final class PauseState {

    /** Creates the initially unpaused state. */
    PauseState() {
    }
    /** Tracks paused. */
    private boolean paused;
    /** Tracks resume animation on resume. */
    private boolean resumeAnimationOnResume;

    /**
     * Returns whether a pause is active.
     * @return whether a pause is active
     */
    boolean isPaused() {
        return paused;
    }

    /**
     * Begins a pause and remembers whether movement was running; repeated calls leave the original state unchanged.
     * @param animationWasRunning whether movement was running before the pause
     */
    void pause(boolean animationWasRunning) {
        if (paused) {
            return;
        }
        paused = true;
        resumeAnimationOnResume = animationWasRunning;
    }

    /**
     * Clears the pause and reports whether movement should restart.
     * @return true if movement was running before the active pause; false otherwise
     */
    boolean resume() {
        if (!paused) {
            return false;
        }

        paused = false;
        boolean shouldResumeAnimation = resumeAnimationOnResume;
        resumeAnimationOnResume = false;
        return shouldResumeAnimation;
    }

    /**
     * Clears the pause and its remembered movement state.
     */
    void reset() {
        paused = false;
        resumeAnimationOnResume = false;
    }
}
