package org.example.tools;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import org.example.annotation.Tool;

import java.util.Map;

@Tool(command = "json", name = "JSON 处理", description = "格式化、压缩和字符串转义",
        parameters = {"action:format 格式化（默认）、compact 压缩、escape 转义、unescape 反转义", "input:JSON 或待转义文本"})
public class JsonTool {
    private static final Gson COMPACT = new GsonBuilder().setStrictness(Strictness.STRICT)
            .serializeNulls().disableHtmlEscaping().create();
    private static final Gson PRETTY = COMPACT.newBuilder().setPrettyPrinting().create();

    public static String execute(Map<String, String> params) {
        String input = params.getOrDefault("input", "");
        String action = params.getOrDefault("action", "format");
        if ("escape".equals(action)) return COMPACT.toJson(input);
        if (input.trim().isEmpty()) return "错误: 请输入 JSON";
        try {
            JsonElement value = COMPACT.fromJson(input, JsonElement.class);
            switch (action) {
                case "format": return PRETTY.toJson(value);
                case "compact": return COMPACT.toJson(value);
                case "unescape":
                    if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                        return value.getAsString();
                    }
                    return "错误: 请输入带双引号的 JSON 字符串";
                default: return "错误: 不支持的 JSON 操作";
            }
        } catch (JsonParseException e) {
            return "错误: JSON 格式无效，" + e.getMessage();
        }
    }
}
