# 图书借阅管理系统

游客可以按书名、作者或分类查书。读者登录后可以借书、还书、查看自己的记录，管理员可以维护书目和库存。前端页面随 Spring Boot 一起启动。

![图书目录首页，按编号升序显示书名、作者、分类和可借册数](screenshots/01-book-list.png)

### 主要功能

| 功能 | 处理规则 |
| --- | --- |
| 图书查询 | 目录按图书编号升序排列，页面每次显示 6 条。分类统计按在架书目种数计算，同一条书目有 3 册也只计 1 种。 |
| 借书 | 只有库存大于 0 才能借出。同一本书归还前不能重复借，每人默认最多同时借 5 本，可通过 `app.max-books` 调整。 |
| 还书 | 只能归还自己的未还记录。还书成功后恢复 1 册库存，重复提交不会多加库存。 |
| 借阅记录 | 可筛选未还记录。查询时，借出超过 30 天且尚未归还的书会显示“已超期”。 |
| 图书管理 | 管理员可以新增图书、修改信息和库存、下架图书。还有人未还时不能下架。 |

### 技术栈

- 后端采用 Java 17、Spring Boot 3.0.2、MyBatis Spring Boot Starter 3.0.2 和 MySQL 8.0。用户密码使用 BCrypt 哈希存储，登录后签发 JWT。
- 前端使用 Vue 3 和 Axios，页面与脚本位于 `src/main/resources/static/`，无需单独安装 Node.js。
- Maven 管理依赖，JUnit 5 和 Mockito 用于单元测试，JaCoCo 统计覆盖率。

## 查书与登录

### 按书名或作者查询

在“图书查询”中输入“三体”，点击“查询”。图中只有一条匹配记录，可借册数显示“已借完”，借阅按钮不可用。

![搜索三体，查询结果显示已借完](screenshots/02-search.png)

### 注册与登录

首次使用时点击右上角“注册”，用新账号登录。用户名为 2～20 个字符，密码为 6～60 个字符，按 UTF-8 编码不超过 72 字节。

![从图书查询页打开登录窗口](screenshots/03-login.png)

## 个人信息与借还记录

### 查看个人信息

点击右上角的用户名可查看身份、编号并更换头像。支持 JPG 和 PNG，单个文件不超过 2 MB，宽和高各不超过 4096 像素。

![读者个人信息窗口和更换头像入口](screenshots/04-profile.png)

### 借书与还书

在目录中选一本有库存的书，点击“借阅”。进入“我的借阅”，勾选“只看未还”即可找到待还图书。点击“还书”后，记录会保留并显示归还时间。

![我的借阅中同时显示小王子的未还记录和其他图书的已还记录](screenshots/05-borrow-records.png)

## 图书管理与本地运行

管理员登录后可点击“添加图书”，也可以在每行右侧修改或删除图书。“删除”只把书从目录下架，已有借阅记录仍能显示书名。

![管理员在图书目录中查看添加、修改和删除入口](screenshots/06-admin-management.png)

### 首次运行

