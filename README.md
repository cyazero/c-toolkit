# c-toolkit

c-toolkit 是一个可扩展的 Java 本地工具箱，可通过 Swing 图形界面或命令行处理 JSON、格式化 SQL、对比文本、转换时区等。两个入口共用同一套工具注册机制，启动时自动发现工具，并按命令名排序。

## 构建与启动

构建需要 JDK 8 和 Maven，打包时会将运行所需的依赖一并写入 JAR。已有可执行 JAR 时，只需 Java 运行环境。当前版本建议将项目和 JAR 放在不含空格的路径下，否则可能无法加载工具。

在项目根目录运行以下命令。

```sh
mvn package
java -jar target/c-toolkit-1.0-SNAPSHOT.jar
```

### 图形界面

无参数时打开图形界面。选择工具，填写参数，点击「执行工具」查看结果。编码和解码只需填写其中一项。

左侧可按名称、命令或功能描述搜索。右侧可切换深色模式，点击「复制结果」会复制完整输出。深色模式仅对当前窗口生效。

| 操作 | macOS | Windows / Linux |
| --- | --- | --- |
| 搜索工具 | ⌘ F | Ctrl + F |
| 执行工具 | ⌘ Enter | Ctrl + Enter |
| 复制全部结果 | ⌘ Shift C | Ctrl + Shift + C |

### 命令行

使用 `--cli` 或简写 `-c` 进入命令行模式。单独传入该选项即可查看当前版本已注册的全部工具、命令名和参数说明。

```sh
java -jar target/c-toolkit-1.0-SNAPSHOT.jar --cli
java -jar target/c-toolkit-1.0-SNAPSHOT.jar -c base64 encode="hello world"
```

第二条命令会先打印工具注册信息，最后一行应为 `aGVsbG8gd29ybGQ=`。

## 常用命令速查

