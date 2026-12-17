# 在 GitHub Codespaces 中使用 MySQL

此配置启动 Java 17 开发容器和 MySQL 8.0 容器。Maven 与 MySQL 命令行客户端已安装。
数据库自动创建为 `springboot_login`，应用通过环境变量连接，不需要修改本地的 `application.yml`。
首次创建环境时，脚本会自动生成随机密码，保存在 `.devcontainer/.secrets/`。
该目录已被 Git 和 Docker 构建忽略，不要强制提交它，也不要分享其中的文件。
重建时会复用原密码，不会自动更换已有数据库的密码。

## 开始使用

1. 将 `.devcontainer` 目录提交并推送到 GitHub 仓库。
2. 在仓库页面选择 **Code → Codespaces → Create codespace**。
   如果已经打开 Codespaces，在命令面板执行 **Codespaces: Rebuild Container**。
3. 等待容器构建完成，在 Codespaces 终端运行：

   ```bash
   mvn spring-boot:run
   ```

4. 在 **Ports** 面板打开 8080 端口对应的网址，保持端口可见性为 **Private**。
5. 通过注册页面创建测试账号，再测试登录。

当前项目使用 Hibernate `ddl-auto: update`，应用首次启动时会创建实体对应的数据表。
此配置不导入 `schema.sql`，因此不会自动创建其中的示例管理员账号，也不会复制本地数据库数据。

## 在终端查看数据库

```bash
mysql -h mysql -u springboot -p springboot_login
```

提示输入密码时，使用 Codespaces 终端环境变量 `SPRING_DATASOURCE_PASSWORD` 的值。
也可以只在自己查看的终端中执行 `printenv SPRING_DATASOURCE_PASSWORD` 查看密码，请勿截图分享。
进入后可以执行：

```sql
SHOW TABLES;
SELECT id, username, email FROM users;
```

数据库主机名为 `mysql`，端口为 `3306`。只在容器内部连接，不需要转发 3306 端口。
用户名 `springboot` 和数据库名可以随配置上传，随机密码仅保留在各自的 Codespace 中。

## 保存和恢复数据

MySQL 数据保存在 Docker 卷 `mysql-data` 中。普通停止和重新启动不会主动清空数据库。
Full Rebuild 会清理 Docker 卷，删除 Codespace 也会丢失其中的数据；新建 Codespace 会创建独立数据库。
密码文件位于工作目录，会在普通重建时保留；请勿在保留旧数据库卷时删除密码文件，
重新生成的密码无法登录使用旧密码的数据库。如果发生这种情况，需要恢复旧密码文件。

如果你已经用之前的固定密码配置初始化过数据库，不能仅靠重建自动更换密码。
请先备份数据，再在新 Codespace 中使用此配置创建新数据库并导入备份。

需要保留数据时，在 Codespaces 终端导出：

```bash
mysqldump -h mysql -u springboot -p --no-tablespaces springboot_login > /workspaces/springboot-login-backup.sql
```

下载备份到本地，尤其是在删除 Codespace 前。备份可能包含用户信息，请不要提交到 GitHub。
重建后，将备份上传到相同路径，再恢复：

```bash
mysql -h mysql -u springboot -p springboot_login < /workspaces/springboot-login-backup.sql
```

参考：[Codespaces 数据持久化](https://docs.github.com/en/codespaces/developing-in-a-codespace/persisting-environment-variables-and-temporary-files)、[重建容器](https://docs.github.com/en/codespaces/developing-in-a-codespace/rebuilding-the-container-in-a-codespace)。
