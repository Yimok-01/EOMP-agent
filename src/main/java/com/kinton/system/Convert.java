package com.kinton.system;

import java.nio.charset.StandardCharsets;

/**
 * 类型转换器
 */
public class Convert {

    /**
     * 将对象转为 UTF-8 字符串
     */
    public static String utf8Str(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return (String) obj;
        }
        return new String(obj.toString().getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }
}