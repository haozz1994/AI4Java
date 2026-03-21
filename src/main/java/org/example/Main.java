package org.example;

import org.example.crawler.DoubanCrawler;
import org.example.entity.Movie;
import org.example.util.DbUtil;

import java.util.List;

/**
 * 豆瓣电影 Top250 爬虫程序入口
 * 爬取豆瓣电影 Top250 数据并保存到 MySQL 数据库
 *
 * 使用前请确保：
 * 1. 已安装 MySQL 数据库
 * 2. 已创建数据库（默认使用 douban 数据库）
 * 3. 已配置数据库连接（在 db.setting 文件中）
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("  豆瓣电影 Top250 爬虫程序");
        System.out.println("======================================\n");

        // 1. 检查数据库连接
        System.out.println("[1/4] 检查数据库连接...");
        if (!DbUtil.checkConnection()) {
            System.err.println("数据库连接失败！请检查：");
            System.err.println("  1. MySQL 是否已启动");
            System.err.println("  2. db.setting 配置是否正确");
            System.err.println("  3. 数据库是否存在");

            return;
        }
        System.out.println("数据库连接成功！\n");

        // 2. 创建数据表
        System.out.println("[2/4] 创建数据表...");
        DbUtil.createTable();
        System.out.println();

        // 3. 爬取数据
        System.out.println("[3/4] 开始爬取豆瓣电影 Top250...");
        DoubanCrawler crawler = new DoubanCrawler();
        List<Movie> movies = crawler.crawlAll();
        System.out.println();

        // 4. 保存到数据库
        System.out.println("[4/4] 保存数据到数据库...");
        if (!movies.isEmpty()) {
            DbUtil.saveMovies(movies);
            int savedCount = DbUtil.getMovieCount();
            System.out.println("数据保存完成！数据库中共有 " + savedCount + " 部电影\n");
        } else {
            System.err.println("没有爬取到任何电影数据！\n");
        }

        System.out.println("======================================");
        System.out.println("  程序执行完毕");
        System.out.println("======================================");
    }
}