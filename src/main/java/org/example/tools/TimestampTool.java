package org.example.tools;

import org.example.annotation.Tool;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Tool(command = "timestamp", name = "时间戳日期与时区转换", description = "日期与秒、毫秒时间戳互转",
        parameters = {"date:日期 yyyy-MM-dd HH:mm:ss（默认当前时间）", "timestamp:秒或毫秒时间戳，优先于日期",
                "unit:auto 自动识别（默认）、s 秒、ms 毫秒", "fromZone:日期来源时区，默认系统时区",
                "toZone:输出时区，如 UTC、Asia/Shanghai、+08:00，默认系统时区"})
public class TimestampTool {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String execute(Map<String, String> params) {
        try {
            String date = params.getOrDefault("date", "");
            String timestamp = params.getOrDefault("timestamp", "");
            String unit = params.getOrDefault("unit", "auto");
            Instant instant;
            if (!timestamp.isEmpty()) {
                instant = parseTimestamp(timestamp, unit);
            } else if (date.isEmpty()) {
                instant = Instant.now();
            } else {
                instant = LocalDateTime.parse(date, FORMATTER).atZone(zone(params.get("fromZone"))).toInstant();
            }
            return render(instant, zone(params.get("toZone")));
        } catch (DateTimeException | NumberFormatException | ArithmeticException e) {
            return "错误: 请检查日期、时间戳和时区，" + e.getMessage();
        }
    }

    private static ZoneId zone(String id) {
        return id == null || id.trim().isEmpty() ? ZoneId.systemDefault() : ZoneId.of(id.trim());
    }

    private static Instant parseTimestamp(String text, String unit) {
        long value = Long.parseLong(text);
        switch (unit) {
            case "":
            case "auto":
                return text.matches("[+-]?[0-9]{1,10}") ? Instant.ofEpochSecond(value) : Instant.ofEpochMilli(value);
            case "s": return Instant.ofEpochSecond(value);
            case "ms": return Instant.ofEpochMilli(value);
            default: throw new DateTimeException("unit 仅支持 auto、s、ms");
        }
    }

    private static String render(Instant instant, ZoneId zone) {
        return FORMATTER.format(instant.atZone(zone)) + "\n" + instant.toEpochMilli();
    }

    public static String dateToTimestamp(String dateString) {
        Instant instant = dateString == null || dateString.isEmpty() ? Instant.now()
                : LocalDateTime.parse(dateString, FORMATTER).atZone(ZoneId.systemDefault()).toInstant();
        return render(instant, ZoneId.systemDefault());
    }

    public static String timestampToDate(String timestampString) {
        return render(Instant.ofEpochMilli(Long.parseLong(timestampString)), ZoneId.systemDefault());
    }
}
