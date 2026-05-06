package Experiment1;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

public class ttask3 {
    public static void main(String[] args) {
        // 错误点：这里使用了 http，而不是 https
        String urlString = "http://www.szu.edu.cn";

        // 为了避免覆盖正确下载的文件，这里单独保存为错误版本文件
        String saveFileName = "szu_homepage_http_error.html";

        long fileSize = 0;

        try {
            // 1. 创建 URL 对象
            URL url = new URL(urlString);

            // 2. 打开 URL 连接
            URLConnection connection = url.openConnection();

            // 3. 获取输入流，读取网页内容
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

            // 4. 输出结果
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