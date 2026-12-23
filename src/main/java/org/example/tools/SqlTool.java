package org.example.tools;

import com.github.vertical_blank.sqlformatter.SqlFormatter;
import org.example.annotation.Tool;

import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Tool(command = "sql", name = "SQL 与字段名转换", description = "格式化 SQL、生成 IN 条件或转换字段名",
        parameters = {"action:format 格式化（默认）、in 生成 IN、camel 转小驼峰、snake 转下划线",
                "input:SQL、逗号或换行分隔的值、字段名列表"})
public class SqlTool {
    private static final Pattern NAME = Pattern.compile("[a-zA-Z][a-zA-Z0-9_]*");

    public static String execute(Map<String, String> params) {
        String input = params.getOrDefault("input", "");
        if (input.trim().isEmpty()) return "错误: 请输入内容";
        switch (params.getOrDefault("action", "format")) {
            case "format": return SqlFormatter.format(input);
            case "in":
                StringJoiner values = new StringJoiner(", ", "IN (", ")").setEmptyValue("错误: 请输入值");
                for (String item : input.split("[,\\r\\n]")) {
                    String value = item.trim();
                    if (!value.isEmpty()) values.add("'" + value.replace("'", "''") + "'");
                }
                return values.toString();
            case "camel": return convertNames(input, true);
            case "snake": return convertNames(input, false);
            default: return "错误: 不支持的 SQL 操作";
        }
    }

    private static String convertNames(String input, boolean camel) {
        Matcher matcher = NAME.matcher(input);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String snake = matcher.group().replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                    .replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
            matcher.appendReplacement(result, camel ? toCamel(snake) : snake);
        }
        return matcher.appendTail(result).toString();
    }

    private static String toCamel(String snake) {
        StringBuilder result = new StringBuilder();
        for (String part : snake.split("_+")) {
            if (result.length() == 0) result.append(part);
            else result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return result.toString();
    }
}
