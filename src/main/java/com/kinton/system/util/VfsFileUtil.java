package com.kinton.system.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.vfs2.*;
import org.apache.commons.vfs2.impl.StandardFileSystemManager;

import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;

/**
 * VFS 文件操作工具（从 kinton-system 移植）
 */
@Slf4j
public class VfsFileUtil {

    private static final StandardFileSystemManager fsManager = new StandardFileSystemManager();

    static {
        try {
            fsManager.init();
        } catch (FileSystemException e) {
            log.error("VFS初始化失败", e);
        }
    }

    public static boolean fileExists(String uri) throws Exception {
        try (FileObject file = fsManager.resolveFile(uri)) {
            return file.exists();
        }
    }

    public static long getFileSize(String uri) throws Exception {
        try (FileObject file = fsManager.resolveFile(uri)) {
            return file.getContent().getSize();
        }
    }

    public static int getFileTotalCount(String dirUri, String pattern) throws Exception {
        try (FileObject dir = fsManager.resolveFile(dirUri)) {
            if (!dir.exists() || !dir.getType().equals(FileType.FOLDER)) {
                return 0;
            }
            FileObject[] children;
            if (pattern != null && !pattern.isEmpty()) {
                children = dir.findFiles(new FileSelector() {
                            @Override
                            public boolean includeFile(FileSelectInfo fileInfo) {
                                return fileInfo.getFile().getName().getBaseName().matches(
                                        pattern.replace("*", ".*").replace("?", "."));
                            }
                            @Override
                            public boolean traverseDescendents(FileSelectInfo fileInfo) {
                                return true;
                            }
                        });
            } else {
                children = dir.getChildren();
            }
            return children != null ? children.length : 0;
        }
    }

    public static long getFileLastModifiedTime(String uri) throws Exception {
        try (FileObject file = fsManager.resolveFile(uri)) {
            return file.getContent().getLastModifiedTime();
        }
    }

    public static String getFileMd5(String uri) throws Exception {
        try (FileObject file = fsManager.resolveFile(uri);
             InputStream is = file.getContent().getInputStream();
             DigestInputStream dis = new DigestInputStream(is, MessageDigest.getInstance("MD5"))) {
            byte[] buffer = new byte[8192];
            while (dis.read(buffer) != -1) {}
            byte[] digest = dis.getMessageDigest().digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        }
    }

    public static void close() {
        fsManager.close();
    }
}