1. 准备 JDK 17、Maven 3 和 MySQL 8.0。启动 MySQL，在 DataGrip 或 MySQL 客户端执行根目录的 `library.sql`。脚本会创建 `library_borrow` 库、三张表、12 条书目和一个本地演示管理员。
2. 在 IDEA 打开含 `pom.xml` 的目录，等待 Maven 加载完成。打开 `SpringbootWeb01Application` 的运行配置，在“环境变量”中设置 `DB_USER` 和 `DB_PASSWORD`，分别填写本机 MySQL 用户名和密码。默认连接 `localhost:3306`，连接配置在 `src/main/resources/application.properties`。
3. 运行 `com.itheima.SpringbootWeb01Application` 的 `main` 方法。也可以在已设置上述环境变量的终端中，进入项目根目录执行 `mvn spring-boot:run`。
4. 浏览器打开 [http://localhost:8080/](http://localhost:8080/)。普通读者通过网页注册。新库的管理员演示账号为 `admin`，密码为 `book123456`，仅供本地演示。

### 数据库升级与重置

- 新库只需执行 `library.sql`。再次导入会保留已有记录，不会重置库存或给旧表补列。
- 升级前先备份。若旧库缺少 `sys_user.updated_at`，且 `book`、`borrow_record` 都缺少 `created_at` 和 `updated_at`，执行一次 `library_upgrade.sql`。若已有部分字段，只补缺失列。
- 若要重置演示数据，先备份并确认原数据可以清空，再删除本地演示库 `library_borrow`，重新执行 `library.sql`。

## 接口说明

完整接口定义见 `openapi.yaml`，在 IDEA 中打开 `book.http` 可以逐条发送请求。登录成功后，从响应的 `data` 取出 JWT，在需登录的请求中添加 `Authorization: Bearer <JWT>`。

| 方法与路径 | 权限 | 参数与结果 |
| --- | --- | --- |
| `POST /register` | 公开 | 提交用户名和密码，返回用户编号 |
| `POST /login` | 公开 | 提交用户名和密码，返回 JWT |
| `GET /user/info` | 登录 | 返回当前用户的个人信息 |
| `POST /user/avatar` | 登录 | 使用表单字段 `file` 上传头像，返回图片路径 |
| `GET /books` | 公开 | 按条件分页，返回总数 `total` 和本页记录 `rows` |
| `GET /books/all` | 公开 | 返回全部在架书目 |
| `GET /books/{id}` | 公开 | 按图书编号查询详情 |
| `GET /books/categories` | 公开 | 返回各分类的在架书目种数 |
| `POST /books` | 管理员 | 提交图书信息，返回新书编号 |
| `PUT /books/{id}` | 管理员 | 按编号修改图书信息 |
| `PUT /books/{id}/stock` | 管理员 | 查询参数 `stock` 指定新的可借册数 |
| `DELETE /books/{id}` | 管理员 | 下架指定图书 |
| `POST /borrow/{bookId}` | 登录 | 按图书编号借书，返回借阅记录编号 |
| `GET /borrow/records` | 登录 | 返回当前用户的借阅记录 |
| `PUT /borrow/{recordId}/return` | 登录 | 按本人的借阅记录编号还书 |

注册和登录使用 JSON 字段 `username`、`password`。新增和修改图书使用 `name`、`author`、`category`、`stock`，库存为 0～100000 的整数。

### 分页查询示例

```http
GET /books?page=1&pageSize=6&keyword=三体&category=科幻
```

`page` 从 1 开始，`pageSize` 取值为 1～100，省略时默认每页 10 条。关键词匹配书名或作者，可与分类条件同时使用。响应包含 `code`、`message` 和 `data`。参数错误或借阅条件不满足时返回 400，登录凭证缺失或失效时返回 401，普通读者维护图书时返回 403。

### 借阅数据如何保持一致

`sys_user` 保存用户，`book` 保存图书和可借册数，`borrow_record` 用用户编号和图书编号关联两者。借书时先锁定用户和图书，再检查未还记录和库存。扣减库存与新增记录在同一事务内完成，任一步失败都会回滚。还书时只有成功将本人记录从未还改为已还，才会恢复库存。

## 测试与覆盖率

在项目根目录执行 `mvn clean test`。本地 **32 项测试全部通过**，失败、错误和跳过均为 0。

| 测试类 | 数量 | 主要检查内容 |
| --- | ---: | --- |
| `BookServiceTest` | 11 | 分页、图书信息、库存校验和下架限制 |
| `BorrowServiceTest` | 11 | 库存不足、重复借还、借阅上限和记录归属 |
| `UserServiceTest` | 8 | 注册、登录、密码校验、个人信息和头像更新 |
| `UserControllerTest` | 2 | 拒绝伪造图片和宽度超过 4096 像素的图片 |

JaCoCo 报告中，`com.itheima.service` 包的指令覆盖率为 **88%**，分支覆盖率为 **70%**。可执行的 108 行中有 95 行被覆盖，行覆盖率约为 **88%**。统计范围为图书、借阅和用户三个 Service 类。

![JaCoCo 报告中的三个 Service 类及合计覆盖率](screenshots/07-jacoco-coverage.png)

报告入口为 `target/site/jacoco/index.html`。若 Windows 下提示缺少执行数据文件，可在 PowerShell 中把数据写到有写入权限的英文路径，再生成报告。以下示例使用 D 盘。

```powershell
mvn clean test "-Djacoco.destFile=D:/jacoco.exec" "-Djacoco.append=false"
mvn org.jacoco:jacoco-maven-plugin:0.8.12:report "-Djacoco.dataFile=D:/jacoco.exec"
```

打开报告后，点击 `com.itheima.service` 查看上图中的明细。单元测试使用 Mockito 模拟依赖，测试结果未涵盖真实 MySQL 环境下的并发压力测试。

### 本地演示

用读者账号借一本有库存的书，回到目录确认可借册数减少，再尝试重复借阅。进入“我的借阅”归还这本书，检查库存是否恢复。最后切换到管理员账号，新增一本演示用书、修改库存并下架。

### 已知限制

头像保存在服务运行目录的 `uploads/avatars/` 下，迁移项目时需要同时迁移文件。JWT 有效期为 12 小时，服务重启会生成新的签名密钥，用户需要重新登录。

参考与 AI 使用说明

项目结构和分层开发参考了黑马程序员 JavaWeb 课程。前端使用 Vue 3 和 Axios。开发过程中使用 ChatGPT 和 Codex 辅助编写前端页面、修改部分后端逻辑、补充测试、排查报错并整理文档。
