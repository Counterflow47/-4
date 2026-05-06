package Experiment3;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.net.Socket;

public class TCPFileClient {
    public static void main(String[] args) {
        String serverHost = "127.0.0.1";
        int serverPort = 6666;

        // 客户端接收后保存的新文件名
        String saveFileName = "receive.txt";

        System.out.println("========== 文件传输客户端启动 ==========");

        try {
            // 1. 创建 Socket，连接服务器
            Socket socket = new Socket(serverHost, serverPort);
            System.out.println("客户端已连接服务器：" + serverHost + ":" + serverPort);

            // 2. 创建输入流和输出流
            DataInputStream inFromServer = new DataInputStream(socket.getInputStream());
            DataOutputStream outToServer = new DataOutputStream(socket.getOutputStream());

            // 3. 向服务器发送文件请求
            String request = "REQUEST_FILE";
            outToServer.writeUTF(request);
            outToServer.flush();

            System.out.println("客户端发送请求：" + request);

            // 4. 接收服务器发送的文件名
            String originalFileName = inFromServer.readUTF();
            System.out.println("客户端接收到服务器发送的文件名：" + originalFileName);

            // 5. 接收服务器发送的文件大小
            long fileLength = inFromServer.readLong();
            System.out.println("客户端接收到文件大小：" + fileLength + " 字节");

            // 6. 将接收到的文件改名保存到本地
            FileOutputStream fileOutputStream = new FileOutputStream(saveFileName);

            byte[] buffer = new byte[1024];
            int len;
            long totalReceived = 0;

            System.out.println("开始接收文件内容……");

            while (totalReceived < fileLength) {
                int remaining = (int) Math.min(buffer.length, fileLength - totalReceived);
                len = inFromServer.read(buffer, 0, remaining);

                if (len == -1) {
                    break;
                }

                fileOutputStream.write(buffer, 0, len);
                totalReceived += len;
            }

            fileOutputStream.close();

            System.out.println("文件接收完成！");
            System.out.println("文件已保存为：" + saveFileName);
            System.out.println("实际接收字节数：" + totalReceived + " 字节");

            // 7. 关闭资源
            inFromServer.close();
            outToServer.close();
            socket.close();

        } catch (Exception e) {
            System.out.println("客户端运行出错！");
            e.printStackTrace();
        }

        System.out.println("========== 文件传输客户端关闭 ==========");
    }
}