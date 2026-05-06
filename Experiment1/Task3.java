package Experiment1;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

public class Task3 {
    public static void main(String[] args) {
        String urlString = "https://www.szu.edu.cn";
        String saveFileName = "szu_homepage.html";

        long fileSize = 0;

        try {
            // 1. 创建 URL 对象
            URL url = new URL(urlString);

            // 2. 打开 URL 连接
            URLConnection connection = url.openConnection();

            // 3. 设置请求头，防止部分网站拒绝 Java 默认访问
            connection.setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
            );

            // 4. 获取输入流，读取网页内容
            try (
                    InputStream inputStream = new BufferedInputStream(connection.getInputStream());
                    BufferedOutputStream outputStream = new BufferedOutputStream(
                            new FileOutputStream(saveFileName)
                    )
            ) {
                byte[] buffer = new byte[1024];
                int len;

                while ((len = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                    fileSize += len;
                }
            }

            // 5. 输出结果
            System.out.println("网页下载成功！");
            System.out.println("下载地址：" + urlString);
            System.out.println("保存文件：" + saveFileName);
            System.out.println("网页文件大小：" + fileSize + " 字节");

        } catch (Exception e) {
            System.out.println("网页下载失败！");
            e.printStackTrace();
        }
    }
}