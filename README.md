# 用户登录验证

软件过程综合实验 V1.0。项目使用 Java 11、Maven 和 JUnit 5，演示基础登录校验及验收测试。

## 运行测试

安装 JDK 11 或更高版本及 Maven，在项目根目录执行：

```sh
mvn test
```

也可以在 IntelliJ IDEA 中打开 `pom.xml` 导入项目，运行 `LoginServiceTest`。

## 核对测试结果

V1.0 的 4 条验收标准对应 7 个测试实例。AC-3 使用参数化测试，分别将用户名和密码设为 `null` 或空字符串，另一项保持有效，因此会运行 4 次。其余 3 条标准各运行 1 次。

全部通过时，Maven 的测试摘要应为 `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0`。如有失败，可在 `target/surefire-reports/com.demo.LoginServiceTest.txt` 中查看断言详情。

## 验收标准

| 编号 | 场景 | 预期结果 | 测试方法 |
| --- | --- | --- | --- |
| AC-1 | 用户名和密码正确 | 返回以 `TOKEN-` 开头的非空字符串 | `validLoginReturnsToken` |
| AC-2 | 用户名正确、密码错误 | 返回 `null` | `wrongPasswordReturnsNull` |
| AC-3 | 用户名或密码为 `null` 或空字符串 | 返回 `null` | `missingUsernameReturnsNull`, `missingPasswordReturnsNull` |
| AC-4 | 用户名不存在 | 返回 `null` | `unknownUserReturnsNull` |

`LoginService` 使用本地固定的实验账号与模拟 Token。

PingCode 开发任务：`LOGIN-2`。
