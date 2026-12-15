package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for CrapsModel using JUnit 5.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public final class CrapsModelTest
{

    /** Standard starting bank balance of $100. */
    private static final int BANK_100 = 100;

    /** Starting bank balance of $500. */
    private static final int BANK_500 = 500;

    /** Starting bank balance of $50. */
    private static final int BANK_50 = 50;

    /** Standard bet amount of $25. */
    private static final int BET_25 = 25;

    /** Bet amount of $30. */
    private static final int BET_30 = 30;

    /** Bet amount of $20. */
    private static final int BET_20 = 20;

    /** Negative test value. */
    private static final int NEGATIVE_TEN = -10;

    /** Negative bank test value. */
    private static final int NEGATIVE_FIFTY = -50;

    /** Bet exceeding a $100 bank. */
    private static final int OVER_BANK_BET = 101;

    /** Minimum valid roll total for two six-sided dice. */
    private static final int MIN_TOTAL = 2;

    /** Maximum valid roll total for two six-sided dice. */
    private static final int MAX_TOTAL = 12;

    /** Die value 3. */
    private static final int DIE_THREE = 3;

    /** Die value 4. */
    private static final int DIE_FOUR = 4;

    /** Die value 5. */
    private static final int DIE_FIVE = 5;

    /** Die value 6. */
    private static final int DIE_SIX = 6;

    /** Come-out natural roll of 7. */
    private static final int ROLL_SEVEN = 7;

    /** Point value of 6. */
    private static final int POINT_SIX = 6;

    /** Expected bank balance of $125 after winning a $25 bet on $100. */
    private static final int BANK_125 = 125;

    /** Expected bank balance of $120 after winning a $20 bet on $100. */
    private static final int BANK_120 = 120;

    /** Expected bank balance of $70 after losing $30 on $100. */
    private static final int BANK_70 = 70;

    /** Test fixture model instance. */
    private CrapsModel myModel;

    /**
     * Initializes a fresh CrapsModel before each test.
     */
    @BeforeEach
    public void setUp()
    {
        myModel = new CrapsModel();
    }

    /**
     * Tests that a newly constructed model starts with default zeroed values.
     */
    @Test
    public void testInitialState()
    {
        assertEquals(GameState.NOT_STARTED, myModel.getGameState(),
                "Initial state should be NOT_STARTED");
        assertEquals(RoundOutcome.NONE, myModel.getRoundOutcome(),
                "Initial outcome should be NONE");
        assertEquals(0, myModel.getBankBalance(), "Initial bank should be 0");
        assertEquals(0, myModel.getCurrentBet(), "Initial bet should be 0");
        assertEquals(0, myModel.getPoint(), "Initial point should be 0");
        assertEquals(0, myModel.getPlayerWins(), "Initial player wins should be 0");
        assertEquals(0, myModel.getHouseWins(), "Initial house wins should be 0");
    }

    /**
     * Tests starting bank validation and zero bank immediate game over.
     */
    @Test
    public void testStartingBankValidation()
    {
        myModel.startGame();
        assertEquals(GameState.AWAITING_BANK, myModel.getGameState(),
                "State should be AWAITING_BANK after starting game");
        assertThrows(IllegalArgumentException.class,
                () -> myModel.setStartingBank(NEGATIVE_FIFTY),
                "Negative starting bank should throw IllegalArgumentException");

        myModel.setStartingBank(BANK_500);
        assertEquals(BANK_500, myModel.getBankBalance(), "Bank balance should be 500");
        assertEquals(GameState.READY_TO_ROLL, myModel.getGameState(),
                "State should be READY_TO_ROLL after setting positive bank");

        final CrapsModel zeroBankModel = new CrapsModel();
        zeroBankModel.startGame();
        zeroBankModel.setStartingBank(0);
        assertEquals(GameState.GAME_OVER, zeroBankModel.getGameState(),
                "Starting with $0 bank should immediately end game");
    }

    /**
     * Tests bet validation bounds against zero, negative, and over bank values.
     */
    @Test
    public void testBettingValidation()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);

        assertThrows(IllegalArgumentException.class, () -> myModel.setBet(0),
                "Zero bet should throw IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> myModel.setBet(NEGATIVE_TEN),
                "Negative bet should throw IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> myModel.setBet(OVER_BANK_BET),
                "Bet greater than bank balance should throw IllegalArgumentException");
    }

    /**
     * Tests that random no-argument die rolls produce totals within valid 2-12 bounds.
     */
    @Test
    public void testRandomDiceRoll()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);
        myModel.setBet(BET_20);

        myModel.rollDice();

        final int total = myModel.getRollTotal();
        assertTrue(total >= MIN_TOTAL && total <= MAX_TOTAL,
                "Roll total should be between 2 and 12");
    }

    /**
     * Tests winning immediately on a roll of 7.
     */
    @Test
    public void testComeOutWin()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);
        myModel.setBet(BET_25);

        myModel.rollDice(DIE_THREE, DIE_FOUR);

        assertEquals(ROLL_SEVEN, myModel.getRollTotal(), "Roll total should be 7");
        assertEquals(RoundOutcome.PLAYER_WIN, myModel.getRoundOutcome(),
                "Outcome should be PLAYER_WIN on come-out 7");
        assertEquals(GameState.ROUND_OVER, myModel.getGameState(),
                "State should be ROUND_OVER after come-out win");
        assertEquals(1, myModel.getPlayerWins(), "Player wins should increment to 1");
        assertEquals(BANK_125, myModel.getBankBalance(), "Bank should increase to 125");
    }

    /**
     * Tests losing immediately on a craps roll of 2.
     */
    @Test
    public void testComeOutLoss()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);
        myModel.setBet(BET_30);

        myModel.rollDice(1, 1);

        assertEquals(RoundOutcome.HOUSE_WIN, myModel.getRoundOutcome(),
                "Outcome should be HOUSE_WIN on come-out 2");
        assertEquals(GameState.ROUND_OVER, myModel.getGameState(),
                "State should be ROUND_OVER after come-out loss");
        assertEquals(1, myModel.getHouseWins(), "House wins should increment to 1");
        assertEquals(BANK_70, myModel.getBankBalance(), "Bank should decrease to 70");
    }

    /**
     * Tests establishing a point, hitting the point to win, and rolling 7 to lose.
     */
    @Test
    public void testPointWinAndLoss()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);
        myModel.setBet(BET_20);

        myModel.rollDice(2, DIE_FOUR);
        assertEquals(POINT_SIX, myModel.getPoint(), "Point should be set to 6");
        assertEquals(GameState.IN_PROGRESS, myModel.getGameState(),
                "State should be IN_PROGRESS after point is established");

        myModel.rollDice(DIE_THREE, DIE_FIVE);
        assertEquals(GameState.IN_PROGRESS, myModel.getGameState(),
                "Neutral roll should keep round IN_PROGRESS");

        myModel.rollDice(1, DIE_FIVE);
        assertEquals(RoundOutcome.PLAYER_WIN, myModel.getRoundOutcome(),
                "Hitting point should result in PLAYER_WIN");
        assertEquals(BANK_120, myModel.getBankBalance(), "Bank should increase to 120");

        myModel.playAgain();
        myModel.setBet(BANK_50);
        myModel.rollDice(DIE_FOUR, DIE_FIVE);
        myModel.rollDice(DIE_FOUR, DIE_THREE);
        assertEquals(RoundOutcome.HOUSE_WIN, myModel.getRoundOutcome(),
                "Rolling 7 during point phase should result in HOUSE_WIN");
        assertEquals(BANK_70, myModel.getBankBalance(), "Bank should drop to 70");
    }

    /**
     * Tests that losing the entire bank transitions the game to GAME_OVER.
     */
    @Test
    public void testBankDepletionGameOver()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_50);
        myModel.setBet(BANK_50);

        myModel.rollDice(DIE_SIX, DIE_SIX);

        assertEquals(0, myModel.getBankBalance(), "Bank balance should be 0");
        assertEquals(RoundOutcome.HOUSE_WIN, myModel.getRoundOutcome(),
                "Outcome should be HOUSE_WIN on come-out 12");
        assertEquals(GameState.GAME_OVER, myModel.getGameState(),
                "State should be GAME_OVER when bank hits 0");
    }

    /**
     * Tests preparing a new round with playAgain and full reset with resetGame.
     */
    @Test
    public void testPlayAgainAndReset()
    {
        myModel.startGame();
        myModel.setStartingBank(BANK_100);
        myModel.setBet(BET_25);
        myModel.rollDice(DIE_FOUR, DIE_THREE);

        myModel.playAgain();
        assertEquals(GameState.READY_TO_ROLL, myModel.getGameState(),
                "State should be READY_TO_ROLL after playAgain");
        assertEquals(0, myModel.getPoint(), "Point should reset to 0 after playAgain");
        assertEquals(0, myModel.getCurrentBet(), "Bet should reset to 0 after playAgain");
        assertEquals(BANK_125, myModel.getBankBalance(), "Bank should remain 125");
        assertEquals(1, myModel.getPlayerWins(), "Player wins should remain 1");

        myModel.resetGame();
        assertEquals(GameState.NOT_STARTED, myModel.getGameState(),
                "State should return to NOT_STARTED after resetGame");
        assertEquals(0, myModel.getBankBalance(), "Bank should reset to 0");
        assertEquals(0, myModel.getPlayerWins(), "Player wins should reset to 0");
        assertEquals(0, myModel.getHouseWins(), "House wins should reset to 0");
    }
}