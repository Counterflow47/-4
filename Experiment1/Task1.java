package Experiment1;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class Task1 {
    public static void main(String[] args) {
        System.out.println("========== 实验一 任务一：获取本机名称和IP地址 ==========");

        try {
            InetAddress localHost = InetAddress.getLocalHost();

            System.out.println("本机名称：" + localHost.getHostName());
            System.out.println("本机IP地址：" + localHost.getHostAddress());

        } catch (UnknownHostException e) {
            System.out.println("获取本机信息失败！");
            e.printStackTrace();
        }
    }
}