package com.sample;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class CartoonGUI extends JFrame {

    private CartoonController controller;

    private ResourceBundle texts;

    private JLabel titleLabel;
    private JLabel questionLabel;
    private JScrollPane questionScrollPane;
    private JLabel statusLabel;

    private JButton yesButton;
    private JButton noButton;

    public CartoonGUI() {

        controller = new CartoonController();

        texts = ResourceBundle.getBundle("data.questions");

        setTitle("Cartoon Expert System");

        setSize(650, 400);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();

        refreshQuestion();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                controller.close();
            }
        });
    }

    private void createInterface() {

        setLayout(new BorderLayout(15, 15));

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // Tytu³

        titleLabel = new JLabel(
            "CARTOON EXPERT SYSTEM",
            SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));

        // Pytanie

        questionLabel = new JLabel(
            "",
            SwingConstants.CENTER
        );

        questionLabel.setFont(new Font("Arial", Font.PLAIN, 20));

        // Przewijany obszar na pytanie / listê rekomendacji

        questionScrollPane = new JScrollPane(
            questionLabel,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        questionScrollPane.setBorder(BorderFactory.createEmptyBorder());

        questionScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Przyciski

        yesButton = new JButton("TAK");

        noButton = new JButton("NIE");

        yesButton.setFont(new Font("Arial", Font.BOLD, 18));

        noButton.setFont(new Font("Arial", Font.BOLD, 18));

        yesButton.addActionListener(e -> answer(true));

        noButton.addActionListener(e -> answer(false));

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 20, 0));

        buttonsPanel.add(yesButton);

        buttonsPanel.add(noButton);

        // Status

        statusLabel = new JLabel(
            "Odpowiedz na pytanie",
            SwingConstants.CENTER
        );

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Rozmieszczenie elementów

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        mainPanel.add(questionScrollPane, BorderLayout.CENTER);

        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }

    private void answer(boolean answer) {

        String[] question = controller.getCurrentQuestion();

        if (question == null) {
            showRecommendations();
            return;
        }

        String questionId = question[0];

        try {

            yesButton.setEnabled(false);
            noButton.setEnabled(false);

            controller.answer(questionId, answer);

            refreshQuestion();

        } catch (Exception ex) {

            ex.printStackTrace();

            questionLabel.setText("Wyst¹pi³ b³¹d!");

            statusLabel.setText(ex.getMessage());
        }
    }

    private void refreshQuestion() {

        String[] question = controller.getCurrentQuestion();

        if (question == null) {

            showRecommendations();

            return;
        }

        String textId = question[1];

        questionLabel.setText(
            "<html><div style='text-align:center; width:480px;'>"
            + texts.getString(textId)
            + "</div></html>"
        );

        scrollToTop();

        statusLabel.setText("Wybierz TAK lub NIE");

        yesButton.setEnabled(true);

        noButton.setEnabled(true);
    }

    private void showRecommendations() {

        questionLabel.setText(
            "<html><center>Oto kreskówki, które mog¹ Ci siê spodobaæ!</center></html>"
        );

        yesButton.setVisible(false);

        noButton.setVisible(false);

        statusLabel.setText("Znalezione rekomendacje:");

        List<String> recommendations =
            controller.getRecommendations();

        StringBuilder result = new StringBuilder(
            "<html><div style='text-align:center; width:480px;'>"
        );

        for (String id : recommendations) {

            result.append("• ")
                  .append(texts.getString(id))
                  .append("<br><br>");
        }

        if (recommendations.isEmpty()) {
            result.append("Brak rekomendacji.");
        }

        result.append("</div></html>");

        questionLabel.setText(result.toString());

        scrollToTop();
    }

    private void scrollToTop() {

        // Po zmianie treœci wracamy na pocz¹tek przewijanego obszaru
        SwingUtilities.invokeLater(() ->
            questionScrollPane.getVerticalScrollBar().setValue(0)
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            CartoonGUI gui = new CartoonGUI();

            gui.setVisible(true);

        });
    }
}