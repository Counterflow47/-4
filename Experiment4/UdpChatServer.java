package Experiment4;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UdpChatServer {
    public static final int PORT = 9999;

    // 保存客户端地址和用户名
    private static final Map<SocketAddress, String> users = new ConcurrentHashMap<>();

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) throws IOException {
        DatagramSocket serverSocket = new DatagramSocket(PORT);

        System.out.println("=================================");
        System.out.println("UDP聊天室服务器已启动");
        System.out.println("监听端口：" + PORT);
        System.out.println("=================================");

        byte[] buffer = new byte[4096];

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            serverSocket.receive(packet);

            String message = new String(
                    packet.getData(),
                    0,
                    packet.getLength(),
                    StandardCharsets.UTF_8
            );

            SocketAddress clientAddress = packet.getSocketAddress();

            handleMessage(serverSocket, clientAddress, message);
        }
    }

    private static void handleMessage(
            DatagramSocket serverSocket,
            SocketAddress clientAddress,
            String message
    ) throws IOException {

        String[] parts = message.split("\\|", 3);
        String command = parts[0];

        if ("JOIN".equals(command)) {
            if (parts.length < 2) {
                return;
            }

            String username = parts[1].trim();
            users.put(clientAddress, username);

            String systemContent = username + " 加入了聊天室";
            System.out.println("[系统] " + systemContent + "，地址：" + clientAddress);

            broadcast(serverSocket, "SYSTEM|" + systemContent);

        } else if ("MSG".equals(command)) {
            if (parts.length < 3) {
                return;
            }

            String username = users.getOrDefault(clientAddress, parts[1].trim());
            String content = parts[2];
            String time = LocalDateTime.now().format(TIME_FORMATTER);

            System.out.println("收到聊天消息：[" + time + "] " + username + "：" + content);

            // 转发格式：CHAT|发送者|时间|内容
            broadcast(serverSocket, "CHAT|" + username + "|" + time + "|" + content);

        } else if ("EXIT".equals(command)) {
            String username = users.remove(clientAddress);

            if (username == null && parts.length >= 2) {
                username = parts[1].trim();
            }

            if (username != null) {
                String systemContent = username + " 离开了聊天室";
                System.out.println("[系统] " + systemContent + "，地址：" + clientAddress);

                broadcast(serverSocket, "SYSTEM|" + systemContent);
            }
        }
    }

    private static void broadcast(DatagramSocket serverSocket, String message) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        for (SocketAddress address : users.keySet()) {
            InetSocketAddress target = (InetSocketAddress) address;

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    target.getAddress(),
                    target.getPort()
            );

            serverSocket.send(packet);
        }
    }
}