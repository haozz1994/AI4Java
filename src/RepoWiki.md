# RepoWiki - 豆瓣电影 Top250 爬虫

## 项目概述

这是一个基于 Java 的豆瓣电影 Top250 爬虫项目，使用 Jsoup 进行 HTML 解析，通过 Hutool 工具库进行 HTTP 请求和数据库操作，将爬取的电影数据保存到 MySQL 数据库。

## 技术栈

- **Java 8** - 编程语言
- **Maven** - 项目构建工具
- **Hutool 5.8.21** - Java 工具库（HTTP、数据库操作）
- **Jsoup 1.16.2** - HTML 解析器
- **MySQL 8.0** - 数据存储

## 项目结构

```
src/
├── main/
│   ├── java/org/example/
│   │   ├── Main.java                    # 程序入口
│   │   ├── entity/
│   │   │   └── Movie.java               # 电影实体类
│   │   ├── crawler/
│   │   │   └── DoubanCrawler.java       # 豆瓣爬虫实现
│   │   └── util/
│   │       └── DbUtil.java              # 数据库工具类
│   └── resources/
│       └── db.setting                   # 数据库配置
├── test/
│   └── java/
└── RepoWiki.md                          # 项目文档
pom.xml                                    # Maven 配置
```

## 核心功能

### 1. 爬虫功能 (DoubanCrawler)

| 方法 | 说明 | 参数 | 返回值 |
|------|------|------|--------|
| `crawlAll()` | 爬取全部 Top250 电影 | 无 | `List<Movie>` |
| `crawlPage(url, startRank)` | 爬取单页数据 | url: 页面URL, startRank: 起始排名 | `List<Movie>` |
| `parseMovie(item, rank)` | 解析单个电影元素 | item: HTML元素, rank: 排名 | `Movie` |
| `parseMovieInfo(movie, info)` | 解析电影详细信息 | movie: 电影对象, info: 信息文本 | void |

**爬取字段：**
- 排名 (rank)
- 电影名称 (title)
- 原名 (originalTitle)
- 导演 (director)
- 主演 (actors)
- 年份 (year)
- 国家/地区 (country)
- 类型 (genre)
- 评分 (rating)
- 评价人数 (ratingCount)
- 经典台词 (quote)
- 海报链接 (posterUrl)
- 详情页链接 (detailUrl)

### 2. 数据实体 (Movie)

```java
public class Movie {
    private Integer rank;           // 排名
    private String title;           // 电影名称
    private String originalTitle;   // 原名
    private String director;        // 导演
    private String actors;          // 主演
    private String year;            // 年份
    private String country;         // 国家/地区
    private String genre;           // 类型
    private Double rating;          // 评分
    private Integer ratingCount;    // 评价人数
    private String quote;           // 经典台词
    private String posterUrl;       // 海报链接
    private String detailUrl;       // 详情页链接
}
```

### 3. 数据库操作 (DbUtil)

| 方法 | 说明 | 参数 | 返回值 |
|------|------|------|--------|
| `createTable()` | 创建电影数据表 | 无 | void |
| `clearTable()` | 清空表数据 | 无 | void |
| `saveMovie(movie)` | 保存单部电影 | movie: Movie对象 | void |
| `saveMovies(movies)` | 批量保存电影 | movies: List<Movie> | void |
| `getMovieCount()` | 获取电影数量 | 无 | int |
| `checkConnection()` | 检查数据库连接 | 无 | boolean |

**数据表结构：**

```sql
CREATE TABLE douban_top250 (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rank_num INT COMMENT '排名',
    title VARCHAR(255) COMMENT '电影名称',
    original_title VARCHAR(255) COMMENT '原名',
    director VARCHAR(255) COMMENT '导演',
    actors TEXT COMMENT '主演',
    year VARCHAR(20) COMMENT '年份',
    country VARCHAR(100) COMMENT '国家/地区',
    genre VARCHAR(100) COMMENT '类型',
    rating DECIMAL(3,1) COMMENT '评分',
    rating_count INT COMMENT '评价人数',
    quote TEXT COMMENT '经典台词',
    poster_url TEXT COMMENT '海报链接',
    detail_url TEXT COMMENT '详情页链接',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 配置说明

### 数据库配置 (db.setting)

```properties
url = jdbc:mysql://localhost:3306/douban?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
user = root
pass = 123456
driver = com.mysql.cj.jdbc.Driver
```

**配置项说明：**
- `url` - JDBC 连接 URL，需修改数据库名、主机和端口
- `user` - 数据库用户名
- `pass` - 数据库密码
- `driver` - JDBC 驱动类名

## 运行流程

```
Main.main()
    ├── [1] DbUtil.checkConnection()      # 检查数据库连接
    ├── [2] DbUtil.createTable()          # 创建数据表
    ├── [3] DoubanCrawler.crawlAll()      # 爬取电影数据
    │       ├── 循环 10 页
    │       │   ├── HttpRequest.get()     # 发送 HTTP 请求
    │       │   ├── Jsoup.parse()         # 解析 HTML
    │       │   └── parseMovie()          # 提取电影信息
    │       └── Thread.sleep(2000)        # 请求间隔
    └── [4] DbUtil.saveMovies()           # 保存到数据库
```

## 使用说明

### 1. 环境准备

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE douban CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### 2. 修改配置

编辑 `src/main/resources/db.setting`，配置正确的数据库连接信息。

### 3. 编译运行

```bash
# 编译
mvn clean compile

# 运行
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## 依赖清单

| 依赖 | 版本 | 用途 |
|------|------|------|
| hutool-all | 5.8.21 | HTTP请求、数据库操作、工具方法 |
| jsoup | 1.16.2 | HTML 解析 |
| mysql-connector-java | 8.0.33 | MySQL 数据库驱动 |

## 注意事项

1. **反爬机制**：豆瓣有反爬机制，程序已设置 2 秒请求间隔，频繁运行可能导致 IP 被暂时封禁
2. **编码问题**：确保数据库使用 utf8mb4 编码以支持特殊字符
3. **网络环境**：需要能够访问豆瓣网站（https://movie.douban.com）

## 扩展建议

- 添加代理支持以应对 IP 封禁
- 实现断点续爬功能
- 添加数据导出功能（Excel/CSV）
- 增加异常重试机制
- 添加日志记录（SLF4J/Logback）
