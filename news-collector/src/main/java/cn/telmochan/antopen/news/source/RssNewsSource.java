package cn.telmochan.antopen.news.source;

import cn.telmochan.antopen.news.model.NewsItem;

import java.util.List;

public interface RssNewsSource {

    List<NewsItem> fetchNews(String feedUrl, String sourceName, int maxItems);
}
