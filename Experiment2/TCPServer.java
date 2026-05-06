package Experiment2;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TCPServer {
    public static void main(String[] args) {
        int port = 6789;

        try {
            ServerSocket welcomeSocket = new ServerSocket(port);
            System.out.println("TCP服务器端已启动，正在监听端口：" + port);

            Socket connectionSocket = welcomeSocket.accept();
            System.out.println("客户端已连接：" + connectionSocket.getInetAddress().getHostAddress());

            BufferedReader inFromClient = new BufferedReader(
                    new InputStreamReader(connectionSocket.getInputStream())
            );

            DataOutputStream outToClient = new DataOutputStream(
                    connectionSocket.getOutputStream()
            );

            while (true) {
                String clientCommand = inFromClient.readLine();

                if (clientCommand == null) {
                    break;
                }

                System.out.println("服务器端接收到的命令：" + clientCommand);

                if ("Time".equalsIgnoreCase(clientCommand)) {
                    String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

                    outToClient.writeBytes(currentTime + "\n");
                    outToClient.flush();

                    System.out.println("服务器端发出的消息：" + currentTime);

                } else if ("Exit".equalsIgnoreCase(clientCommand)) {
                    String bye = "Bye";

                    outToClient.writeBytes(bye + "\n");
                    outToClient.flush();

                    System.out.println("服务器端发出的消息：" + bye);
                    System.out.println("服务器端收到Exit命令，退出程序。");
                    break;

                } else {
                    String error = "Invalid command. Please input Time or Exit.";

                    outToClient.writeBytes(error + "\n");
                    outToClient.flush();

                    System.out.println("服务器端发出的消息：" + error);
                }
            }

            connectionSocket.close();
            welcomeSocket.close();

        } catch (Exception e) {
            System.out.println("TCP服务器端运行出错！");
            e.printStackTrace();
        }
    }
}