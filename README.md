# 用户登录验证

软件过程综合实验 V1.0。项目使用 Java 11、Maven 和 JUnit 5，演示基础登录校验及验收测试。

## 运行测试

安装 JDK 11 或更高版本及 Maven，在项目根目录执行：

```sh
mvn test
```

也可以在 IntelliJ IDEA 中打开 `pom.xml` 导入项目，运行 `LoginServiceTest`。

## 验收标准

| 编号 | 场景 | 预期结果 |
| --- | --- | --- |
| AC-1 | 用户名和密码正确 | 返回以 `TOKEN-` 开头的非空字符串 |
| AC-2 | 用户名正确、密码错误 | 返回 `null` |
| AC-3 | 用户名或密码为 `null` 或空字符串 | 返回 `null` |
| AC-4 | 用户名不存在 | 返回 `null` |

`LoginService` 使用本地固定的实验账号与模拟 Token。`LoginServiceTest` 覆盖上述四条验收标准，其中 AC-3 分别检查两个参数的空值和空字符串。

PingCode 开发任务：`LOGIN-2`。
