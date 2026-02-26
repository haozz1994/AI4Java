package org.example.crawler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import org.example.entity.Movie;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/**
 * 豆瓣电影 Top250 爬虫
 */
public class DoubanCrawler {

    // 豆瓣 Top250 基础 URL，每页 25 条，共 10 页
    private static final String BASE_URL = "https://movie.douban.com/top250";
    // 请求间隔（毫秒），避免请求过快被封
    private static final int REQUEST_DELAY = 2000;

    /**
     * 爬取所有 Top250 电影
     */
    public List<Movie> crawlAll() {
        List<Movie> allMovies = new ArrayList<>();

        System.out.println("开始爬取豆瓣电影 Top250...");

        // 共 10 页，每页 25 条
        for (int page = 0; page < 10; page++) {
            int start = page * 25;
            String url = BASE_URL + "?start=" + start;

            System.out.println("正在爬取第 " + (page + 1) + "/10 页...");

            try {
                List<Movie> pageMovies = crawlPage(url, start + 1);
                allMovies.addAll(pageMovies);

                // 请求间隔，避免被封
                if (page < 9) {
                    Thread.sleep(REQUEST_DELAY);
                }
            } catch (Exception e) {
                System.err.println("爬取第 " + (page + 1) + " 页失败: " + e.getMessage());
            }
        }

        System.out.println("爬取完成，共获取 " + allMovies.size() + " 部电影");
        return allMovies;
    }

    /**
     * 爬取单页电影数据
     *
     * @param url   页面 URL
     * @param startRank 起始排名
     */
    private List<Movie> crawlPage(String url, int startRank) {
        List<Movie> movies = new ArrayList<>();

        try {
            // 发送 HTTP 请求，设置请求头模拟浏览器
            HttpResponse response = HttpRequest.get(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                    .header("Referer", "https://movie.douban.com/")
                    .timeout(30000)
                    .execute();

            if (response.getStatus() != 200) {
                System.err.println("请求失败，状态码: " + response.getStatus());
                return movies;
            }

            // 解析 HTML
            Document doc = Jsoup.parse(response.body());
            Elements items = doc.select("div.item");

            int rank = startRank;
            for (Element item : items) {
                try {
                    Movie movie = parseMovie(item, rank);
                    if (movie != null) {
                        movies.add(movie);
                        System.out.println("  已解析: [" + rank + "] " + movie.getTitle());
                    }
                    rank++;
                } catch (Exception e) {
                    System.err.println("  解析电影失败 [rank=" + rank + "]: " + e.getMessage());
                    rank++;
                }
            }

        } catch (Exception e) {
            System.err.println("爬取页面失败 [" + url + "]: " + e.getMessage());
        }

        return movies;
    }

    /**
     * 解析单个电影元素
     */
    private Movie parseMovie(Element item, int rank) {
        Movie movie = new Movie();
        movie.setRank(rank);

        try {
            // 海报图片
            Element picElem = item.selectFirst(".pic img");
            if (picElem != null) {
                movie.setPosterUrl(picElem.attr("src"));
            }

            // 详情页链接
            Element hdElem = item.selectFirst(".hd a");
            if (hdElem != null) {
                movie.setDetailUrl(hdElem.attr("href"));
            }

            // 电影标题
            Element titleElem = item.selectFirst(".hd .title");
            if (titleElem != null) {
                String title = titleElem.text().trim();
                // 处理中文名和原名
                String[] titles = title.split("/");
                if (titles.length > 0) {
                    movie.setTitle(titles[0].trim());
                }
                if (titles.length > 1) {
                    movie.setOriginalTitle(titles[1].trim());
                }
            }

            // 其他标题信息（年份、国家、类型）
            Element infoElem = item.selectFirst(".bd p");
            if (infoElem != null) {
                String info = infoElem.text().trim();
                parseMovieInfo(movie, info);
            }

            // 评分
            Element ratingElem = item.selectFirst(".star .rating_num");
            if (ratingElem != null) {
                String ratingStr = ratingElem.text().trim();
                if (StrUtil.isNotBlank(ratingStr)) {
                    movie.setRating(Double.parseDouble(ratingStr));
                }
            }

            // 评价人数
            Element ratingCountElem = item.selectFirst(".star span:last-child");
            if (ratingCountElem != null) {
                String countText = ratingCountElem.text().trim();
                // 提取数字，格式如 "1234567人评价"
                String countStr = countText.replaceAll("[^0-9]", "");
                if (StrUtil.isNotBlank(countStr)) {
                    movie.setRatingCount(Integer.parseInt(countStr));
                }
            }

            // 经典台词
            Element quoteElem = item.selectFirst(".inq");
            if (quoteElem != null) {
                movie.setQuote(quoteElem.text().trim());
            }

            return movie;

        } catch (Exception e) {
            System.err.println("解析电影元素失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 解析电影详细信息（导演、主演、年份、国家、类型）
     */
    private void parseMovieInfo(Movie movie, String info) {
        if (StrUtil.isBlank(info)) {
            return;
        }

        try {
            // 提取导演和主演
            if (info.contains("导演:")) {
                int directorStart = info.indexOf("导演:") + 3;
                int directorEnd = info.indexOf("主演:");
                if (directorEnd == -1) {
                    directorEnd = info.indexOf("<br>");
                }
                if (directorEnd == -1) {
                    // 尝试找年份作为结束
                    directorEnd = info.indexOf("20");
                    if (directorEnd == -1) {
                        directorEnd = info.indexOf("19");
                    }
                }
                if (directorEnd > directorStart) {
                    String director = info.substring(directorStart, directorEnd).trim();
                    movie.setDirector(director);
                }
            }

            // 提取主演
            if (info.contains("主演:")) {
                int actorStart = info.indexOf("主演:") + 3;
                int actorEnd = info.indexOf("/", actorStart);
                if (actorEnd == -1) {
                    actorEnd = info.indexOf("20", actorStart);
                    if (actorEnd == -1) {
                        actorEnd = info.indexOf("19", actorStart);
                    }
                }
                if (actorEnd > actorStart) {
                    String actors = info.substring(actorStart, actorEnd).trim();
                    movie.setActors(actors);
                }
            }

            // 提取年份、国家、类型（通常在第二行）
            String[] parts = info.split("/");
            if (parts.length >= 3) {
                // 最后三部分通常是：年份、国家、类型
                int len = parts.length;
                movie.setGenre(parts[len - 1].trim());
                movie.setCountry(parts[len - 2].trim());
                String yearPart = parts[len - 3].trim();
                // 提取年份（取最后4位数字）
                String year = yearPart.replaceAll(".*?(\\d{4}).*", "$1");
                if (year.matches("\\d{4}")) {
                    movie.setYear(year);
                }
            }

        } catch (Exception e) {
            System.err.println("解析电影信息失败: " + e.getMessage());
        }
    }
}
