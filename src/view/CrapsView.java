package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import model.CrapsModel;
import model.GameState;
import model.RoundOutcome;

/**
 * Main Swing GUI window for the Game of Craps.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public class CrapsView extends JFrame implements PropertyChangeListener
{

    /** Chip increments for adding to the current bet. */
    private static final int[] BET_INCREMENTS = {1, 5, 10, 50, 100, 500};

    /** Reference to the Craps game model. */
    private final CrapsModel myModel;

    /** Audio player for dice roll and outcome sound effects. */
    private final SoundPlayer mySoundPlayer;

    /** Menu item to start a game. */
    private JMenuItem myStartItem;

    /** Menu item to reset the game. */
    private JMenuItem myResetItem;

    /** Menu item to exit the application. */
    private JMenuItem myExitItem;

    /** Button to roll the dice. */
    private JButton myRollButton;

    /** Read-only text field showing the current point. */
    private JTextField myPointField;

    /** Label showing the outcome of the round. */
    private JLabel myStatusLabel;

    /** Button to start the next round. */
    private JButton myPlayAgainButton;

    /** Panel displaying the visual dice. */
    private DiceTablePanel myDiceTable;

    /** Read-only text field showing the roll total. */
    private JTextField myTotalField;

    /** Read-only text field showing player wins. */
    private JTextField myPlayerWinsField;

    /** Read-only text field showing house wins. */
    private JTextField myHouseWinsField;

    /** Text field for entering and viewing the bank balance. */
    private JTextField myBankField;

    /** Button to confirm the starting bank balance. */
    private JButton mySetBankButton;

    /** Text field for entering and viewing the current bet. */
    private JTextField myBetField;

    /** Array of chip buttons for incrementing the bet. */
    private JButton[] myBetChipButtons;

    /**
     * Constructs the main Craps GUI window and connects it to the model.
     *
     * @param theModel the Craps game model
     */
    public CrapsView(final CrapsModel theModel)
    {
        super("Game Of Craps");
        myModel = theModel;
        mySoundPlayer = new SoundPlayer();

        setupMenuBar();
        setupLayout();
        setupListeners();

        myModel.addPropertyChangeListener(this);
        updateControlsForState(myModel.getGameState());

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(final WindowEvent theEvent)
            {
                confirmExit();
            }
        });

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * Builds and attaches the menu bar with Game and Help menus.
     */
    private void setupMenuBar()
    {
        final JMenuBar menuBar = new JMenuBar();

        // Game Menu
        final JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);

        myStartItem = new JMenuItem("Start");
        myStartItem.setMnemonic(KeyEvent.VK_S);
        myStartItem.setAccelerator(KeyStroke.getKeyStroke
                (KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));

        myResetItem = new JMenuItem("Reset Game");
        myResetItem.setMnemonic(KeyEvent.VK_R);
        myResetItem.setAccelerator(KeyStroke.getKeyStroke
                (KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));

        myExitItem = new JMenuItem("Exit");
        myExitItem.setMnemonic(KeyEvent.VK_X);
        myExitItem.setAccelerator(KeyStroke.getKeyStroke
                (KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));

        gameMenu.add(myStartItem);
        gameMenu.add(myResetItem);
        gameMenu.addSeparator();
        gameMenu.add(myExitItem);

        // Help Menu
        final JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        final JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setMnemonic(KeyEvent.VK_I);
        aboutItem.setAccelerator(KeyStroke.getKeyStroke(
                KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
        aboutItem.addActionListener(e -> showAboutDialog());

        final JMenuItem rulesItem = new JMenuItem("Rules");
        rulesItem.setMnemonic(KeyEvent.VK_U);
        rulesItem.setAccelerator(KeyStroke.getKeyStroke
                (KeyEvent.VK_U, InputEvent.CTRL_DOWN_MASK));
        rulesItem.addActionListener(e -> showRulesDialog());

        final JMenuItem shortcutsItem = new JMenuItem("Shortcut");
        shortcutsItem.setMnemonic(KeyEvent.VK_K);
        shortcutsItem.addActionListener(e -> showShortcutsDialog());

        helpMenu.add(aboutItem);
        helpMenu.add(rulesItem);
        helpMenu.add(shortcutsItem);

        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    /**
     * Arranges the left, center, and right panels inside the frame.
     */
    private void setupLayout()
    {
        final JPanel mainPanel = new JPanel(new BorderLayout(20, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        mainPanel.add(buildLeftPanel(), BorderLayout.WEST);
        mainPanel.add(buildCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(buildRightPanel(), BorderLayout.EAST);

        setContentPane(mainPanel);
    }

    /**
     * Builds the left panel containing Roll Dice, Point, Win Totals, and Play Again.
     *
     * @return the left control panel
     */
    @SuppressWarnings("checkstyle:MagicNumber")
    private JPanel buildLeftPanel()
    {
        final JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        myRollButton = new JButton("Roll Dice");
        myRollButton.setMnemonic(KeyEvent.VK_D);
        myRollButton.setPreferredSize(new Dimension(120, 32));
        myRollButton.setAlignmentX(CENTER_ALIGNMENT);

        final JPanel pointPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        pointPanel.add(new JLabel("Point:"));
        myPointField = createReadOnlyField(4);
        pointPanel.add(myPointField);

        final JPanel winsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        winsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(102, 204, 102), 2),
                "Win Totals"));
        winsPanel.add(new JLabel("Player Win Total:"));
        myPlayerWinsField = createReadOnlyField(4);
        myPlayerWinsField.setText("0");
        winsPanel.add(myPlayerWinsField);

        winsPanel.add(new JLabel("House Win Total:"));
        myHouseWinsField = createReadOnlyField(4);
        myHouseWinsField.setText("0");
        winsPanel.add(myHouseWinsField);

        myPlayAgainButton = new JButton("Play Again");
        myPlayAgainButton.setMnemonic(KeyEvent.VK_P);
        myPlayAgainButton.setPreferredSize(new Dimension(120, 32));
        myPlayAgainButton.setAlignmentX(CENTER_ALIGNMENT);

        leftPanel.add(myRollButton);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(pointPanel);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(winsPanel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(myPlayAgainButton);

        return leftPanel;
    }

    /**
     * Builds the center panel containing the dice display, roll total, and outcome status.
     *
     * @return the center panel
     */
    private JPanel buildCenterPanel()
    {
        final JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        final JLabel rollHeader = new JLabel("Current Roll");
        rollHeader.setAlignmentX(CENTER_ALIGNMENT);

        myDiceTable = new DiceTablePanel();
        myDiceTable.setAlignmentX(CENTER_ALIGNMENT);

        final JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        totalPanel.add(new JLabel("Total:"));
        myTotalField = createReadOnlyField(4);
        totalPanel.add(myTotalField);

        myStatusLabel = new JLabel(" ");
        myStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        myStatusLabel.setAlignmentX(CENTER_ALIGNMENT);

        centerPanel.add(rollHeader);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(myDiceTable);
        centerPanel.add(totalPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(myStatusLabel);

        return centerPanel;
    }

    /**
     * Builds the right panel containing Bank and Bet controls.
     *
     * @return the right panel
     */
    private JPanel buildRightPanel()
    {
        final JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        // Bank section
        final JPanel bankPanel = new JPanel();
        bankPanel.setLayout(new BoxLayout(bankPanel, BoxLayout.Y_AXIS));
        bankPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(102, 204, 102), 2),
                "Bank"));

        final JPanel bankRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bankRow.add(new JLabel("$"));
        myBankField = new JTextField(7);
        bankRow.add(myBankField);

        mySetBankButton = new JButton("Set Bank");
        mySetBankButton.setMnemonic(KeyEvent.VK_B);
        mySetBankButton.setAlignmentX(CENTER_ALIGNMENT);

        bankPanel.add(bankRow);
        bankPanel.add(mySetBankButton);

        // Bet section
        final JPanel betPanel = new JPanel();
        betPanel.setLayout(new BoxLayout(betPanel, BoxLayout.Y_AXIS));
        betPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(102, 204, 102), 2),
                "Bet"));

        final JPanel betRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        betRow.add(new JLabel("$"));
        myBetField = new JTextField(7);
        betRow.add(myBetField);
        betPanel.add(betRow);

        final JPanel chipsPanel = new JPanel(new GridLayout(BET_INCREMENTS.length, 1, 4, 4));
        myBetChipButtons = new JButton[BET_INCREMENTS.length];
        for (int i = 0; i < BET_INCREMENTS.length; i++)
        {
            final int amount = BET_INCREMENTS[i];
            final JButton chipBtn = new JButton("+$" + amount);
            chipBtn.addActionListener(e -> handleChipClick(amount));
            myBetChipButtons[i] = chipBtn;
            chipsPanel.add(chipBtn);
        }
        betPanel.add(chipsPanel);

        rightPanel.add(bankPanel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(betPanel);

        return rightPanel;
    }

    /**
     * Creates a centered, non-editable text field.
     *
     * @param theColumns the number of columns
     * @return the configured JTextField
     */
    private JTextField createReadOnlyField(final int theColumns)
    {
        final JTextField field = new JTextField(theColumns);
        field.setEditable(false);
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    /**
     * Attaches action listeners to menu items and buttons.
     */
    private void setupListeners()
    {
        myStartItem.addActionListener(e -> myModel.startGame());

        myResetItem.addActionListener(e ->
        {
            myModel.resetGame();
            myBankField.setText("");
            myBetField.setText("");
            myTotalField.setText("");
            myPointField.setText("");
            myStatusLabel.setText(" ");
        });

        myExitItem.addActionListener(e -> confirmExit());

        mySetBankButton.addActionListener(e -> handleSetBank());

        myRollButton.addActionListener(e -> handleRollAction());

        myPlayAgainButton.addActionListener(e ->
        {
            myModel.playAgain();
            myTotalField.setText("");
            myPointField.setText("");
            myBetField.setText("");
            myStatusLabel.setText(" ");
        });
    }

    /**
     * Validates and sets the starting bank balance in the model.
     */
    private void handleSetBank()
    {
        try
        {
            final int amount = Integer.parseInt(myBankField.getText().trim());
            myModel.setStartingBank(amount);
            if (amount == 0)
            {
                JOptionPane.showMessageDialog(this,
                        "Bank balance is $0. Please Reset!",
                        "Reset Please",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
        catch (final NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount for the bank.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
        catch (final IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Bank Amount",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Adds a chip increment to the current bet field and updates the model.
     *
     * @param theIncrement the dollar amount to add
     */
    private void handleChipClick(final int theIncrement)
    {
        try
        {
            final String text = myBetField.getText().trim();
            final int current = text.isEmpty() ? 0 : Integer.parseInt(text);
            final int updated = current + theIncrement;
            myModel.setBet(updated);
            myBetField.setText(String.valueOf(updated));
        }
        catch (final NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid bet first.",
                    "Invalid Bet!",
                    JOptionPane.ERROR_MESSAGE);
        }
        catch (final IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Bet Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Validates the bet on the roll and triggers a die roll in the model.
     */
    private void handleRollAction()
    {
        try
        {
            if (myModel.getGameState() == GameState.READY_TO_ROLL)
            {
                final int bet = Integer.parseInt(myBetField.getText().trim());
                myModel.setBet(bet);
            }
            myModel.rollDice();
        }
        catch (final NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid bet before rolling.",
                    "Invalid Bet",
                    JOptionPane.ERROR_MESSAGE);
        }
        catch (final IllegalArgumentException | IllegalStateException ex)
        {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Roll",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Updates the GUI components in response to model property changes.
     *
     * @param theEvent the property change event from the model
     */
    @Override
    public void propertyChange(final PropertyChangeEvent theEvent)
    {
        final String prop = theEvent.getPropertyName();

        if (CrapsModel.PROPERTY_DICE.equals(prop))
        {
            final int[] dice = (int[]) theEvent.getNewValue();
            myDiceTable.setDice(dice[0], dice[1]);
            if (dice[0] > 0 && dice[1] > 0)
            {
                myTotalField.setText(String.valueOf(dice[0] + dice[1]));
                mySoundPlayer.playRoll();
            }
            else
            {
                myTotalField.setText("");
            }
        }
        else if (CrapsModel.PROPERTY_POINT.equals(prop))
        {
            final int point = (int) theEvent.getNewValue();
            myPointField.setText(point > 0 ? String.valueOf(point) : "");
        }
        else if (CrapsModel.PROPERTY_BANK.equals(prop))
        {
            final int bank = (int) theEvent.getNewValue();
            myBankField.setText(String.valueOf(bank));
        }
        else if (CrapsModel.PROPERTY_BET.equals(prop))
        {
            final int bet = (int) theEvent.getNewValue();
            myBetField.setText(bet > 0 ? String.valueOf(bet) : "");
        }
        else if (CrapsModel.PROPERTY_WINS.equals(prop))
        {
            myPlayerWinsField.setText(String.valueOf(myModel.getPlayerWins()));
            myHouseWinsField.setText(String.valueOf(myModel.getHouseWins()));
        }
        else if (CrapsModel.PROPERTY_OUTCOME.equals(prop))
        {
            final RoundOutcome outcome = (RoundOutcome) theEvent.getNewValue();
            myStatusLabel.setText(outcome.getMessage().isEmpty() ? " " : outcome.getMessage());
            if (outcome == RoundOutcome.PLAYER_WIN)
            {
                mySoundPlayer.playWin();
            }
            else if (outcome == RoundOutcome.HOUSE_WIN)
            {
                mySoundPlayer.playLose();
            }
        }
        else if (CrapsModel.PROPERTY_STATE.equals(prop))
        {
            final GameState newState = (GameState) theEvent.getNewValue();
            updateControlsForState(newState);
            if (newState == GameState.GAME_OVER && myModel.getRoundOutcome() == RoundOutcome.HOUSE_WIN)
            {
                JOptionPane.showMessageDialog(this,
                        "You are out of money! Game Over.",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Enables and disables UI controls according to the current game state.
     *
     * @param theState the current game state
     */
    private void updateControlsForState(final GameState theState)
    {
        myStartItem.setEnabled(theState == GameState.NOT_STARTED);
        myResetItem.setEnabled(theState != GameState.NOT_STARTED);

        final boolean awaitingBank = theState == GameState.AWAITING_BANK;
        myBankField.setEditable(awaitingBank);
        myBankField.setEnabled(awaitingBank || theState != GameState.NOT_STARTED);
        mySetBankButton.setEnabled(awaitingBank);

        final boolean canBet = theState == GameState.READY_TO_ROLL;
        myBetField.setEditable(canBet);
        myBetField.setEnabled(canBet || theState == GameState.IN_PROGRESS);
        for (final JButton chip : myBetChipButtons)
        {
            chip.setEnabled(canBet);
        }

        final boolean canRoll = theState == GameState.READY_TO_ROLL || theState == GameState.IN_PROGRESS;
        myRollButton.setEnabled(canRoll);
        myDiceTable.setEnabled(canRoll);

        myPlayAgainButton.setEnabled(theState == GameState.ROUND_OVER);
    }

    /**
     * Prompts the user to confirm before closing the application window.
     */
    private void confirmExit()
    {
        final int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit the Game?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION)
        {
            dispose();
            System.exit(0);
        }
    }

    /**
     * Displays the About dialog with author and Java version information.
     */
    private void showAboutDialog()
    {
        final String javaVersion = System.getProperty("java.version");
        JOptionPane.showMessageDialog(this,
                "Game of Craps\n"
                        + "Author: Dakota\n"
                        + "Java Version: " + javaVersion,
                "About Game",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays the Rules of Craps dialog.
     */
    private void showRulesDialog()
    {
        final String rules = "Rules of Craps\n"
                + "1. Roll two dice.\n"
                + "2. First Roll\n"
                + "- 7 or 11: Player wins!\n"
                + "- 2, 3, or 12: House wins Player loses.\n"
                + "- 4, 5, 6, 8, 9, or 10 Sets your 'Point'.\n"
                + "3. Point Rolls\n"
                + "- Keep rolling until you hit your Point and win or roll a 7 and Lose.";
        JOptionPane.showMessageDialog(this, rules, "Craps Rules",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays the keyboard shortcuts dialog.
     */
    private void showShortcutsDialog()
    {
        final String shortcuts = "Keyboard Shortcuts:\n"
                + "Ctrl + S : Start Game\n"
                + "Ctrl + R : Reset Game\n"
                + "Ctrl + Q : Exit\n"
                + "Ctrl + I : About\n"
                + "Ctrl + U : Rules\n"
                + "Alt + B  : Set Bank\n"
                + "Alt + D  : Roll Dice\n"
                + "Alt + P  : Play Again";
        JOptionPane.showMessageDialog(this, shortcuts, "Shortcuts",
                JOptionPane.INFORMATION_MESSAGE);
    }
}