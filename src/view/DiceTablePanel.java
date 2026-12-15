package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Custom JPanel that draws two 6-sided dice.
 *
 * @author Dakota Johnson
 * @version Fall 2026
 */
public final class DiceTablePanel extends JPanel
{

    /** Width of the dice table panel. */
    private static final int PANEL_WIDTH = 220;

    /** Height of the dice table panel. */
    private static final int PANEL_HEIGHT = 110;

    /** Width and height of each die square. */
    private static final int DIE_SIZE = 70;

    /** Corner rounding arc diameter for each die. */
    private static final int ARC_SIZE = 16;

    /** Diameter of each pip dot on a die face. */
    private static final int PIP_SIZE = 12;

    /** Left die horizontal position. */
    private static final int DIE1_X = 25;

    /** Right die horizontal position. */
    private static final int DIE2_X = 125;

    /** Vertical position for both dice. */
    private static final int DIE_Y = 20;

    /** Pip offset for the left or top column/row. */
    private static final int PIP_LOW = 12;

    /** Pip offset for the center column/row. */
    private static final int PIP_MID = 29;

    /** Pip offset for the right or bottom column/row. */
    private static final int PIP_HIGH = 46;

    /** Stroke width for the die outline. */
    private static final int DIE_STROKE = 2;

    /** Border thickness around the table panel. */
    private static final int BORDER_WIDTH = 6;

    /** Red component of the felt table background color. */
    private static final int TABLE_RED = 150;

    /** Minimum valid die face value. */
    private static final int MIN_DIE = 1;

    /** Maximum valid die face value. */
    private static final int MAX_DIE = 6;

    /** Die face value 2. */
    private static final int FACE_TWO = 2;

    /** Die face value 3. */
    private static final int FACE_THREE = 3;

    /** Die face value 4. */
    private static final int FACE_FOUR = 4;

    /** Die face value 5. */
    private static final int FACE_FIVE = 5;

    /** Value of the first die. */
    private int myDie1;

    /** Value of the second die. */
    private int myDie2;

    /**
     * Constructs a die table panel with blank dice.
     */
    public DiceTablePanel()
    {
        super();
        myDie1 = 0;
        myDie2 = 0;
    }

    @Override
    public Dimension getPreferredSize()
    {
        return new Dimension(PANEL_WIDTH, PANEL_HEIGHT);
    }

    /**
     * Updates the values of both dice and repaints the panel.
     *
     * @param theDie1 value of the first die
     * @param theDie2 value of the second die
     */
    public void setDice(final int theDie1, final int theDie2)
    {
        myDie1 = theDie1;
        myDie2 = theDie2;
        repaint();
    }

    @Override
    protected void paintComponent(final Graphics theGraphics)
    {
        super.paintComponent(theGraphics);
        final Graphics2D g2 = (Graphics2D) theGraphics;
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(TABLE_RED, 0, 0));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(BORDER_WIDTH));
        g2.drawRect(0, 0, getWidth(), getHeight());

        drawDie(g2, DIE1_X, DIE_Y, myDie1);
        drawDie(g2, DIE2_X, DIE_Y, myDie2);
    }

    /**
     * Draws a single die face at the given coordinates.
     *
     * @param theG2 graphics context
     * @param theX top-left x-coordinate
     * @param theY top-left y-coordinate
     * @param theValue die face value (1-6), or 0 for blank
     */
    private void drawDie(final Graphics2D theG2,
                         final int theX,
                         final int theY,
                         final int theValue)
    {
        theG2.setColor(Color.WHITE);
        theG2.fillRoundRect(theX, theY, DIE_SIZE, DIE_SIZE, ARC_SIZE, ARC_SIZE);

        theG2.setColor(Color.DARK_GRAY);
        theG2.setStroke(new BasicStroke(DIE_STROKE));
        theG2.drawRoundRect(theX, theY, DIE_SIZE, DIE_SIZE, ARC_SIZE, ARC_SIZE);

        if (theValue >= MIN_DIE && theValue <= MAX_DIE)
        {
            theG2.setColor(Color.BLACK);
            final int left = theX + PIP_LOW;
            final int center = theX + PIP_MID;
            final int right = theX + PIP_HIGH;
            final int top = theY + PIP_LOW;
            final int middle = theY + PIP_MID;
            final int bottom = theY + PIP_HIGH;

            if (theValue == MIN_DIE || theValue == FACE_THREE || theValue == FACE_FIVE)
            {
                theG2.fillOval(center, middle, PIP_SIZE, PIP_SIZE);
            }
            if (theValue >= FACE_TWO)
            {
                theG2.fillOval(left, top, PIP_SIZE, PIP_SIZE);
                theG2.fillOval(right, bottom, PIP_SIZE, PIP_SIZE);
            }
            if (theValue >= FACE_FOUR)
            {
                theG2.fillOval(right, top, PIP_SIZE, PIP_SIZE);
                theG2.fillOval(left, bottom, PIP_SIZE, PIP_SIZE);
            }
            if (theValue == MAX_DIE)
            {
                theG2.fillOval(left, middle, PIP_SIZE, PIP_SIZE);
                theG2.fillOval(right, middle, PIP_SIZE, PIP_SIZE);
            }
        }
    }
}
