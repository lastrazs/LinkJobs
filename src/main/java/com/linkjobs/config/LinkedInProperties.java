package com.linkjobs.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "linkedin")
public class LinkedInProperties {

    private boolean enabled;
    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private String authorizationUri = "https://www.linkedin.com/oauth/v2/authorization";
    private String tokenUri = "https://www.linkedin.com/oauth/v2/accessToken";
    private String userInfoUri = "https://api.linkedin.com/v2/userinfo";
    private List<String> scopes = List.of("openid", "profile", "email");
}
