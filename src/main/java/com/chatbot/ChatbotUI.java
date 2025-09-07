package com.chatbot;

import javax.swing.*;
import java.awt.*;

public class ChatbotUI {
    private final JTextArea chatArea;
    private final JTextField inputField;

    public ChatbotUI() {
        JFrame frame = new JFrame("Simple Java Chatbot");
        chatArea = new JTextArea();
        inputField = new JTextField(30);
        JButton sendButton = new JButton("Send");

        chatArea.setEditable(false);
        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.add(inputField);
        panel.add(sendButton);
        frame.add(panel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> {
            String userInput = inputField.getText().trim();
            if (!userInput.isEmpty()) {
                chatArea.append("You: " + userInput + "\n");
                inputField.setText("");

                chatArea.append("Bot: (typing...)\n");

                new Thread(() -> {
                    String botReply = ChatbotLogic.getBotReply(userInput);

                    SwingUtilities.invokeLater(() -> {
                        int lastIndex = chatArea.getText().lastIndexOf("(typing...)\n");
                        chatArea.replaceRange("", lastIndex, chatArea.getText().length());

                        chatArea.append("Bot: " + botReply + "\n");
                        chatArea.setCaretPosition(chatArea.getDocument().getLength());  // Auto-scroll
                    });
                }).start();
            }
        });

        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatbotUI::new);
    }
}