下表列出常用操作。完整列表可在图形界面左侧或[命令行帮助](#命令行)中查看。

参数按 `名称=值` 传入，名称区分大小写。值中包含空格时加引号。程序只按第一个等号拆分，因此可以直接传入末尾带 `=` 的 Base64 字符串。

| 命令 | 参数 | 行为 |
| --- | --- | --- |
| `base64` | `encode` 或 `decode` | 按 UTF-8 编码或解码文本。两项都有值时优先编码 |
| `hash` | `string` | 输出 UTF-8 文本的 MD5 和 SHA-256 十六进制摘要 |
| `json` | `input`、`action` | `format` 格式化、`compact` 压缩、`escape` 转义、`unescape` 反转义 |
| `rsa` | 可选 `keySize` | 生成 RSA 密钥对，默认 2048 位，输出 Base64 格式的公钥和私钥 |
| `shard` | `orderId`，可选 `shards` | 用 Java 字符串哈希值的绝对值对分片数取余。分片数默认 10，请传正整数 |
| `sql` | `input`、`action` | `format` 格式化、`in` 生成 IN 条件、`camel` 转小驼峰、`snake` 转下划线 |
| `text` | `input`、`action`，按需传 `other`、`find`、`replacement` | `unique` 去重、`sort` 排序、`diff` 对比、`replace` 全部替换、`batch` 多组替换 |
| `timestamp` | `date` 或 `timestamp`，可选 `unit`、`fromZone`、`toZone` | 自动识别秒或毫秒，输出日期和毫秒时间戳。优先读取时间戳，均为空时取当前时间 |
| `unicode` | `encode` 或 `decode` | 保留 ASCII 字符，将非 ASCII 字符转为 `\uXXXX` 序列，或反向解码。两项都有值时优先编码 |
| `url` | `input`、`action` | `encode` 编码、`decode` 解码、`parse` 解析查询参数 |

### JSON、URL、SQL 与文本处理

以下命令适用于 Bash 和 Zsh。`action` 可省略，默认执行表中第一项操作。图形界面可以直接在下拉框选择操作。

```sh
JAR=target/c-toolkit-1.0-SNAPSHOT.jar

java -jar "$JAR" -c json input='{"name":"张三","tags":[1,2]}'
java -jar "$JAR" -c json action=compact input='{ "a": 1 }'
java -jar "$JAR" -c json action=escape input='{"a":1}'
java -jar "$JAR" -c json action=unescape input='"{\"a\":1}"'

java -jar "$JAR" -c url input='A+B 中文'
java -jar "$JAR" -c url action=decode input='A%2BB%20%E4%B8%AD%E6%96%87'
java -jar "$JAR" -c url action=parse input='https://example.org/?tag=a&tag=b&q=a%26b#top'

java -jar "$JAR" -c sql input='select id,name from users where id=1'
java -jar "$JAR" -c sql action=in input='001,002,003'
java -jar "$JAR" -c sql action=camel input='order_id, user_name'
java -jar "$JAR" -c sql action=snake input='orderId, userName'

java -jar "$JAR" -c text input=$'b\na\nb'
java -jar "$JAR" -c text action=sort input=$'b\na'
java -jar "$JAR" -c text action=diff input=$'a\nb' other=$'a\nc'
java -jar "$JAR" -c text action=replace input='a.b.c' find='.' replacement='-'
java -jar "$JAR" -c text action=batch input='红苹果和绿叶' find=$'红\n绿' replacement=$'青\n黄'
```

- JSON 转义会生成带外层双引号的字符串，反转义要保留这对引号。
- URL 按 UTF-8 处理。解码时 `+` 表示空格，字面加号写成 `%2B`。解析查询串时保留重复参数及其顺序。
- SQL 的 `in` 接收逗号或换行分隔的值，去除两侧空白，跳过空项，统一按字符串加引号。工具只生成文本，不连接数据库。
- 文本去重保留首次出现的行，排序按字符串升序，对比结果用 `-` 标记删除、`+` 标记新增。替换按字面匹配，`batch` 按行配对并依次执行，后续规则会处理前面的结果。

### 时间与时区

`timestamp` 默认按数字位数识别单位，忽略正负号。10 位及以下按秒，其余按毫秒。早期的毫秒时间戳或较远未来的秒时间戳可用 `unit=ms` 或 `unit=s` 指定。转换结果的第一行是日期，第二行是毫秒时间戳。

`fromZone` 只用于解释输入日期，`toZone` 决定输出日期的时区。两者分别默认为系统时区，支持地区名和固定偏移量。

```sh
JAR=target/c-toolkit-1.0-SNAPSHOT.jar
# 两条命令均输出 2025-01-01 00:00:00 和 1735689600000
java -jar "$JAR" -c timestamp timestamp=1735689600 toZone=UTC
java -jar "$JAR" -c timestamp date='2025-01-01 08:00:00' fromZone=Asia/Shanghai toZone=UTC
```

### 编码、摘要、时间戳与分片

以下示例适用于 Bash 和 Zsh。Unicode 解码时用单引号保留反斜杠。

```sh
JAR=target/c-toolkit-1.0-SNAPSHOT.jar

java -jar "$JAR" -c base64 decode='aGVsbG8gd29ybGQ='
java -jar "$JAR" -c unicode encode='你好'
java -jar "$JAR" -c unicode decode='\u4F60\u597D'
java -jar "$JAR" -c hash string=abc

# 日期格式为 yyyy-MM-dd HH:mm:ss，时间戳单位为毫秒
java -jar "$JAR" -c timestamp
java -jar "$JAR" -c timestamp date='2025-01-01 08:00:00'
java -jar "$JAR" -c timestamp timestamp=1735689600000

# 订单 12345 在 8 个分片中落到编号 3
java -jar "$JAR" -c shard orderId=12345 shards=8
```

### RSA 密钥生成

**生成密钥时请注意保密。** 以下命令会把完整私钥打印到终端，请避免在共享屏幕或会收集输出的环境中运行。

```sh
java -jar target/c-toolkit-1.0-SNAPSHOT.jar -c rsa keySize=2048
```

## 当前限制

- 命令行会将注册信息和结果一起写入标准输出。未知命令或参数错误也可能返回退出码 0，脚本应额外检查输出。
- 部分无效日期会被自动调整，例如输入 `2025-02-29 00:00:00` 会得到 2 月 28 日。
- 当订单号的 Java 哈希值为 `Integer.MIN_VALUE` 时，分片编号可能为负数。
- Unicode 解码遇到 `\u0024`（美元符号）或 `\u005C`（反斜杠）时可能报错。

## 添加工具

在 [工具包](src/main/java/org/example/tools/) 下新建一个类，例如 `EchoTool.java`。两个入口都会扫描该包，使用 `@Tool` 中的命令名和参数说明。命令名应保持唯一，重复注册会覆盖已有实现。

```java
package org.example.tools;

import java.util.Map;
import org.example.annotation.Tool;
import org.example.annotation.ToolMethod;

@Tool(command = "echo", name = "文本回显",
      description = "原样返回输入内容", parameters = {"text:输入文本"})
public class EchoTool {
    @ToolMethod
    public static String execute(Map<String, String> params) {
        return params.getOrDefault("text", "");
    }
}
```

重新运行 `mvn package`，再执行 `java -jar target/c-toolkit-1.0-SNAPSHOT.jar -c echo text=hello`，最后一行应为 `hello`。若使用实例方法，工具类需要提供可访问的无参构造器。注册和调用逻辑见 [ToolRegistry.java](src/main/java/org/example/core/ToolRegistry.java)。
