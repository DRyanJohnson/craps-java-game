package model;

/**
 * Represents the possible states of a Craps game.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public enum GameState
{
    /** Game has not started yet. */
    NOT_STARTED,

    /** Waiting for the player to enter a starting bank balance. */
    AWAITING_BANK,

    /** Ready for the player to place a bet and roll the come-out roll. */
    READY_TO_ROLL,

    /** Point is established and the player is rolling to hit it or seven-out. */
    IN_PROGRESS,

    /** Current round has ended with a win or loss; player can play again. */
    ROUND_OVER,

    /** Player's bank balance reached zero and the game has ended. */
    GAME_OVER
}