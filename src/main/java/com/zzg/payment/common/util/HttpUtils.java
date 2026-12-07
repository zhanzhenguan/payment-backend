package com.zzg.payment.common.util;

import jakarta.servlet.http.HttpServletRequest;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * 读取通知请求体（v2 XML 回调使用）。
 */
public final class HttpUtils {

    private HttpUtils() {
    }

    public static String readData(HttpServletRequest request) {
        try (BufferedReader reader = request.getReader()) {
            StringBuilder result = new StringBuilder();
            for (String line; (line = reader.readLine()) != null; ) {
                if (result.length() > 0) {
                    result.append("\n");
                }
                result.append(line);
            }
            return result.toString();
        } catch (IOException e) {
            throw new RuntimeException("读取请求体失败", e);
        }
    }
}
