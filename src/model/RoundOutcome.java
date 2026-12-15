package model;

/**
 * Tracks the result of a single round of Craps.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public enum RoundOutcome
{

    /** No round outcome yet. */
    NONE(""),

    /** Outcome when the player wins the round. */
    PLAYER_WIN("WINNER!"),

    /** Outcome when the house wins the round. */
    HOUSE_WIN("LOSER!");

    /** Display message associated with the outcome. */
    private final String myMessage;

    /**
     * Constructs a RoundOutcome with a display message.
     *
     * @param theMessage the message for this outcome
     */
    RoundOutcome(final String theMessage)
    {
        myMessage = theMessage;
    }

    /**
     * Returns the display message for this outcome.
     *
     * @return the outcome message
     */
    public String getMessage()
    {
        return myMessage;
    }
}
