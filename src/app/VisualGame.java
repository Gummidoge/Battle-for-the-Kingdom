package app;

import exception.InvalidActionException;
import exception.InvalidMoveException;
import model.Archer;
import model.Battlefield;
import model.Character;
import model.Coordinate;
import model.Item;
import model.Mage;
import model.ObstacleTile;
import model.Player;
import model.Warrior;
import service.GameManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Standalone Swing interface: every action calls the project's real GameManager. */
public final class VisualGame extends JFrame {
    private enum Mode { SELECT, MOVE, ATTACK, SPECIAL_TARGET, TRANSFER }
    private final JButton[][] tiles = new JButton[8][8];
    private final JLabel selectedPortrait = new JLabel("", SwingConstants.CENTER);
    private final JLabel detail = new JLabel("<html>Choose a character to begin.</html>");
    private final JLabel turnLabel = new JLabel("Player 1's turn");
    private final JTextArea log = new JTextArea(5, 24);
    private final Map<String, BufferedImage> portraits = new HashMap<>();
    private final List<Character> roster = new ArrayList<>();
    private GameManager game;
    private Mode mode = Mode.SELECT;
    private boolean victoryShown = false;

    public VisualGame() {
        super("Battle for the Kingdom — Illustrated Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(930, 740));
        setSize(1120, 835);
        setLocationRelativeTo(null);
        loadPortraits();
        buildUI();
        newGame();
    }

    /** Resources remain plain PNG files; no external UI framework required. */
    private void loadPortraits() {
        for (int side = 1; side <= 2; side++) {
            for (String type : new String[] {"warrior", "archer", "mage"}) {
                String key = "p" + side + "-" + type;
                try {
                    File file = new File("assets/characters/" + key + ".png");
                    portraits.put(key, ImageIO.read(file));
                } catch (IOException ex) {
                    System.err.println("Portrait unavailable: " + key + " (" + ex.getMessage() + ")");
                }
            }
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(18, 12));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(new Color(16, 24, 37));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel heading = new JLabel("⚔  BATTLE FOR THE KINGDOM");
        heading.setForeground(new Color(240, 212, 150));
        heading.setFont(new Font("Serif", Font.BOLD, 28));
        top.add(heading, BorderLayout.WEST);
        turnLabel.setForeground(new Color(168, 212, 250));
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        top.add(turnLabel, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(8, 8, 2, 2));
        board.setBackground(new Color(59, 75, 90));
        board.setBorder(new EmptyBorder(6, 6, 6, 6));
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                final int row = r, col = c;
                JButton b = new JButton();
                b.setFocusPainted(false);
                b.setMargin(new Insets(1, 1, 1, 1));
                b.setOpaque(true);
                b.setContentAreaFilled(true);
                b.setBorder(BorderFactory.createLineBorder(new Color(79, 105, 119), 1));
                b.addActionListener(e -> onTile(row, col));
                tiles[r][c] = b;
                board.add(b);
            }
        }
        JPanel boardPanel = new JPanel(new BorderLayout());
        boardPanel.setOpaque(false);
        boardPanel.add(board, BorderLayout.CENTER);
        JLabel key = new JLabel("BLUE = Player 1    •    RED = Player 2    •    Select a unit, choose an action, then click a tile", SwingConstants.CENTER);
        key.setForeground(new Color(194, 205, 215));
        key.setBorder(new EmptyBorder(10, 0, 0, 0));
        boardPanel.add(key, BorderLayout.SOUTH);
        root.add(boardPanel, BorderLayout.CENTER);

