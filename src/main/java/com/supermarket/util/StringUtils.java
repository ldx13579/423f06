package com.supermarket.util;

public class StringUtils {

    public static String truncate(String str, int maxLength) {
        if (str == null) {
            return "";
        }
        if (str.length() <= maxLength) {
            return str;
        }
        if (maxLength <= 3) {
            return str.substring(0, maxLength);
        }
        return str.substring(0, maxLength - 3) + "...";
    }

    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    public static String defaultIfEmpty(String str, String defaultValue) {
        return isEmpty(str) ? defaultValue : str;
    }

    public static String trim(String str) {
        return str == null ? null : str.trim();
    }

    public static int length(String str) {
        return str == null ? 0 : str.length();
    }

    public static String leftPad(String str, int length, char padChar) {
        if (str == null) {
            str = "";
        }
        int padLength = length - str.length();
        if (padLength <= 0) {
            return str;
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < padLength; i++) {
            sb.append(padChar);
        }
        sb.append(str);
        return sb.toString();
    }

    public static String rightPad(String str, int length, char padChar) {
        if (str == null) {
            str = "";
        }
        int padLength = length - str.length();
        if (padLength <= 0) {
            return str;
        }
        StringBuilder sb = new StringBuilder(length);
        sb.append(str);
        for (int i = 0; i < padLength; i++) {
            sb.append(padChar);
        }
        return sb.toString();
    }
}
