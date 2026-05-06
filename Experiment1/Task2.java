package Experiment1;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class Task2 {
    public static void main(String[] args) {
        System.out.println("========== 实验一 任务二：获取 www.csdn.net 的全部IP地址 ==========");

        try {
            InetAddress[] addresses = InetAddress.getAllByName("www.csdn.net");

            System.out.println("www.csdn.net 对应的IP地址如下：");

            for (int i = 0; i < addresses.length; i++) {
                System.out.println("第 " + (i + 1) + " 个IP地址：" + addresses[i].getHostAddress());
            }

        } catch (UnknownHostException e) {
            System.out.println("域名解析失败！");
            e.printStackTrace();
        }
    }
}