        JPanel side = new JPanel(new BorderLayout(8, 10));
        side.setPreferredSize(new Dimension(286, 0));
        side.setBackground(new Color(34, 48, 64));
        side.setBorder(new EmptyBorder(12, 12, 12, 12));
        selectedPortrait.setPreferredSize(new Dimension(265, 245));
        side.add(selectedPortrait, BorderLayout.NORTH);
        JPanel operations = new JPanel(new BorderLayout(6, 10));
        operations.setOpaque(false);
        detail.setForeground(Color.WHITE);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 13));
        operations.add(detail, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(4, 2, 7, 7));
        actions.setOpaque(false);
        addButton(actions, "Move", () -> chooseMode(Mode.MOVE));
        addButton(actions, "Attack", () -> chooseMode(Mode.ATTACK));
        addButton(actions, "Special", this::special);
        addButton(actions, "Defend", () -> perform(() -> game.defend(), "Defending."));
        addButton(actions, "Potion", this::potion);
        addButton(actions, "Transfer", () -> chooseMode(Mode.TRANSFER));
        addButton(actions, "End turn", this::endTurn);
        addButton(actions, "New game", this::newGame);
        operations.add(actions, BorderLayout.CENTER);
        side.add(operations, BorderLayout.CENTER);
        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setBackground(new Color(19, 30, 45));
        log.setForeground(new Color(219, 235, 243));
        log.setFont(new Font("SansSerif", Font.PLAIN, 12));
        side.add(new JScrollPane(log), BorderLayout.SOUTH);
        root.add(side, BorderLayout.EAST);
    }

    private void addButton(JPanel panel, String label, Runnable action) {
        // Paint our own background: macOS Aqua ignores JButton.setBackground().
        JButton button = new JButton(label) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = Boolean.TRUE.equals(getClientProperty("hover"));
                g.setColor(hover ? new Color(90, 131, 177) : new Color(54, 84, 119));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.setColor(new Color(153, 188, 218));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                button.putClientProperty("hover", true); button.repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                button.putClientProperty("hover", false); button.repaint();
            }
        });
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    private void newGame() {
        Player p1 = new Player(1), p2 = new Player(2);
        p1.addCharacter(new Warrior(p1)); p1.addCharacter(new Archer(p1)); p1.addCharacter(new Mage(p1));
        p2.addCharacter(new Warrior(p2)); p2.addCharacter(new Archer(p2)); p2.addCharacter(new Mage(p2));
        Battlefield board = new Battlefield(8, 8);
        board.setTile(new Coordinate(2, 3), new ObstacleTile());
        board.setTile(new Coordinate(4, 4), new ObstacleTile());
        game = new GameManager(p1, p2, board);
        roster.clear(); roster.addAll(p1.getCharacters()); roster.addAll(p2.getCharacters());
        victoryShown = false;
        mode = Mode.SELECT;
        log.setText("");
        note("New battle! Click one of your blue characters to select it.");
        refresh();
    }

    private String keyFor(Character c) {
        return "p" + c.getOwnerNumber() + "-" + c.getName().toLowerCase();
    }

    private void refresh() {
        turnLabel.setText(game.isGameOver() ? "GAME OVER" : "Player " + game.getCurrentPlayer().getNumber() + "'s turn");
        turnLabel.setForeground(game.getCurrentPlayer().getNumber() == 1 ? new Color(146, 206, 255) : new Color(255, 166, 168));
        Character selected = game.getActiveCharacter();
        for (int row = 0; row < 8; row++) for (int col = 0; col < 8; col++) {
            JButton tile = tiles[row][col];
            Coordinate pos = new Coordinate(row, col);
            boolean obstacle = !game.getBattlefield().isTraversable(pos);
            tile.setBackground(obstacle ? new Color(82, 73, 75) : ((row + col) % 2 == 0 ? new Color(66, 94, 103) : new Color(45, 73, 84)));
            tile.setIcon(null);
            tile.setText(obstacle ? "◆" : "");
            tile.setForeground(new Color(178, 143, 116));
            tile.setToolTipText("(" + row + ", " + col + ")" + (obstacle ? " — rock" : ""));
            Character occupant = characterAt(row, col);
            if (occupant != null) {
                BufferedImage portrait = portraits.get(keyFor(occupant));
                if (portrait != null) {
                    tile.setIcon(new ImageIcon(portrait.getScaledInstance(63, 60, Image.SCALE_SMOOTH)));
                    tile.setText("");
                } else {
                    tile.setText(occupant.getName().substring(0, 1));
                    tile.setForeground(occupant.getOwnerNumber() == 1 ? Color.CYAN : Color.PINK);
                }
                tile.setToolTipText("P" + occupant.getOwnerNumber() + " " + occupant.getName() + ": " + occupant.getCurrentHealth() + " HP");
            }
            boolean highlighted = selected != null && selected.getPosition() != null
                    && selected.getPosition().getRow() == row && selected.getPosition().getCol() == col;
            tile.setBorder(BorderFactory.createLineBorder(highlighted ? new Color(255, 220, 123) : new Color(87, 112, 122), highlighted ? 4 : 1));
        }
        if (selected == null) {
            selectedPortrait.setIcon(null);
            selectedPortrait.setText("Select a character on the battlefield");
            selectedPortrait.setForeground(Color.WHITE);
            detail.setText("<html>Choose a living character on your team.<br>Then choose an action.</html>");
        } else {
            BufferedImage art = portraits.get(keyFor(selected));
            selectedPortrait.setIcon(art == null ? null : new ImageIcon(art.getScaledInstance(215, 220, Image.SCALE_SMOOTH)));
            selectedPortrait.setText(art == null ? selected.getName() : "");
            String extra = selected instanceof Archer ? "Power Shot cooldown: " + ((Archer) selected).getPowerShotCooldown()
                    : selected instanceof Mage ? "Healing charges: " + ((Mage) selected).getHealCharge()
                    : "Shield: " + (((Warrior) selected).isShielded() ? "active" : "inactive");
            detail.setText("<html><b>Player " + selected.getOwnerNumber() + " — " + selected.getName() + "</b><br>"
                    + "HP: " + selected.getCurrentHealth() + "/" + selected.getMaximumHealth() + "<br>"
                    + "Range: " + selected.getAttackRange() + " | Damage: " + selected.getAttackStrength() + "<br>"
                    + extra + "<br>Items: " + selected.getInventory().getItemCount() + "</html>");
        }
        if (game.isGameOver() && !victoryShown) {
            victoryShown = true;
            int winner = game.getPlayers().get(0).hasLost() ? 2 : 1;
            note("PLAYER " + winner + " WINS!");
            JOptionPane.showMessageDialog(this, "Player " + winner + " wins!", "Victory", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Character characterAt(int r, int c) {
        for (Character unit : roster) {
            if (!unit.isEliminated() && unit.getPosition() != null
                    && unit.getPosition().getRow() == r && unit.getPosition().getCol() == c) return unit;
        }
        return null;
    }

    private void onTile(int row, int col) {
        if (game.isGameOver()) return;
        Character target = characterAt(row, col);
        try {
            switch (mode) {
                case SELECT:
                    if (target == null || !game.selectCharacter(target)) note("Select one of your living units.");
                    else note("Selected P" + target.getOwnerNumber() + " " + target.getName() + ".");
                    break;
                case MOVE:
                    game.moveActiveCharacter(new Coordinate(row, col));
                    note("Moved to (" + row + ", " + col + ").");
                    mode = Mode.SELECT;
                    break;
                case ATTACK:
                    if (target == null) { note("Click an enemy character to attack."); break; }
                    int before = target.getCurrentHealth();
                    game.attack(target);
                    note("Attack hit " + target.getName() + " for " + (before - target.getCurrentHealth()) + " HP.");
                    mode = Mode.SELECT;
                    break;
                case SPECIAL_TARGET:
                    if (target == null) { note("Click a target character."); break; }
                    game.useSpecialAbility(target);
                    note(game.getActiveCharacter().getName() + " used its special ability.");
                    mode = Mode.SELECT;
                    break;
                case TRANSFER:
                    if (target == null) { note("Click a friendly adjacent character."); break; }
                    Character selected = game.getActiveCharacter();
                    if (selected == null || selected.getInventory().getItems().isEmpty()) {
                        note("Selected character has no items to transfer."); break;
                    }
                    Item item = selected.getInventory().getItems().get(0);
                    game.transferItem(target, item);
                    note("Transferred " + item.getName() + " to " + target.getName() + ".");
                    mode = Mode.SELECT;
                    break;
            }
        } catch (InvalidMoveException | InvalidActionException | IllegalArgumentException ex) {
            note("Invalid action: " + ex.getMessage());
        }
        refresh();
    }

    private void chooseMode(Mode next) {
        if (game.getActiveCharacter() == null) { note("Select one of your characters first."); return; }
        mode = next;
        note(next == Mode.MOVE ? "Click the square to move to." : next == Mode.ATTACK ? "Click an enemy to attack."
                : "Click an adjacent friendly character to transfer your first item.");
    }

    private void special() {
        Character c = game.getActiveCharacter();
        if (c == null) { note("Select a character first."); return; }
        if (c instanceof Warrior) perform(() -> game.useSpecialAbility(null), "Warrior Shield activated.");
        else { mode = Mode.SPECIAL_TARGET; note(c instanceof Archer ? "Click an enemy for Power Shot." : "Click a friendly unit to Heal."); }
    }

    private void potion() {
        Character c = game.getActiveCharacter();
        if (c == null || c.getInventory().getItems().isEmpty()) { note("No active character with a potion."); return; }
        Item potion = c.getInventory().getItems().get(0);
        perform(() -> game.useItem(potion), "Used " + potion.getName() + ".");
    }

    private interface CheckedAction { void run() throws InvalidActionException; }
    private void perform(CheckedAction action, String success) {
        try { action.run(); note(success); mode = Mode.SELECT; }
        catch (InvalidActionException ex) { note("Invalid action: " + ex.getMessage()); }
        refresh();
    }

    private void endTurn() {
        if (game.isGameOver()) return;
        game.endTurn();
        mode = Mode.SELECT;
        note("Player " + game.getCurrentPlayer().getNumber() + "'s turn.");
        refresh();
    }

    private void note(String message) { log.append(message + "\n"); log.setCaretPosition(log.getDocument().getLength()); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VisualGame().setVisible(true));
    }
}
