package cn.telmochan.antopen.news.source;

import cn.telmochan.antopen.news.model.NewsItem;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class RssNewsSourceImpl implements RssNewsSource {

    private static final Logger logger = LoggerFactory.getLogger(RssNewsSourceImpl.class);

    @Override
    public List<NewsItem> fetchNews(String feedUrl, String sourceName, int maxItems) {
        List<NewsItem> items = new ArrayList<>();
        try {
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed feed = input.build(new XmlReader(new URL(feedUrl)));
            List<SyndEntry> entries = feed.getEntries();

            int limit = Math.min(entries.size(), maxItems);
            for (int i = 0; i < limit; i++) {
                SyndEntry entry = entries.get(i);
                NewsItem newsItem = new NewsItem();
                newsItem.setTitle(entry.getTitle());
                newsItem.setLink(entry.getLink());
                newsItem.setSource(sourceName);
                newsItem.setPublishDate(entry.getPublishedDate());

                String description = "";
                if (entry.getDescription() != null) {
                    description = entry.getDescription().getValue();
                }
                newsItem.setSummary(cleanHtml(description));
                items.add(newsItem);
            }

            logger.info("从 [{}] 成功抓取 {} 条新闻", sourceName, items.size());
        } catch (Exception e) {
            logger.error("从 [{}] 抓取新闻失败: {}", sourceName, e.getMessage(), e);
        }
        return items;
    }

    private String cleanHtml(String html) {
        if (StringUtils.isBlank(html)) {
            return "";
        }
        String text = Jsoup.parse(html).text();
        if (text.length() > 200) {
            text = text.substring(0, 200) + "...";
        }
        return text;
    }
}
