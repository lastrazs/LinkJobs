package com.linkjobs.dto.linkedin;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LinkedInAuthUrlResponse {
    private String authorizationUrl;
    private String state;
}
