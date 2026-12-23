import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("3D Chess (4x4x4)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1080, 760);
            frame.setLayout(new BorderLayout());

            Board3D board = new Board3D();
            JLabel statusLabel = new JLabel("White's Turn", SwingConstants.CENTER);
            statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            statusLabel.setForeground(Color.WHITE);

            // Move History Sidebar
            DefaultListModel<String> historyModel = new DefaultListModel<>();
            JList<String> historyList = new JList<>(historyModel);
            historyList.setBackground(new Color(26, 30, 40));
            historyList.setForeground(new Color(220, 226, 238));
            historyList.setFont(new Font("Monospaced", Font.PLAIN, 13));
            historyList.setSelectionBackground(new Color(60, 120, 190));

            JScrollPane historyScroll = new JScrollPane(historyList);
            historyScroll.setPreferredSize(new Dimension(210, 0));
            historyScroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(50, 58, 72)));

            JPanel historyPanel = new JPanel(new BorderLayout());
            historyPanel.setBackground(new Color(26, 30, 40));
            JLabel historyTitle = new JLabel("Move History", SwingConstants.CENTER);
            historyTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
            historyTitle.setForeground(new Color(180, 195, 220));
            historyTitle.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            historyPanel.add(historyTitle, BorderLayout.NORTH);
            historyPanel.add(historyScroll, BorderLayout.CENTER);

            Runnable updateUI = () -> {
                if (board.isGameOver()) {
                    statusLabel.setText(board.getWinner() + " WINS! (King Captured)");
                    statusLabel.setForeground(new Color(255, 215, 70));
                } else {
                    String turn = (board.getCurrentTurn() == Piece.Color.WHITE) ? "White's Turn" : "Black's Turn";
                    if (board.isKingInCheck(board.getCurrentTurn())) {
                        statusLabel.setText(turn + " — CHECK!");
                        statusLabel.setForeground(new Color(255, 100, 100));
                    } else {
                        statusLabel.setText(turn);
                        statusLabel.setForeground(Color.WHITE);
                    }
                }

                historyModel.clear();
                for (String entry : board.getMoveHistory()) {
                    historyModel.addElement(entry);
                }
                if (!historyModel.isEmpty()) {
                    historyList.ensureIndexIsVisible(historyModel.size() - 1);
                }
            };

            Renderer3D renderer = new Renderer3D(board, updateUI);

            // Top HUD bar
            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setBackground(new Color(32, 37, 48));
            topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            controls.setOpaque(false);

            JComboBox<Board3D.Variant> variantBox = new JComboBox<>(Board3D.Variant.values());
            variantBox.addActionListener(e -> {
                Board3D.Variant v = (Board3D.Variant) variantBox.getSelectedItem();
                if (v != null) {
                    board.setVariant(v);
                    renderer.clearSelection();
                    updateUI.run();
                }
            });

            JCheckBox aiToggle = new JCheckBox("Play vs AI (Black)", true);
            aiToggle.setForeground(Color.LIGHT_GRAY);
            aiToggle.setOpaque(false);
            aiToggle.addActionListener(e -> renderer.setAiEnabled(aiToggle.isSelected()));

            JButton resetCamBtn = new JButton("Reset Camera");
            resetCamBtn.addActionListener(e -> renderer.resetCamera());

            JButton newGameBtn = new JButton("New Game");
            newGameBtn.addActionListener(e -> {
                board.reset();
                renderer.clearSelection();
                updateUI.run();
            });

            controls.add(variantBox);
            controls.add(aiToggle);
            controls.add(resetCamBtn);
            controls.add(newGameBtn);

            topBar.add(statusLabel, BorderLayout.WEST);
            topBar.add(controls, BorderLayout.EAST);

            // Bottom instructions bar
            JLabel helpLabel = new JLabel(
                "Drag to rotate 3D board  |  Scroll to zoom  |  Blue = Last Move  |  Green = Move  |  Red = Capture",
                SwingConstants.CENTER
            );
            helpLabel.setForeground(new Color(170, 180, 195));
            helpLabel.setOpaque(true);
            helpLabel.setBackground(new Color(28, 32, 42));
            helpLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

            frame.add(topBar, BorderLayout.NORTH);
            frame.add(renderer, BorderLayout.CENTER);
            frame.add(historyPanel, BorderLayout.EAST);
            frame.add(helpLabel, BorderLayout.SOUTH);

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
