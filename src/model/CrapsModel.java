package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Random;

/**
 * Model representing the game logic and state for a Game of Craps.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public class CrapsModel
{

    /** Property name fired when dice values change. */
    public static final String PROPERTY_DICE = "dice";

    /** Property name fired when the point value changes. */
    public static final String PROPERTY_POINT = "point";

    /** Property name fired when the bank balance changes. */
    public static final String PROPERTY_BANK = "bank";

    /** Property name fired when the current bet changes. */
    public static final String PROPERTY_BET = "bet";

    /** Property name fired when player or house win totals change. */
    public static final String PROPERTY_WINS = "wins";

    /** Property name fired when the round outcome changes. */
    public static final String PROPERTY_OUTCOME = "outcome";

    /** Property name fired when the game state changes. */
    public static final String PROPERTY_STATE = "state";

    /** Number of sides on a standard die. */
    private static final int DIE_SIDES = 6;

    /** Minimum valid die face value. */
    private static final int MIN_DIE = 1;

    /** Come-out natural roll of 7. */
    private static final int NATURAL_SEVEN = 7;

    /** Come-out natural roll of 11. */
    private static final int NATURAL_ELEVEN = 11;

    /** Come-out craps roll of 2. */
    private static final int CRAPS_TWO = 2;

    /** Come-out craps roll of 3. */
    private static final int CRAPS_THREE = 3;

    /** Come-out craps roll of 12. */
    private static final int CRAPS_TWELVE = 12;

    /** Support object for notifying registered view listeners. */
    private final PropertyChangeSupport myPcs;

    /** Random number generator for rolling dice. */
    private final Random myRandom;

    /** Current game state. */
    private GameState myGameState;

    /** Outcome of the current or most recent round. */
    private RoundOutcome myRoundOutcome;

    /** Value of the first die. */
    private int myDie1;

    /** Value of the second die. */
    private int myDie2;

    /** Current point value (0 if no point is established). */
    private int myPoint;

    /** Player's current bank balance in dollars. */
    private int myBankBalance;

    /** Player's active bet for the current round in dollars. */
    private int myCurrentBet;

    /** Total number of rounds won by the player. */
    private int myPlayerWins;

    /** Total number of rounds won by the house. */
    private int myHouseWins;

    /**
     * Constructs a new CrapsModel in the NOT_STARTED state.
     */
    public CrapsModel()
    {
        myPcs = new PropertyChangeSupport(this);
        myRandom = new Random();
        myGameState = GameState.NOT_STARTED;
        myRoundOutcome = RoundOutcome.NONE;
    }

    /**
     * Registers a property change listener.
     *
     * @param theListener the listener to add
     */
    public void addPropertyChangeListener(final PropertyChangeListener theListener)
    {
        myPcs.addPropertyChangeListener(theListener);
    }

    /**
     * Removes a property change listener.
     *
     * @param theListener the listener to remove
     */
    public void removePropertyChangeListener(final PropertyChangeListener theListener)
    {
        myPcs.removePropertyChangeListener(theListener);
    }

    /**
     * Starts a new game and prompts for the starting bank balance.
     */
    public void startGame()
    {
        if (myGameState != GameState.NOT_STARTED)
        {
            throw new IllegalStateException("Game has already started.");
        }
        setGameState(GameState.AWAITING_BANK);
    }

    /**
     * Sets the starting bank balance and transitions to READY_TO_ROLL or GAME_OVER.
     *
     * @param theAmount starting bank balance in dollars
     */
    public void setStartingBank(final int theAmount)
    {
        if (myGameState != GameState.AWAITING_BANK)
        {
            throw new IllegalStateException("Cannot set bank in the current state.");
        }
        if (theAmount < 0)
        {
            throw new IllegalArgumentException("Bank amount cannot be negative.");
        }
        final int oldBank = myBankBalance;
        myBankBalance = theAmount;
        myPcs.firePropertyChange(PROPERTY_BANK, oldBank, myBankBalance);

        if (myBankBalance == 0)
        {
            setGameState(GameState.GAME_OVER);
        }
        else
        {
            setGameState(GameState.READY_TO_ROLL);
        }
    }

    /**
     * Sets the bet for the upcoming come-out roll.
     *
     * @param theAmount bet amount in dollars
     */
    public void setBet(final int theAmount)
    {
        if (myGameState != GameState.READY_TO_ROLL)
        {
            throw new IllegalStateException("Bets can only be placed before the come-out roll.");
        }
        if (theAmount <= 0)
        {
            throw new IllegalArgumentException("Bet must be greater than $0.");
        }
        if (theAmount > myBankBalance)
        {
            throw new IllegalArgumentException("Bet cannot exceed your bank balance.");
        }
        final int oldBet = myCurrentBet;
        myCurrentBet = theAmount;
        myPcs.firePropertyChange(PROPERTY_BET, oldBet, myCurrentBet);
    }

    /**
     * Rolls two random six-sided dice and evaluates the Craps rules.
     */
    public void rollDice()
    {
        final int d1 = myRandom.nextInt(DIE_SIDES) + MIN_DIE;
        final int d2 = myRandom.nextInt(DIE_SIDES) + MIN_DIE;
        rollDice(d1, d2);
    }

    /**
     * Evaluates a roll with specified die values.
     *
     * @param theDie1 first die value
     * @param theDie2 second die value
     */
    public void rollDice(final int theDie1, final int theDie2)
    {
        if (myGameState != GameState.READY_TO_ROLL && myGameState != GameState.IN_PROGRESS)
        {
            throw new IllegalStateException("Cannot roll dice in the current state.");
        }
        if (myCurrentBet <= 0)
        {
            throw new IllegalStateException("Place a valid bet before rolling.");
        }
        if (theDie1 < MIN_DIE || theDie1 > DIE_SIDES
                || theDie2 < MIN_DIE || theDie2 > DIE_SIDES)
        {
            throw new IllegalArgumentException("Die values must be between 1 and 6.");
        }

        final int[] oldDice = {myDie1, myDie2};
        myDie1 = theDie1;
        myDie2 = theDie2;
        myPcs.firePropertyChange(PROPERTY_DICE, oldDice, new int[]{myDie1, myDie2});

        final int total = myDie1 + myDie2;
        if (myGameState == GameState.READY_TO_ROLL)
        {
            evaluateComeOutRoll(total);
        }
        else
        {
            evaluatePointRoll(total);
        }
    }

    /**
     * Evaluates the come-out roll total.
     *
     * @param theTotal sum of the two dice
     */
    private void evaluateComeOutRoll(final int theTotal)
    {
        if (theTotal == NATURAL_SEVEN || theTotal == NATURAL_ELEVEN)
        {
            resolveRoundWin();
        }
        else if (theTotal == CRAPS_TWO || theTotal == CRAPS_THREE || theTotal == CRAPS_TWELVE)
        {
            resolveRoundLoss();
        }
        else
        {
            final int oldPoint = myPoint;
            myPoint = theTotal;
            myPcs.firePropertyChange(PROPERTY_POINT, oldPoint, myPoint);
            setGameState(GameState.IN_PROGRESS);
        }
    }

    /**
     * Evaluates a roll during the point phase.
     *
     * @param theTotal sum of the two dice
     */
    private void evaluatePointRoll(final int theTotal)
    {
        if (theTotal == myPoint)
        {
            resolveRoundWin();
        }
        else if (theTotal == NATURAL_SEVEN)
        {
            resolveRoundLoss();
        }
    }

    /**
     * Handles a player round win by updating bank, win count, outcome, and state.
     */
    private void resolveRoundWin()
    {
        final int oldBank = myBankBalance;
        myBankBalance += myCurrentBet;
        myPcs.firePropertyChange(PROPERTY_BANK, oldBank, myBankBalance);

        final int oldWins = myPlayerWins;
        myPlayerWins++;
        setRoundOutcome(RoundOutcome.PLAYER_WIN);
        myPcs.firePropertyChange(PROPERTY_WINS, oldWins, myPlayerWins);
        setGameState(GameState.ROUND_OVER);
    }

    /**
     * Handles a house round win by updating bank, win count, outcome, and state.
     */
    private void resolveRoundLoss()
    {
        final int oldBank = myBankBalance;
        myBankBalance -= myCurrentBet;
        myPcs.firePropertyChange(PROPERTY_BANK, oldBank, myBankBalance);

        final int oldWins = myHouseWins;
        myHouseWins++;
        setRoundOutcome(RoundOutcome.HOUSE_WIN);
        myPcs.firePropertyChange(PROPERTY_WINS, oldWins, myHouseWins);

        if (myBankBalance == 0)
        {
            setGameState(GameState.GAME_OVER);
        }
        else
        {
            setGameState(GameState.ROUND_OVER);
        }
    }

    /**
     * Prepares the model for the next round while keeping bank and win totals.
     */
    public void playAgain()
    {
        if (myGameState != GameState.ROUND_OVER)
        {
            throw new IllegalStateException("Cannot play again until the current round ends.");
        }
        clearRoundFields();
        setGameState(GameState.READY_TO_ROLL);
    }

    /**
     * Resets the entire game back to initial default values.
     */
    public void resetGame()
    {
        clearRoundFields();

        final int oldBank = myBankBalance;
        myBankBalance = 0;
        myPcs.firePropertyChange(PROPERTY_BANK, oldBank, myBankBalance);

        final int oldPlayerWins = myPlayerWins;
        myPlayerWins = 0;
        myHouseWins = 0;
        myPcs.firePropertyChange(PROPERTY_WINS, oldPlayerWins, myPlayerWins);

        setGameState(GameState.NOT_STARTED);
    }

    /**
     * Clears per-round dice, point, bet, and outcome values.
     */
    private void clearRoundFields()
    {
        final int[] oldDice = {myDie1, myDie2};
        myDie1 = 0;
        myDie2 = 0;
        myPcs.firePropertyChange(PROPERTY_DICE, oldDice, new int[]{0, 0});

        final int oldPoint = myPoint;
        myPoint = 0;
        myPcs.firePropertyChange(PROPERTY_POINT, oldPoint, myPoint);

        final int oldBet = myCurrentBet;
        myCurrentBet = 0;
        myPcs.firePropertyChange(PROPERTY_BET, oldBet, myCurrentBet);

        setRoundOutcome(RoundOutcome.NONE);
    }

    /**
     * Updates the current game state and notifies listeners.
     *
     * @param theNewState the new game state
     */
    private void setGameState(final GameState theNewState)
    {
        final GameState oldState = myGameState;
        myGameState = theNewState;
        myPcs.firePropertyChange(PROPERTY_STATE, oldState, myGameState);
    }

    /**
     * Updates the current round outcome and notifies listeners.
     *
     * @param theNewOutcome the new round outcome
     */
    private void setRoundOutcome(final RoundOutcome theNewOutcome)
    {
        final RoundOutcome oldOutcome = myRoundOutcome;
        myRoundOutcome = theNewOutcome;
        myPcs.firePropertyChange(PROPERTY_OUTCOME, oldOutcome, myRoundOutcome);
    }

    /**
     * Returns the current game state.
     *
     * @return current GameState
     */
    public GameState getGameState()
    {
        return myGameState;
    }

    /**
     * Returns the current round outcome.
     *
     * @return current RoundOutcome
     */
    public RoundOutcome getRoundOutcome()
    {
        return myRoundOutcome;
    }

    /**
     * Returns the first die value.
     *
     * @return die 1 value
     */
    public int getDie1()
    {
        return myDie1;
    }

    /**
     * Returns the second die value.
     *
     * @return die 2 value
     */
    public int getDie2()
    {
        return myDie2;
    }

    /**
     * Returns the sum of both dice.
     *
     * @return roll total
     */
    public int getRollTotal()
    {
        return myDie1 + myDie2;
    }

    /**
     * Returns the current point value.
     *
     * @return current point, or 0 if unset
     */
    public int getPoint()
    {
        return myPoint;
    }

    /**
     * Returns the current bank balance.
     *
     * @return bank balance in dollars
     */
    public int getBankBalance()
    {
        return myBankBalance;
    }

    /**
     * Returns the current bet amount.
     *
     * @return current bet in dollars
     */
    public int getCurrentBet()
    {
        return myCurrentBet;
    }

    /**
     * Returns the number of rounds won by the player.
     *
     * @return player win count
     */
    public int getPlayerWins()
    {
        return myPlayerWins;
    }

    /**
     * Returns the number of rounds won by the house.
     *
     * @return house win count
     */
    public int getHouseWins()
    {
        return myHouseWins;
    }
}