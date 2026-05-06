package Experiment3;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPFileServer {
    public static void main(String[] args) {
        int port = 6666;

        // 要发送的文件名。该文件建议放在项目根目录下。
        String fileName = "send.txt";
        File sendFile = new File(fileName);

        System.out.println("========== 文件传输服务器端启动 ==========");

        if (!sendFile.exists()) {
            System.out.println("待发送文件不存在：" + sendFile.getAbsolutePath());
            System.out.println("请先在项目根目录下创建 send.txt 文件。");
            return;
        }

        try {
            // 1. 创建 ServerSocket，并绑定端口
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("服务器已启动，正在监听端口：" + port);
            System.out.println("等待客户端连接……");

            // 2. 等待客户端连接
            Socket socket = serverSocket.accept();
            System.out.println("客户端已连接：" + socket.getInetAddress().getHostAddress());

            // 3. 创建输入流和输出流
            DataInputStream inFromClient = new DataInputStream(socket.getInputStream());
            DataOutputStream outToClient = new DataOutputStream(socket.getOutputStream());

            // 4. 接收客户端请求
            String request = inFromClient.readUTF();
            System.out.println("服务器接收到客户端请求：" + request);

            if ("REQUEST_FILE".equals(request)) {
                // 5. 发送文件名
                outToClient.writeUTF(sendFile.getName());
                System.out.println("服务器发送文件名：" + sendFile.getName());

                // 6. 发送文件大小
                long fileLength = sendFile.length();
                outToClient.writeLong(fileLength);
                System.out.println("服务器发送文件大小：" + fileLength + " 字节");

                // 7. 发送文件内容
                FileInputStream fileInputStream = new FileInputStream(sendFile);

                byte[] buffer = new byte[1024];
                int len;
                long totalSent = 0;

                System.out.println("开始发送文件内容……");

                while ((len = fileInputStream.read(buffer)) != -1) {
                    outToClient.write(buffer, 0, len);
                    totalSent += len;
                }

                outToClient.flush();
                fileInputStream.close();

                System.out.println("文件发送完成！");
                System.out.println("实际发送字节数：" + totalSent + " 字节");

            } else {
                outToClient.writeUTF("ERROR");
                System.out.println("客户端请求错误，服务器未发送文件。");
            }

            // 8. 关闭资源
            inFromClient.close();
            outToClient.close();
            socket.close();
            serverSocket.close();

        } catch (Exception e) {
            System.out.println("服务器端运行出错！");
            e.printStackTrace();
        }

        System.out.println("========== 文件传输服务器端关闭 ==========");
    }
}