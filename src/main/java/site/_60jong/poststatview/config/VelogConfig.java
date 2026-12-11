package site._60jong.poststatview.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import site._60jong.poststatview.service.velog.stat.VelogRestTemplate;

@Configuration
public class VelogConfig {

    @Bean
    public VelogRestTemplate velogRestTemplate(
            @Value("${velog.graphql.url:https://v3.velog.io/graphql}") String requestUrl
    ) {
        return new VelogRestTemplate(requestUrl, restTemplate());
    }

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3_000);
        requestFactory.setReadTimeout(5_000);

        return new RestTemplate(requestFactory);
    }
}
