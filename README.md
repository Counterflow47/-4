# Java Socket 网络编程实验说明

本仓库整理了计算机网络课程中 4 组 Socket 网络编程实验代码，内容覆盖 `InetAddress`、`URL`、`URLConnection`、TCP Socket、UDP 数据报、TCP 文件传输以及 UDP 多用户聊天室。

## 目录结构

建议项目采用如下结构：

```text
src
├── Experiment1
│   ├── Task1.java
│   ├── Task2.java
│   └── Task3.java
├── Experiment2
│   ├── TCPServer.java
│   ├── TCPClient.java
│   ├── UDPServer.java
│   └── UDPClient.java
├── Experiment3
│   ├── TCPFileServer.java
│   ├── TCPFileClient.java
│   └── send.txt
└── Experiment4
    ├── UdpChatServer.java
    └── UdpChatClient.java
```

如果使用 Eclipse，可以直接在 `src` 目录下创建对应 package，例如 `Experiment1`、`Experiment2`、`Experiment3`、`Experiment4`。如果不使用 package，需要删除每个 Java 文件开头的 `package xxx;` 语句。

## 运行环境

- 操作系统：Windows
- 开发环境：Eclipse + Java 开发环境
- JDK：建议使用 JDK 8 或以上版本
- 网络要求：实验 4-1 第三个任务需要 Internet 连接，其余实验可以在本机通过 `127.0.0.1` 运行

## 实验 4-1：InetAddress、URL 与 URLConnection 使用

### 实验内容

实验 4-1 包含三个任务：

1. 使用 `InetAddress` 类获取本机名称和 IP 地址；
2. 使用 `InetAddress` 类获取 `www.csdn.net` 的全部 IP 地址；
3. 使用 `URL` 和 `URLConnection` 下载深圳大学首页，并统计下载得到的网页文件大小。

### 相关文件

```text
src/Experiment1/Task1.java
src/Experiment1/Task2.java
src/Experiment1/Task3.java
```

### 运行方法

在 Eclipse 中分别运行：

```text
Task1.java
Task2.java
Task3.java
```

也可以使用命令行编译运行：

```bash
javac -encoding UTF-8 -d out src/Experiment1/*.java
java -cp out Experiment1.Task1
java -cp out Experiment1.Task2
java -cp out Experiment1.Task3
```

### 运行结果说明

#### Task1

`Task1.java` 会输出本机名称和本机 IP 地址。可以在 Windows 命令行中使用以下命令进行验证：

```cmd
hostname
ipconfig
```

#### Task2

`Task2.java` 会输出 `www.csdn.net` 对应的一个或多个 IP 地址。由于 CSDN 可能使用 CDN 或负载均衡机制，不同时间运行程序时，解析得到的 IP 地址可能不同。这属于正常现象。可以在 cmd 中使用以下命令验证：

```cmd
nslookup www.csdn.net
```

#### Task3

`Task3.java` 使用 HTTPS 地址下载深圳大学首页：

```text
https://www.szu.edu.cn
```

运行成功后，会在项目目录下生成：

```text
szu_homepage.html
```

控制台会输出网页下载状态、保存文件名以及网页文件大小。

需要注意，程序下载的是网页 HTML 文件，不是完整网页资源包。因此，直接在浏览器中打开 `szu_homepage.html` 时，可能出现图片缺失、样式丢失或页面显示不完整的情况。这不影响实验中“下载网页文件并统计文件大小”的目标。

## 实验 4-2：TCP 通信与 UDP 数据报通信

### 实验内容

实验 4-2 包含两个任务：

1. 使用 `Socket` 和 `ServerSocket` 编写 TCP C/S 程序。客户端向服务器发送 `Time` 命令，服务器返回当前时间；客户端发送 `Exit` 命令，服务器返回 `Bye` 后退出。
2. 运行 UDP 数据报通信样例程序，理解 `DatagramSocket` 和 `DatagramPacket` 的使用。客户端发送字符串，服务器接收后转换为大写并返回。

### 相关文件

```text
src/Experiment2/TCPServer.java
src/Experiment2/TCPClient.java
src/Experiment2/UDPServer.java
src/Experiment2/UDPClient.java
```

### TCP 程序运行方法

TCP 程序必须先启动服务器端，再启动客户端。

运行顺序：

```text
1. 运行 TCPServer.java
2. 运行 TCPClient.java
3. 在客户端输入 Time
4. 客户端收到服务器当前时间
5. 在客户端输入 Exit
6. 客户端收到 Bye，服务器退出
```

命令行运行示例：

```bash
javac -encoding UTF-8 -d out src/Experiment2/*.java
java -cp out Experiment2.TCPServer
java -cp out Experiment2.TCPClient
```

默认端口：

```text
6789
```

### TCP 运行结果说明

客户端输入：

```text
Time
```

服务器返回类似：

```text
2026-05-06 12:30:25
```

客户端输入：

```text
Exit
```

服务器返回：

```text
Bye
```

服务器端和客户端都会打印接收到的消息和发出的命令。

### UDP 程序运行方法

UDP 程序建议先运行服务器端，再运行客户端。

运行顺序：

```text
1. 运行 UDPServer.java
2. 运行 UDPClient.java
3. 在客户端输入字符串，例如 abc
4. 服务器将字符串转换为大写并返回
```

默认端口：

```text
9876
```

