package cn.telmochan.antopen.news.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "news")
public class NewsSourceConfig {

    private List<RssSource> rssSources = new ArrayList<>();
    private int maxItemsPerSource = 10;

    public List<RssSource> getRssSources() {
        return rssSources;
    }

    public void setRssSources(List<RssSource> rssSources) {
        this.rssSources = rssSources;
    }

    public int getMaxItemsPerSource() {
        return maxItemsPerSource;
    }

    public void setMaxItemsPerSource(int maxItemsPerSource) {
        this.maxItemsPerSource = maxItemsPerSource;
    }

    public static class RssSource {

        private String name;
        private String url;
        private boolean enabled = true;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
