package Experiment2;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;

public class TCPClient {
    public static void main(String[] args) {
        String serverHost = "127.0.0.1";
        int port = 6789;

        try {
            Socket clientSocket = new Socket(serverHost, port);

            BufferedReader inFromUser = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            DataOutputStream outToServer = new DataOutputStream(
                    clientSocket.getOutputStream()
            );

            BufferedReader inFromServer = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );

            System.out.println("TCP客户端已启动，已连接服务器：" + serverHost + ":" + port);
            System.out.println("请输入命令：Time 或 Exit");

            while (true) {
                System.out.print("客户端输入命令：");
                String command = inFromUser.readLine();

                outToServer.writeBytes(command + "\n");
                outToServer.flush();

                System.out.println("客户端发出的命令：" + command);

                String serverMessage = inFromServer.readLine();

                System.out.println("客户端接收到的消息：" + serverMessage);

                if ("Exit".equalsIgnoreCase(command)) {
                    System.out.println("客户端收到服务器返回Bye，退出程序。");
                    break;
                }
            }

            clientSocket.close();

        } catch (Exception e) {
            System.out.println("TCP客户端运行出错！");
            e.printStackTrace();
        }
    }
}