package com.sample;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.sample.CartoonController.Question;

public class CartoonGUI extends JFrame {

    private CartoonController controller;

    private ResourceBundle texts;

    private JLabel titleLabel;
    private JLabel questionLabel;
    private JLabel statusLabel;

    private JPanel optionsPanel;
    private JPanel optionsWrapper;

    private JButton nextButton;

    // Aktualne pytanie i przyciski opcji (rownolegle listy: id opcji <-> przycisk)

    private Question currentQuestion;
    private final List<String> optionIds = new ArrayList<>();
    private final List<AbstractButton> optionButtons = new ArrayList<>();

    public CartoonGUI() {

        controller = new CartoonController();

        texts = ResourceBundle.getBundle("data.questions");

        setTitle("Cartoon Expert System");

        setSize(650, 480);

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

        questionLabel = new JLabel("", SwingConstants.CENTER);

        questionLabel.setFont(new Font("Arial", Font.PLAIN, 20));

        // Opcje odpowiedzi (radio buttony albo checkboxy - budowane dynamicznie)

        optionsPanel = new JPanel();

        optionsPanel.setLayout(
            new BoxLayout(optionsPanel, BoxLayout.Y_AXIS)
        );

        optionsWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));

        optionsWrapper.add(optionsPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(questionLabel, BorderLayout.NORTH);

        centerPanel.add(optionsWrapper, BorderLayout.CENTER);

        // Przycisk zatwierdzania odpowiedzi

        nextButton = new JButton("Dalej");

        nextButton.setFont(new Font("Arial", Font.BOLD, 18));

        nextButton.addActionListener(e -> submitAnswer());

        // Status

        statusLabel = new JLabel("", SwingConstants.CENTER);

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Rozmieszczenie elementów

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        mainPanel.add(nextButton, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }

    private void submitAnswer() {

        if (currentQuestion == null) {
            showRecommendations();
            return;
        }

        List<String> selected = new ArrayList<>();

        for (int i = 0; i < optionButtons.size(); i++) {

            if (optionButtons.get(i).isSelected()) {
                selected.add(optionIds.get(i));
            }
        }

        if (selected.isEmpty()) {

            statusLabel.setText(
                currentQuestion.isMultiple()
                    ? "Zaznacz co najmniej jedn¹ odpowiedŸ"
                    : "Wybierz jedn¹ odpowiedŸ"
            );

            return;
        }

        try {

            nextButton.setEnabled(false);

            controller.answer(currentQuestion.getId(), selected);

            refreshQuestion();

        } catch (Exception ex) {

            ex.printStackTrace();

            questionLabel.setText("Wyst¹pi³ b³¹d!");

            statusLabel.setText(ex.getMessage());
        }
    }

    private void refreshQuestion() {

        currentQuestion = controller.getCurrentQuestion();

        if (currentQuestion == null) {

            showRecommendations();

            return;
        }

        questionLabel.setText(
            "<html><div style='text-align:center; width:480px;'>"
            + texts.getString(currentQuestion.getTextId())
            + "</div></html>"
        );

        buildOptions(currentQuestion);

        statusLabel.setText(
            currentQuestion.isMultiple()
                ? "Zaznacz jedn¹ lub wiêcej odpowiedzi i kliknij Dalej"
                : "Wybierz jedn¹ odpowiedŸ i kliknij Dalej"
        );

        nextButton.setEnabled(true);
    }

    // Jednokrotny wybor -> JRadioButton + ButtonGroup,
    // wielokrotny wybor -> JCheckBox

    private void buildOptions(Question question) {

        optionsPanel.removeAll();

        optionIds.clear();

        optionButtons.clear();

        ButtonGroup group = new ButtonGroup();

        for (String optionId : question.getOptions()) {

            AbstractButton button;

            if (question.isMultiple()) {

                button = new JCheckBox(texts.getString(optionId));

            } else {

                button = new JRadioButton(texts.getString(optionId));

                group.add(button);
            }

            button.setFont(new Font("Arial", Font.PLAIN, 18));

            optionIds.add(optionId);

            optionButtons.add(button);

            optionsPanel.add(button);
        }

        optionsPanel.revalidate();

        optionsPanel.repaint();
    }

    private void showRecommendations() {

        currentQuestion = null;

        optionsWrapper.setVisible(false);

        nextButton.setVisible(false);

        statusLabel.setText("Znalezione rekomendacje:");

        List<String> recommendations = controller.getRecommendations();

        StringBuilder result = new StringBuilder(
            "<html><center>Oto kreskówki, które mog¹ Ci siê spodobaæ!"
            + "<br><br>"
        );

        for (String id : recommendations) {

            result.append("• ")
                  .append(texts.getString(id))
                  .append("<br><br>");
        }

        if (recommendations.isEmpty()) {
            result.append("Brak rekomendacji.");
        }

        result.append("</center></html>");

        questionLabel.setText(result.toString());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            CartoonGUI gui = new CartoonGUI();

            gui.setVisible(true);

        });
    }
}
