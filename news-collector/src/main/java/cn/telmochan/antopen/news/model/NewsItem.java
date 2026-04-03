package cn.telmochan.antopen.news.model;

import java.util.Date;

public class NewsItem {

    private String title;
    private String link;
    private String summary;
    private String source;
    private Date publishDate;

    public NewsItem() {
    }

    public NewsItem(String title, String link, String summary, String source, Date publishDate) {
        this.title = title;
        this.link = link;
        this.summary = summary;
        this.source = source;
        this.publishDate = publishDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    @Override
    public String toString() {
        return "NewsItem{" +
                "title='" + title + '\'' +
                ", link='" + link + '\'' +
                ", source='" + source + '\'' +
                '}';
    }
}
