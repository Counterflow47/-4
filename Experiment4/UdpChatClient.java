package Experiment4;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UdpChatClient extends JFrame {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 9999;

    private DatagramSocket socket;
    private InetAddress serverAddress;

    private String username;
    private volatile boolean running = true;

    private JTextPane chatPane;
    private JTextField inputField;
    private JButton sendButton;
    private JButton exitButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UdpChatClient client = new UdpChatClient();
            client.setVisible(true);
        });
    }

    public UdpChatClient() {
        username = JOptionPane.showInputDialog(
                null,
                "请输入昵称：",
                "进入聊天室",
                JOptionPane.PLAIN_MESSAGE
        );

        if (username == null || username.trim().isEmpty()) {
            System.exit(0);
        }

        username = username.trim();

        try {
            socket = new DatagramSocket();
            serverAddress = InetAddress.getByName(SERVER_HOST);

            System.out.println("=================================");
            System.out.println("UDP聊天室客户端已启动");
            System.out.println("当前用户：" + username);
            System.out.println("服务器地址：" + SERVER_HOST + ":" + SERVER_PORT);
            System.out.println("=================================");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "客户端启动失败：" + e.getMessage());
            System.exit(1);
        }

        initUI();

        sendRawMessage("JOIN|" + username);

        Thread receiveThread = new Thread(this::receiveMessages);
        receiveThread.setName("udp-client-receive-thread");
        receiveThread.setDaemon(true);
        receiveThread.start();
    }

    private void initUI() {
        setTitle("UDP聊天室 - " + username);
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        chatPane = new JTextPane();
        chatPane.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(chatPane);

        inputField = new JTextField();
        sendButton = new JButton("发送");
        exitButton = new JButton("退出");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(sendButton);
        buttonPanel.add(exitButton);

        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendChatMessage());
        inputField.addActionListener(e -> sendChatMessage());
        exitButton.addActionListener(e -> exitChat());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitChat();
            }
        });
    }

    private void sendChatMessage() {
        String content = inputField.getText().trim();

        if (content.isEmpty()) {
            return;
        }

        sendRawMessage("MSG|" + username + "|" + content);

        inputField.setText("");
    }

    private void sendRawMessage(String message) {
        try {
            byte[] data = message.getBytes(StandardCharsets.UTF_8);

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    serverAddress,
                    SERVER_PORT
            );

            socket.send(packet);

        } catch (IOException e) {
            String error = "消息发送失败：" + e.getMessage();
            System.out.println("[系统] " + error);
            appendSystemMessage(error);
        }
    }

    private void receiveMessages() {
        byte[] buffer = new byte[4096];

        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                handleReceivedMessage(message);

            } catch (SocketException e) {
                if (running) {
                    String error = "接收消息失败：" + e.getMessage();
                    System.out.println("[系统] " + error);
                    appendSystemMessage(error);
                }
                break;

            } catch (IOException e) {
                String error = "接收消息失败：" + e.getMessage();
                System.out.println("[系统] " + error);
                appendSystemMessage(error);
            }
        }
    }

    private void handleReceivedMessage(String message) {
        if (message.startsWith("SYSTEM|")) {
            String[] parts = message.split("\\|", 2);

            if (parts.length >= 2) {
                String text = "[系统] " + parts[1];

                // 客户端终端打印
                System.out.println(text);

                // 客户端窗口显示
                appendSystemMessage(parts[1]);
            }

        } else if (message.startsWith("CHAT|")) {
            String[] parts = message.split("\\|", 4);

            if (parts.length >= 4) {
                String sender = parts[1];
                String time = parts[2];
                String content = parts[3];

                if (sender.equals(username)) {
                    String text = "[" + time + "] 我：" + content;

                    // 客户端终端打印
                    System.out.println(text);

                    // 客户端窗口右对齐显示
                    appendRightMessage(text);

                } else {
                    String text = "[" + time + "] " + sender + "：" + content;

                    // 客户端终端打印
                    System.out.println(text);

                    // 客户端窗口左对齐显示
                    appendLeftMessage(text);
                }
            }

        } else {
            // 防止收到不符合协议格式的消息
            System.out.println(message);
            appendLeftMessage(message);
        }
    }

    private void appendLeftMessage(String message) {
        appendStyledMessage(message, StyleConstants.ALIGN_LEFT);
    }

    private void appendRightMessage(String message) {
        appendStyledMessage(message, StyleConstants.ALIGN_RIGHT);
    }

    private void appendSystemMessage(String message) {
        appendStyledMessage("[系统] " + message, StyleConstants.ALIGN_CENTER);
    }

    private void appendStyledMessage(String message, int alignment) {
        SwingUtilities.invokeLater(() -> {
            StyledDocument document = chatPane.getStyledDocument();

            SimpleAttributeSet attributes = new SimpleAttributeSet();
            StyleConstants.setAlignment(attributes, alignment);

            try {
                int start = document.getLength();

                document.insertString(start, message + "\n", attributes);

                document.setParagraphAttributes(
                        start,
                        message.length() + 1,
                        attributes,
                        false
                );

                chatPane.setCaretPosition(document.getLength());

            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    private void exitChat() {
        if (!running) {
            return;
        }

        sendRawMessage("EXIT|" + username);

        running = false;

        System.out.println("[系统] 已退出聊天室");

        if (socket != null && !socket.isClosed()) {
            socket.close();
        }

        dispose();
        System.exit(0);
    }
}