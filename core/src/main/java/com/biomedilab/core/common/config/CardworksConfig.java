package com.biomedilab.core.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties(CardworksConfig.CardworksProperties.class)
public class CardworksConfig {

    @Bean
    public RestTemplate cardworksRestTemplate(CardworksProperties props) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(props.getConnectTimeoutMs());
        f.setReadTimeout(props.getReadTimeoutMs());
        return new RestTemplate(f);
    }

    @ConfigurationProperties(prefix = "cardworks")
    public static class CardworksProperties {
        private String url = "https://127.0.0.1:7083/biomedilab/apiAccount";
        private String serviceName = "duplicateCheck";
        private String channelId = "6017";
        private String terminalId = "DGMBPLUS";
        private String agentId = " ";
        private String acquirerId = "1000000005";
        private String forwarderId = "1000000005";
        private String currency = "000";
        private int connectTimeoutMs = 5000;
        private int readTimeoutMs = 10000;

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getServiceName() { return serviceName; }
        public void setServiceName(String serviceName) { this.serviceName = serviceName; }
        public String getChannelId() { return channelId; }
        public void setChannelId(String channelId) { this.channelId = channelId; }
        public String getTerminalId() { return terminalId; }
        public void setTerminalId(String terminalId) { this.terminalId = terminalId; }
        public String getAgentId() { return agentId; }
        public void setAgentId(String agentId) { this.agentId = agentId; }
        public String getAcquirerId() { return acquirerId; }
        public void setAcquirerId(String acquirerId) { this.acquirerId = acquirerId; }
        public String getForwarderId() { return forwarderId; }
        public void setForwarderId(String forwarderId) { this.forwarderId = forwarderId; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public int getConnectTimeoutMs() { return connectTimeoutMs; }
        public void setConnectTimeoutMs(int connectTimeoutMs) { this.connectTimeoutMs = connectTimeoutMs; }
        public int getReadTimeoutMs() { return readTimeoutMs; }
        public void setReadTimeoutMs(int readTimeoutMs) { this.readTimeoutMs = readTimeoutMs; }
    }
}


