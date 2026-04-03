package cn.telmochan.antopen.news.service;

import cn.telmochan.antopen.news.config.NewsSourceConfig;
import cn.telmochan.antopen.news.model.NewsItem;
import cn.telmochan.antopen.news.source.RssNewsSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NewsCollectorService {

    private static final Logger logger = LoggerFactory.getLogger(NewsCollectorService.class);

    private final NewsSourceConfig newsSourceConfig;
    private final RssNewsSource rssNewsSource;

    public NewsCollectorService(NewsSourceConfig newsSourceConfig, RssNewsSource rssNewsSource) {
        this.newsSourceConfig = newsSourceConfig;
        this.rssNewsSource = rssNewsSource;
    }

    public List<NewsItem> collectAllNews() {
        List<NewsItem> allNews = new ArrayList<>();

        for (NewsSourceConfig.RssSource source : newsSourceConfig.getRssSources()) {
            if (!source.isEnabled()) {
                logger.info("新闻源 [{}] 已禁用，跳过", source.getName());
                continue;
            }

            logger.info("正在从 [{}] 收集新闻...", source.getName());
            List<NewsItem> items = rssNewsSource.fetchNews(
                    source.getUrl(),
                    source.getName(),
                    newsSourceConfig.getMaxItemsPerSource()
            );
            allNews.addAll(items);
        }

        logger.info("共收集到 {} 条要闻", allNews.size());
        return allNews;
    }
}
