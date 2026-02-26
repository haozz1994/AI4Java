package org.example.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.db.Db;
import cn.hutool.db.Entity;
import org.example.entity.Movie;

import java.sql.SQLException;
import java.util.List;

/**
 * 数据库工具类
 */
public class DbUtil {

    private static final String TABLE_NAME = "douban_top250";

    /**
     * 创建电影表
     */
    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "rank_num INT COMMENT '排名'," +
                "title VARCHAR(255) COMMENT '电影名称'," +
                "original_title VARCHAR(255) COMMENT '原名'," +
                "director VARCHAR(255) COMMENT '导演'," +
                "actors TEXT COMMENT '主演'," +
                "year VARCHAR(20) COMMENT '年份'," +
                "country VARCHAR(100) COMMENT '国家/地区'," +
                "genre VARCHAR(100) COMMENT '类型'," +
                "rating DECIMAL(3,1) COMMENT '评分'," +
                "rating_count INT COMMENT '评价人数'," +
                "quote TEXT COMMENT '经典台词'," +
                "poster_url TEXT COMMENT '海报链接'," +
                "detail_url TEXT COMMENT '详情页链接'," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='豆瓣电影Top250'";

        try {
            Db.use().execute(sql);
            System.out.println("数据库表创建成功或已存在");
        } catch (SQLException e) {
            System.err.println("创建表失败: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 清空表数据
     */
    public static void clearTable() {
        try {
            Db.use().execute("TRUNCATE TABLE " + TABLE_NAME);
            System.out.println("表数据已清空");
        } catch (SQLException e) {
            System.err.println("清空表失败: " + e.getMessage());
        }
    }

    /**
     * 保存电影到数据库
     */
    public static void saveMovie(Movie movie) {
        if (movie == null) {
            return;
        }

        try {
            Entity entity = Entity.create(TABLE_NAME)
                    .set("rank_num", movie.getRank())
                    .set("title", movie.getTitle())
                    .set("original_title", movie.getOriginalTitle())
                    .set("director", movie.getDirector())
                    .set("actors", movie.getActors())
                    .set("year", movie.getYear())
                    .set("country", movie.getCountry())
                    .set("genre", movie.getGenre())
                    .set("rating", movie.getRating())
                    .set("rating_count", movie.getRatingCount())
                    .set("quote", movie.getQuote())
                    .set("poster_url", movie.getPosterUrl())
                    .set("detail_url", movie.getDetailUrl());

            Db.use().insert(entity);
        } catch (SQLException e) {
            System.err.println("保存电影失败 [" + movie.getTitle() + "]: " + e.getMessage());
        }
    }

    /**
     * 批量保存电影
     */
    public static void saveMovies(List<Movie> movies) {
        if (movies == null || movies.isEmpty()) {
            return;
        }

        for (Movie movie : movies) {
            saveMovie(movie);
        }
    }

    /**
     * 获取已保存的电影数量
     */
    public static int getMovieCount() {
        try {
            return Db.use().queryNumber("SELECT COUNT(*) FROM " + TABLE_NAME).intValue();
        } catch (SQLException e) {
            System.err.println("获取电影数量失败: " + e.getMessage());
            return 0;
        }
    }

    /**
     * 检查数据库连接
     */
    public static boolean checkConnection() {
        try {
            Db.use().queryNumber("SELECT 1");
            return true;
        } catch (SQLException e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            return false;
        }
    }
}
