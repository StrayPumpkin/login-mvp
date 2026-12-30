# 用户登录验证

软件过程综合实验 V1.1。项目使用 Java 11、Maven 和 JUnit 5，演示基础登录校验及验收测试。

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
| AC-5 | 同一账号连续输错三次密码 | 第三次失败起锁定五分钟 |
| AC-6 | 锁定期间输入正确密码 | 返回 `null`，不延长锁定 |
| AC-7 | 输错不足三次后登录成功 | 返回 Token 并清零计数 |
| AC-8 | 锁定满五分钟后输入正确密码 | 自动解锁并返回 Token |

实验仅使用一个固定账号和模拟 Token。同一 JVM 内的 LoginService 实例通过 static Map 按账号共享失败次数与锁定状态。进程重启后状态清空。未知用户和空输入不计入失败次数。测试通过可控时钟验证解锁边界，无需实际等待五分钟。

PingCode 基础开发任务为 LOGIN-2，账号锁定用户故事为 LOGIN-4。

## 设计与覆盖率

参见[需求、接口契约与三张设计图](docs/design/README.md)。运行 `mvn test` 后打开 `target/site/jacoco/index.html`，进入 LoginService 查看 login 方法行覆盖率。
