package org.example.tools;

import com.github.difflib.DiffUtils;
import com.github.difflib.UnifiedDiffUtils;
import com.github.difflib.patch.Patch;
import org.example.annotation.Tool;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Tool(command = "text", name = "多行文本处理", description = "去重、排序、差异对比和批量替换",
        parameters = {"action:unique 去重（默认）、sort 升序、diff 对比、replace 全部替换、batch 多组替换",
                "input:原文", "other:对比的新文本", "find:查找文本（batch 每行一组）", "replacement:替换文本（batch 逐行对应，空行删除）"})
public class TextTool {
    public static String execute(Map<String, String> params) {
        String input = params.getOrDefault("input", "");
        String action = params.getOrDefault("action", "unique");
        if ("replace".equals(action)) {
            String find = params.getOrDefault("find", "");
            if (find.isEmpty()) return "错误: 查找文本不能为空";
            return input.replace(find, params.getOrDefault("replacement", ""));
        }
        if ("batch".equals(action)) {
            String[] find = params.getOrDefault("find", "").split("\\R", -1);
            String[] replacements = params.getOrDefault("replacement", "").split("\\R", -1);
            if (find.length != replacements.length) return "错误: 查找与替换的行数必须一致";
            for (int i = 0; i < find.length; i++) {
                if (find[i].isEmpty()) return "错误: 查找文本不能为空";
                input = input.replace(find[i], replacements[i]);
            }
            return input;
        }
        List<String> lines = lines(input);
        switch (action) {
            case "unique": return String.join("\n", new LinkedHashSet<>(lines));
            case "sort":
                Collections.sort(lines);
                return String.join("\n", lines);
            case "diff":
                Patch<String> patch = DiffUtils.diff(lines, lines(params.getOrDefault("other", "")));
                if (patch.getDeltas().isEmpty()) return "文本相同";
                return String.join("\n", UnifiedDiffUtils.generateUnifiedDiff("原文", "新文本", lines, patch, 3));
            default: return "错误: 不支持的文本操作";
        }
    }

    private static List<String> lines(String text) {
        if (text.isEmpty()) return Collections.emptyList();
        return Arrays.asList(text.split("\\R"));
    }
}
