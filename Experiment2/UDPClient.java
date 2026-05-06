package Experiment2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPClient {
    public static void main(String[] args) {
        String serverHost = "127.0.0.1";
        int serverPort = 9876;

        try {
            BufferedReader inFromUser = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            DatagramSocket clientSocket = new DatagramSocket();

            InetAddress serverAddress = InetAddress.getByName(serverHost);

            byte[] sendData;
            byte[] receiveData = new byte[1024];

            System.out.println("UDP客户端已启动");
            System.out.print("请输入要发送的数据：");

            String sentence = inFromUser.readLine();

            sendData = sentence.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    serverAddress,
                    serverPort
            );

            clientSocket.send(sendPacket);

            System.out.println("客户端发出的数据：" + sentence);

            DatagramPacket receivePacket = new DatagramPacket(
                    receiveData,
                    receiveData.length
            );

            clientSocket.receive(receivePacket);

            String modifiedSentence = new String(
                    receivePacket.getData(),
                    0,
                    receivePacket.getLength()
            );

            System.out.println("客户端接收到的数据：" + modifiedSentence);

            clientSocket.close();

        } catch (Exception e) {
            System.out.println("UDP客户端运行出错！");
            e.printStackTrace();
        }
    }
}