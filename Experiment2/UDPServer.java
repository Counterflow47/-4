package Experiment2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPServer {
    public static void main(String[] args) {
        int port = 9876;

        try {
            DatagramSocket serverSocket = new DatagramSocket(port);
            System.out.println("UDP服务器端已启动，正在监听端口：" + port);

            byte[] receiveData = new byte[1024];
            byte[] sendData;

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(
                        receiveData,
                        receiveData.length
                );

                serverSocket.receive(receivePacket);

                String sentence = new String(
                        receivePacket.getData(),
                        0,
                        receivePacket.getLength()
                );

                System.out.println("服务器端接收到的数据：" + sentence);

                InetAddress clientAddress = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                String capitalizedSentence = sentence.toUpperCase();

                sendData = capitalizedSentence.getBytes();

                DatagramPacket sendPacket = new DatagramPacket(
                        sendData,
                        sendData.length,
                        clientAddress,
                        clientPort
                );

                serverSocket.send(sendPacket);

                System.out.println("服务器端发出的数据：" + capitalizedSentence);
            }

        } catch (Exception e) {
            System.out.println("UDP服务器端运行出错！");
            e.printStackTrace();
        }
    }
}