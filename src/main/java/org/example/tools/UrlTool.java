package org.example.tools;

import org.example.annotation.Tool;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Map;
import java.util.StringJoiner;

@Tool(command = "url", name = "URL 编解码与参数解析", description = "按 UTF-8 处理查询参数",
        parameters = {"action:encode 编码（默认）、decode 解码、parse 解析参数", "input:文本、完整 URL 或查询串"})
public class UrlTool {
    public static String execute(Map<String, String> params) throws UnsupportedEncodingException {
        String input = params.getOrDefault("input", "");
        if (input.isEmpty()) return "错误: 请输入文本";
        try {
            switch (params.getOrDefault("action", "encode")) {
                case "encode": return URLEncoder.encode(input, "UTF-8").replace("+", "%20");
                case "decode": return URLDecoder.decode(input, "UTF-8");
                case "parse": return parseQuery(input);
                default: return "错误: 不支持的 URL 操作";
            }
        } catch (IllegalArgumentException e) {
            return "错误: 无效的百分号编码";
        }
    }

    private static String parseQuery(String input) throws UnsupportedEncodingException {
        String query = input.split("#", 2)[0];
        int start = query.indexOf('?');
        if (start >= 0) query = query.substring(start + 1);
        else if (query.matches("^(?:[a-zA-Z][a-zA-Z0-9+.-]*:)?//.*")) return "没有查询参数";

        StringJoiner result = new StringJoiner("\n").setEmptyValue("没有查询参数");
        for (String item : query.split("&")) {
            if (item.isEmpty()) continue;
            String[] pair = item.split("=", 2);
            String key = URLDecoder.decode(pair[0], "UTF-8");
            String value = pair.length == 2 ? URLDecoder.decode(pair[1], "UTF-8") : "";
            result.add(key + " = " + value);
        }
        return result.toString();
    }
}
