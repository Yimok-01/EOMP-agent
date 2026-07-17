package com.kinton.system.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.channel.ChannelExec;
import org.apache.sshd.client.channel.ClientChannelEvent;
import org.apache.sshd.client.session.ClientSession;

import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.Set;

/**
 * SSH 命令执行工具（从 kinton-system 移植）
 */
@Slf4j
public class SshFileUtil {

    /** 复用全局 SshClient，避免频繁创建/销毁导致 Executor has been shut down 异常 */
    private static final SshClient CLIENT;

    static {
        CLIENT = SshClient.setUpDefaultClient();
        CLIENT.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                CLIENT.stop();
                CLIENT.close();
            } catch (Exception e) {
                log.warn("SSH 客户端关闭异常", e);
            }
        }));
    }

    public static String execCommand(String host, int port, String user, String pwd, String cmd) throws Exception {
        try (ClientSession session = CLIENT.connect(user, host, port).verify(5000).getSession()) {
            session.addPasswordIdentity(pwd);
            session.auth().verify(5000);
            try (ChannelExec channel = session.createExecChannel(cmd)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                channel.setOut(out);
                channel.open().verify(5000);
                Set<ClientChannelEvent> events = channel.waitFor(
                        Collections.singleton(ClientChannelEvent.CLOSED), 5000);
                if (events.contains(ClientChannelEvent.TIMEOUT)) {
                    throw new RuntimeException("执行命令超时：" + cmd);
                }
                return out.toString();
            }
        }
    }

    public static String listFiles(String host, int port, String user, String pwd, String path) throws Exception {
        return execCommand(host, port, user, pwd, "ls -l " + path);
    }

    public static long getFileSize(String host, int port, String user, String pwd, String filePath) throws Exception {
        String result = execCommand(host, port, user, pwd, "du -sh " + filePath);
        return Long.parseLong(result.split("\\s+")[0]);
    }

    public static String getFileMtime(String host, int port, String user, String pwd, String filePath) throws Exception {
        return execCommand(host, port, user, pwd, "stat -c %y " + filePath);
    }
}