### UDP 运行结果说明

客户端输入：

```text
abc
```

客户端接收：

```text
ABC
```

客户端输入：

```text
111 hello
```

客户端接收：

```text
111 HELLO
```

该程序说明 UDP 通信通过数据报完成发送和接收，不需要像 TCP 一样先建立连接。

## 实验 4-3：基于 TCP 的网络文件传输

### 实验内容

实验 4-3 使用 `Socket` 和 `ServerSocket` 实现网络文件传输。客户端向服务器发送请求，服务器收到请求后，先向客户端发送文件名，再发送文件内容。客户端接收文件后，将文件改名保存到本地。

### 相关文件

```text
src/Experiment3/TCPFileServer.java
src/Experiment3/TCPFileClient.java
send.txt
```

其中，`send.txt` 是服务器端待发送的原始文件，建议放在项目根目录下。

### 运行前准备

在项目根目录下创建 `send.txt`，示例内容如下：

```text
This is a test file for Socket file transfer.
Hello, Java Socket!
实验4-3：基于TCP的网络文件传输。
```

### 运行方法

必须先运行服务器端，再运行客户端。

运行顺序：

```text
1. 创建 send.txt 文件
2. 运行 TCPFileServer.java
3. 运行 TCPFileClient.java
4. 查看是否生成 receive.txt
5. 对比 send.txt 与 receive.txt 内容是否一致
```

命令行运行示例：

```bash
javac -encoding UTF-8 -d out src/Experiment3/*.java
java -cp out Experiment3.TCPFileServer
java -cp out Experiment3.TCPFileClient
```

默认端口：

```text
6666
```

### 运行结果说明

服务器端会打印：

```text
服务器已启动，正在监听端口
客户端已连接
服务器接收到客户端请求
服务器发送文件名
服务器发送文件大小
文件发送完成
```

客户端会打印：

```text
客户端已连接服务器
客户端发送请求
客户端接收到服务器发送的文件名
客户端接收到文件大小
文件接收完成
文件已保存为 receive.txt
```

运行完成后，项目目录下会生成：

```text
receive.txt
```

如果 `receive.txt` 的内容与 `send.txt` 一致，说明文件传输成功。

## 实验 4-4：基于 UDP 的多用户网络聊天室

### 实验内容

实验 4-4 实现一个基于客户/服务器模式的 UDP 网络聊天室。服务器维护聊天室用户列表，一个客户端发送消息后，服务器将消息转发给所有在线客户端，实现多用户群聊。

### 相关文件

```text
src/Experiment4/UdpChatServer.java
src/Experiment4/UdpChatClient.java
```

### 消息协议

程序在应用层自定义了三种消息格式：

```text
JOIN|用户名
MSG|用户名|聊天内容
EXIT|用户名
```

含义如下：

```text
JOIN：用户加入聊天室
MSG：用户发送聊天消息
EXIT：用户退出聊天室
```

服务器转发给客户端的消息格式主要包括：

```text
SYSTEM|系统消息
CHAT|发送者|时间|聊天内容
```

### 服务器端说明

`UdpChatServer.java` 使用 `DatagramSocket` 监听端口 `9999`，并使用用户列表保存在线用户。服务器收到 `JOIN` 消息时，将用户加入列表；收到 `MSG` 消息时，将聊天内容广播给所有在线用户；收到 `EXIT` 消息时，将用户从列表中删除。

默认端口：

```text
9999
```

### 客户端说明

`UdpChatClient.java` 使用 Swing 实现了图形界面。客户端启动后会弹出昵称输入框，用户输入昵称后加入聊天室。客户端可以在窗口中发送消息，也可以接收服务器广播的系统消息和聊天消息。

修改后的客户端同时会在终端打印系统信息和聊天消息，便于实验截图和调试。

### 运行方法

运行顺序：

```text
1. 运行 UdpChatServer.java
2. 运行第一个 UdpChatClient.java，输入昵称，例如 Leonard
3. 运行第二个 UdpChatClient.java，输入昵称，例如 Sheldon
4. 运行第三个 UdpChatClient.java，输入昵称，例如 Penny
5. 任意客户端发送消息
6. 观察所有客户端是否收到消息
7. 关闭某个客户端，观察服务器是否显示用户离开
```

命令行运行示例：

```bash
javac -encoding UTF-8 -d out src/Experiment4/*.java
java -cp out Experiment4.UdpChatServer
java -cp out Experiment4.UdpChatClient
```

如果要启动多个客户端，可以打开多个终端窗口，多次运行：

```bash
java -cp out Experiment4.UdpChatClient
```

### 运行结果说明

服务器端会打印类似信息：

```text
UDP聊天室服务器已启动
监听端口：9999
[系统] Leonard 加入了聊天室
收到聊天消息：[12:30:15] Leonard：Hello
[系统] Sheldon 加入了聊天室
[系统] Leonard 离开了聊天室
```

客户端窗口会显示系统消息和聊天消息。自己发送的消息右对齐显示，其他用户发送的消息左对齐显示，系统消息居中显示。

客户端终端也会打印类似信息：

```text
UDP聊天室客户端已启动
当前用户：Leonard
服务器地址：127.0.0.1:9999
[系统] Leonard 加入了聊天室
[12:30:15] 我：Hello
[12:30:18] Sheldon：Hi
[系统] 已退出聊天室
```




