# MiniShop

**用于 [west2-online/learn-backend](https://github.com/west2-online/learn-backend) Java 方向的考核**

------

## 目录

- [环境版本](#环境版本)
- [配置说明](#配置说明)
- [数据库初始化](#数据库初始化)
- [启动项目](#启动项目)
- [接口设计](#接口设计)
- [Apifox 测试用例](#apifox-测试用例)
- [自动化测试](#自动化测试)
- [已知问题](#已知问题)
- [项目结构](#项目结构)



## 环境版本

|     组件     |    版本    |
| :----------: | :--------: |
|     JDK      |   **17**   |
|    Maven     |   3.10.1   |
|  SpringBoot  | **3.5.16** |
|   MyBatis    |   3.0.5    |
|    MySql     | **8.0.45** |
|     JJWT     |   0.13.0   |
|    Lombok    |  1.18.46   |
|     Vue      |   3.5.47   |
|     Vite     |   8.4.3    |
| Element Plus |   2.14.9   |



## 配置说明

启动前请将 [application-dev.example.yml](./backend/miniShop/miniShopManagement/src/main/resources/application-dev.example.yml) 更名为  `application-dev.yml`  并将以下字段替换

```yaml
minishop:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: minishop
    username: your_username # <---- 配置你的数据库账号
    password: your_password # <---- 配置你的数据库密码

  jwt:
    user-secret-key: "your_base64_secret_key" # <---- 将密钥签名替换成符合 HS256 要求的密钥
    user-ttl: 1d # JWT 过期时间，可进行更改，默认为一天
    user-token-name: token
```



## 数据库初始化

字段表设计详细请看 [数据库文档设计](./docs/数据库/数据库设计文档.md)

### 在本机 (windows) 导入 [miniShop.sql](./docs/数据库/miniShop.sql) 步骤

按 `Win + R` 打开运行框，输入 `services.msc` 后找到 `MySQL` 进行启动

打开 `MySQL Workbench 8.0 CE` 后

![1](./img/sql/1.png)

![2](./img/sql/2.png)



[miniShop.sql](./docs/数据库/miniShop.sql)：

```mysql
create database if not exists minishop;
use minishop;

drop table if exists `user`;
create table `user` (
    `id` bigint not null auto_increment comment '主键',
    `name` varchar(32) not null comment '姓名',
    `username` varchar(32) not null comment '用户名',
    `password` varchar(64) not null comment '密码',
    `phone` varchar(11) NOT NULL COMMENT '手机号',
    `sex` varchar(2)  NOT NULL COMMENT '性别',
    `create_time` datetime not null comment '创建时间',
    `update_time` datetime not null comment '更新时间',
    primary key (`id`),
    unique key `idx_username` (`username`)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_bin comment='用户表';

drop table if exists `todo`;
create table `todo` (
    `id` bigint not null auto_increment comment '主键',
    `user_id` bigint not null comment '用户ID',
    `title` varchar(64) not null comment '标题',
    `content` text comment '内容',
    `status` int not null default 0 comment '0：未完成，1：已完成',
    `create_time` datetime not null comment '创建时间',
    `update_time` datetime not null comment '更新时间',
    primary key (`id`)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_bin comment='待办事项表';
```



## 启动项目

### 1. windows

#### 1.1 克隆项目

```bash
git clone https://github.com/measure666/miniShop.git
```

#### 1.2 启动后端

打开第一个终端

```bash
cd MiniShop/backend/miniShop/miniShopManagement
mvn spring-boot:run
```

出现以下内容即启动成功

![1](./img/window-start/1.png)

#### 1.3 启动前端

打开第二个终端

```bash
cd MiniShop/front
npm ci # 安装依赖文件 仅首次即可
npm run dev
```

出现以下内容即启动成功

![1](./img/window-start/2.png)

#### 1.4 访问网页

在浏览器搜索 http://localhost:5173/ 
即可访问网页进行登录和注册
![1](./img/app/1.png)

![1](./img/app/2.png)

#### 1.5 停止项目

分别在两个终端按 `Ctrl+C` 即可分别停止前后端
打开任务资源管理器，找到 `mysqld.exe` 右键后点击结束任务即可

### 2. docker

## 接口设计

### 接口速查

| 方法   | 路径                            | 描述             |
| ------ | ------------------------------- | ---------------- |
| POST   | `/user/register`                | 用户注册功能     |
| POST   | `/user/login`                   | 用户登录功能     |
| POST   | `/user/logout`                  | 用户登出功能     |
| GET    | `/user/info`                    | 用户查询个人信息 |
| PUT    | `/user/info`                    | 用户修改个人信息 |
| PUT    | `/user/password`                | 用户修改个人密码 |
| POST   | `/todo`                         | 增加待办         |
| GET    | `/todo/page`                    | 分页查询待办     |
| GET    | `/todo/{id}`                    | 根据 id 查询待办 |
| PUT    | `/todo`                         | 修改待办         |
| PUT    | `/todo/status/{status}?id={id}` | 修改待办状态     |
| DELETE | `/todo?id={id}`                 | 删除待办         |



### 1. User

#### 1.1 用户注册功能

- **功能描述：** 用户输入信息进行注册

- **请求路径：** `POST` /user/register

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |

  **Body**

  |   名称   |  类型  | 是否必须 | 默认值 |   备注   |
  | :------: | :----: | :------: | :----: | :------: |
  | username | String |    是    |        | 用户名称 |
  |   name   | String |    是    |        |   姓名   |
  | password | String |    是    |        |   密码   |
  |  phone   | String |    是    |        |  手机号  |
  |   sex    | String |    是    |        |   性别   |

  

- 返回数据：

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 1.2 用户退出功能

- **功能描述：** 用户退出

- **请求路径：** `POST` /user/logout

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  

- 返回数据：

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 1.3 用户登录功能

- **功能描述：** 用户登录

- **请求路径：**  `POST` /user/login

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |

  **Body**

  |   名称   |  类型  | 是否必须 | 默认值 |   备注   |
  | :------: | :----: | :------: | :----: | :------: |
  | username | String |    是    |        | 用户名称 |
  | password | String |    是    |        |   密码   |

  

- 返回数据：

  | 名称        |  类型   | 是否必须 | 默认值 |      备注      |
  | :---------- | :-----: | :------: | :----: | :------------: |
  | code        | Integer |   必须   |        |  0 失败 1成功  |
  | msg         | String  |  非必须  |        | 成功或错误消息 |
  | data        | Object  |  非必须  |        |  返回的数据体  |
  | \|-id       |  Long   |   必须   |        |     用户id     |
  | \|-username | String  |   必须   |        |    用户名称    |
  | \|-name     | String  |   必须   |        |      姓名      |
  | \|-token    | String  |   必须   |        |      令牌      |
  
  

#### 1.4 用户查询基本信息

- **功能描述：** 用户查询自己的个人基本信息

- **请求路径：** `GET `/user/info

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  

- **返回数据：**

  | 名称        |  类型   | 是否必须 | 默认值 |      备注      |
  | :---------- | :-----: | :------: | :----: | :------------: |
  | code        | Integer |   必须   |        |  0 失败 1成功  |
  | msg         | String  |  非必须  |        | 成功或错误消息 |
  | data        | Object  |  非必须  |        |  返回的数据体  |
  | \|-id       |  Long   |   必须   |        |    用户 id     |
  | \|-username | String  |   必须   |        |  用户账号信息  |
  | \|-name     | String  |   必须   |        |    用户姓名    |
  | \|-phone    | String  |   必须   |        |    用户电话    |
  | \|-sex      | String  |   必须   |        |    用户性别    |

  

#### 1.5 用户修改基本信息

- **功能描述：** 用户修改自己的个人基本信息

- **请求路径：** `PUT` /user/info

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Body**

  | 名称  |  类型  | 是否必须 | 默认值 |  备注  |
  | :---: | :----: | :------: | :----: | :----: |
  | name  | String |    是    |        |  姓名  |
  | phone | String |    是    |        | 手机号 |
  |  sex  | String |    是    |        |  性别  |

  

- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | ---- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 1.6 用户修改密码

- **功能描述：** 用户输入旧密码和新密码来修改自己的账号密码

- **请求路径：** `PUT`/user/password

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Body**

  |    名称     |  类型  | 是否必须 | 默认值 |  备注  |
  | :---------: | :----: | :------: | :----: | :----: |
  | oldPassword | String |    是    |        | 旧密码 |
  | newPassword | String |    是    |        | 新密码 |

  

- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  



### 2. Todo

#### 2.1 新增待办

- **功能描述：** 用户进行创建待办

- **请求路径：** `POST` /todo

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Body**

  |  名称   |  类型  | 是否必须 | 默认值 |   备注   |
  | :-----: | :----: | :------: | :----: | :------: |
  |  title  | String |    是    |        | 待办标题 |
  | content | String |    否    |        | 待办内容 |
  
  
  
- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 2.2 删除待办

- **功能描述：** 用户进行删除待办

- **请求路径：** `DELETE` /todo

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Query **

  | 名称 | 类型 | 是否必须 | 默认值 |  备注  |
  | :--: | :--: | :------: | :----: | :----: |
  |  id  | Long |    是    |        | 待办id |

  

- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 2.3 修改待办

- **功能描述：** 用户进行修改待办

- **请求路径：** `PUT` /todo

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Body**

  |  名称   |  类型  | 是否必须 | 默认值 |   备注   |
  | :-----: | :----: | :------: | :----: | :------: |
  |   id    |  Long  |    是    |        |  待办id  |
  |  title  | String |    是    |        | 待办标题 |
  | content | String |    否    |        | 待办内容 |

  

- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 2.4 修改待办状态

- **功能描述：** 用户进行修改待办状态（完成或未完成）

- **请求路径：** `PUT` /todo/status/{status}?id={id}  `status 只能为 0 或 1`

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Query **

  | 名称 | 类型 | 是否必须 | 默认值 |  备注  |
  | :--: | :--: | :------: | :----: | :----: |
  |  id  | Long |    是    |        | 待办id |

  

- **返回数据：**

  | 名称 |  类型   | 是否必须 | 默认值 |      备注      |
  | :--- | :-----: | :------: | :----: | :------------: |
  | code | Integer |   必须   |        |  0 失败 1成功  |
  | msg  | String  |  非必须  |        | 成功或错误消息 |
  | data | Object  |  非必须  |        |  返回的数据体  |

  

#### 2.5 分页查询

- **功能描述：** 分页展示待办

- **请求路径：** `GET` /todo/page

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  **Query **

  |   名称   |  类型  | 是否必须 | 默认值 |    备注    |
  | :------: | :----: | :------: | :----: | :--------: |
  |   page   |  int   |    是    |   1    |    页码    |
  | pageSize |  int   |    是    |   10   | 每页记录数 |
  |  title   | String |    否    |        |  待办标题  |
  | content  | String |    否    |        |  待办内容  |

  

- **返回数据：**

  | 名称          |     类型      | 是否必须 | 默认值 |      备注      |
  | :------------ | :-----------: | :------: | :----: | :------------: |
  | code          |    Integer    |   必须   |        |  0 失败 1成功  |
  | msg           |    String     |  非必须  |        | 成功或错误消息 |
  | data          |    Object     |  非必须  |        |  返回的数据体  |
  | \|-total      |     long      |   必须   |        |    总记录数    |
  | \|-records    |     List      |   必须   |        | 当前页数据集合 |
  | \|-id         |     Long      |   必须   |        |    待办 id     |
  | \|-userId     |     Long      |   必须   |        |    用户 id     |
  | \|-title      |    String     |   必须   |        |    待办标题    |
  | \|-content    |    String     |   必须   |        |    待办内容    |
  | \|-status     |    Integer    |   必须   |        |    待办状态    |
  | \|-createTime | LocalDateTime |   必须   |        |  待办创建时间  |
  | \|-updateTime | LocalDateTime |   必须   |        |  待办更新时间  |

  

#### 2.6 单条查询

- **功能描述：** 展示待办详细信息

- **请求路径：** `GET` /todo/{id}

- **请求参数：**

  **Header**

  |   参数名称   |      参数值      |
  | :----------: | :--------------: |
  | Content-Type | application/json |
  |    token     |    {{token}}     |

  

- **返回数据：**

  | 名称          |     类型      | 是否必须 | 默认值 |      备注      |
  | :------------ | :-----------: | :------: | :----: | :------------: |
  | code          |    Integer    |   必须   |        |  0 失败 1成功  |
  | msg           |    String     |  非必须  |        | 成功或错误消息 |
  | data          |    Object     |  非必须  |        |  返回的数据体  |
  | \|-id         |     Long      |   必须   |        |    待办 id     |
  | \|-userId     |     Long      |   必须   |        |    用户 id     |
  | \|-title      |    String     |   必须   |        |    待办标题    |
  | \|-content    |    String     |   必须   |        |    待办内容    |
  | \|-status     |    Integer    |   必须   |        |    待办状态    |
  | \|-createTime | LocalDateTime |   必须   |        |  待办创建时间  |
  | \|-updateTime | LocalDateTime |   必须   |        |  待办更新时间  |



## Apifox 测试用例

将 [MiniShop.apifox.json](./docs/apifox/MiniShop.apifox.json) 导入 apifox 即可查看

### 导入详细步骤

![1](./img/apifox/1.png)

![2](./img/apifox/2.png)

![3](./img/apifox/3.png)

![4](./img/apifox/4.png)

![5](./img/apifox/5.png)

![6](./img/apifox/6.png)

按以上步骤后即可看到测试用例，包含 `/user` 和 `/todo` 的12接口和52个已保存测试用例



## 自动化测试

[测试配置](./backend/miniShop/miniShopManagement/src/test/resources/application-test.yml) 使用 H2 内存数据库和 MySQL 兼容模式，测试数据与本地 MySQL 分开

在仓库根目录打开终端运行以下命令

```bash
cd MiniShop/backend/miniShop/miniShopManagement
mvn test
```

|                测试类                |                           覆盖范围                           | 通过数 |
| :----------------------------------: | :----------------------------------------------------------: | :----: |
| `MiniShopManagementApplicationTests` |          应用启动、BCrypt 密码校验、JWT 签名和过期           |   3    |
|         `UserControllerTest`         | 注册登录、资料修改、密码修改、数据库唯一键冲突、令牌过期、退出后不带令牌访问 |   13   |
|         `TodoControllerTest`         | 增删改查、状态切换、分页筛选、非法参数、目标不存在、跨用户操作 |   8    |



## 已知问题

- **退出与改密：** 当前退出接口返回成功，仅通过前端清除当前标签页中的令牌。修改密码后前端也会要求重新登录。服务端尚未主动撤销已签发的 JWT，其他地方保存的旧令牌在过期前仍可能有效。现有退出测试只验证移除令牌后的访问。后期学习 Redis 组件将继续完善这个问题



## 项目结构

```
.
├─backend/                                  # Spring Boot 后端
│  └─miniShop/
│     └─miniShopManagement/                 # 后端 Maven 模块
│      
├─front/                                   # Vue 3 + Vite 前端
│
├─docs/                                    # 项目文档
│  ├─数据库/
│  │  ├─miniShop.sql                        # 建库建表脚本
│  │  └─数据库设计文档.md						# 数据库设计文档
│  └─apifox/
│     └─MiniShop.apifox.json                # Apifox 接口集合
├─img/                                     # README 配图
├─.git/
└─readme.md                                 # 项目说明
```

