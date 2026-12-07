package io.matrix.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class StringExt {
    private static final Pattern REMOVE_PACKAGE_REGEX = Pattern.compile("\\b(?:[a-zA-Z_]\\w*\\.)+\\b");

    public static final String removeAllPackage(String fqn) {
        return REMOVE_PACKAGE_REGEX.matcher(fqn).replaceAll("");
    }

    public static String guessPackage(String fqn) {
        return substringBeforeLast(fqn, ".", "");
    }

    public static String guessName(String fqn) {
        return guessFqnLastName(fqn);
    }

    public static String trimStart(String text, String prefix) {
        if (text.startsWith(prefix)) {
            return text.substring(prefix.length());
        }
        return text;
    }

    public static boolean startsWith(String str, String prefix) {
        if (null == str) {
            return false;
        }
        return str.startsWith(prefix);
    }

    public static String cutOff(String text, int length) {
        if (null == text || text.length() <= length) {
            return text;
        }
        int suffixLength = 3;
        if (length < suffixLength) {
            return text.substring(0, length);
        } else {
            return text.substring(0, length - suffixLength) + "...";
        }
    }

    public static final String lastNameAfterDot(String fqn) {
        return substringAfterLast(fqn, ".", null);
    }

    public static String substringBeforeLast(String text, String delimiter, String missingDelimiterValue) {
        int index = text.lastIndexOf(delimiter);
        if (index == -1) {
            return missingDelimiterValue;
        }
        return text.substring(0, index);
    }

    public static String substringBeforeFirst(String text, String delimiter, String missingDelimiterValue) {
        int index = text.indexOf(delimiter);
        if (index == -1) {
            return missingDelimiterValue;
        }
        return text.substring(0, index);
    }

    public static String substringAfterLast(String text, String delimiter, String missingDelimiterValue) {
        int index = text.lastIndexOf(delimiter);
        if (index == -1) {
            return missingDelimiterValue;
        }
        return text.substring(index + delimiter.length());
    }

    public static final String guessFqnLastName(String fqn) {
        return lastNameAfterDot(fqn);
    }

    public static String toPascalCase(String str) {
        return toCamelCase(str, true, '_');
    }

    public static String toCamelCase(String str, boolean capitalizeFirstLetter, char... delimiters) {
        if (null == str || str.isEmpty()) {
            return str;
        }
        str = str.toLowerCase();
        final int strLen = str.length();
        final int[] newCodePoints = new int[strLen];
        int outOffset = 0;
        final Set<Integer> delimiterSet = generateDelimiterSet(delimiters);
        boolean capitalizeNext = false;
        if (capitalizeFirstLetter) {
            capitalizeNext = true;
        }
        for (int index = 0; index < strLen; ) {
            final int codePoint = str.codePointAt(index);

            if (delimiterSet.contains(codePoint)) {
                capitalizeNext = true;
                if (outOffset == 0) {
                    capitalizeNext = false;
                }
                index += Character.charCount(codePoint);
            } else if (capitalizeNext || outOffset == 0 && capitalizeFirstLetter) {
                final int titleCaseCodePoint = Character.toTitleCase(codePoint);
                newCodePoints[outOffset++] = titleCaseCodePoint;
                index += Character.charCount(titleCaseCodePoint);
                capitalizeNext = false;
            } else {
                newCodePoints[outOffset++] = codePoint;
                index += Character.charCount(codePoint);
            }
        }
        if (outOffset != 0) {
            return new String(newCodePoints, 0, outOffset);
        }
        return str;
    }

    private static Set<Integer> generateDelimiterSet(final char[] delimiters) {
        final Set<Integer> delimiterHashSet = new HashSet<>();
        delimiterHashSet.add(Character.codePointAt(new char[]{' '}, 0));
        if (delimiters == null || delimiters.length == 0) {
            return delimiterHashSet;
        }

        for (int index = 0; index < delimiters.length; index++) {
            delimiterHashSet.add(Character.codePointAt(delimiters, index));
        }
        return delimiterHashSet;
    }

    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    public static String[] splitCamelCase(String input) {
        if (input == null || input.isEmpty()) {
            return new String[0];
        }

        StringBuilder current = new StringBuilder();
        List<String> words = new ArrayList<>();

        current.append(input.charAt(0));

        for (int i = 1; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (Character.isUpperCase(ch)) {
                words.add(current.toString());
                current = new StringBuilder();
                current.append(ch);
            } else {
                current.append(ch);
            }
        }

        words.add(current.toString());
        return words.toArray(new String[0]);
    }

    public static String guessFirstWord4Camel(String str) {
        String[] words = splitCamelCase(str);
        if (null == words || words.length == 0) {
            return str;
        }
        return words[0];
    }

    public static String guessSecondWord4Camel(String str) {
        String[] words = splitCamelCase(str);
        if (null == words || words.length < 2) {
            return str;
        }
        return words[1];
    }

    public static String[] splitSnakeCase(String input) {
        if (input == null || input.isEmpty() || !input.contains("_")) {
            return new String[0];
        }
        return input.split("_");
    }

    public static String camelToSnake(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (Character.isUpperCase(ch)) {
                result.append("_").append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    public static String guessFirstWord4Snake(String str) {
        String[] words = splitSnakeCase(str);
        if (null == words || words.length == 0) {
            return str;
        }
        return words[0];
    }

    public static String guessSecondWord4Snake(String str) {
        String[] words = splitSnakeCase(str);
        if (null == words || words.length < 2) {
            return str;
        }
        return words[1];
    }

    public static String guessLastWord4Snake(String str) {
        String[] words = splitSnakeCase(str);
        if (null == words || words.length == 0) {
            return str;
        }
        return words[words.length - 1];
    }

    public static String guessLastWord4Camel(String str) {
        String[] words = splitCamelCase(str);
        if (null == words || words.length == 0) {
            return str;
        }
        return words[words.length - 1];
    }

    public static String trimFirstMatchingSuffix(String str, String... suffixes) {
        if (null == str || str.isEmpty() || null == suffixes || suffixes.length == 0) {
            return str;
        }
        
        for (String suffix : suffixes) {
            if (null != suffix && !suffix.isEmpty() && str.endsWith(suffix)) {
                return str.substring(0, str.length() - suffix.length());
            }
        }
        return str;
    }

    public static String trim(String str, String prefix, String suffix) {
        if (null == str || str.isEmpty()) {
            return str;
        }
        
        String result = str;
        if (null != prefix && !prefix.isEmpty() && result.startsWith(prefix)) {
            result = result.substring(prefix.length());
        }
        if (null != suffix && !suffix.isEmpty() && result.endsWith(suffix)) {
            result = result.substring(0, result.length() - suffix.length());
        }
        return result;
    }

    public static String trimEnd(String str, String suffix) {
        if (null == str || str.isEmpty()) {
            return str;
        }

        if (null != suffix && !suffix.isEmpty() && str.endsWith(suffix)) {
            return str.substring(0, str.length() - suffix.length());
        }
        return str;
    }

    public static String upperFirstChar(String str) {
        if (null == str || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static String lowerFirstChar(String str) {
        if (null == str || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
}
