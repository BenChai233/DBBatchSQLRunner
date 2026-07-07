# DB Batch SQL Runner

一个简单的桌面工具，用于向同一前缀匹配到的多个 MySQL 数据库批量执行 SQL 脚本。

## 构建

```bash
mvn -q -DskipTests package
```

构建产物：`target/db-batch-sql-runner-1.0.0-shaded.jar`

## 运行

```bash
java -jar target/db-batch-sql-runner-1.0.0-shaded.jar
```

## 说明
- 首次运行会初始化默认环境名称：`local`、`test`、`uat`、`custom`。
- 可以在界面中新增、编辑、保存、删除环境连接信息。
- 环境配置保存在：`~/.dbbatchsqlrunner/config.properties`。
- 可以将 `.sql` 文件拖拽到 SQL File 输入框中。
