package com.linkjobs.dto.linkedin;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LinkedInUserInfoResponse {
    private String sub;
    private String name;
    private String given_name;
    private String family_name;
    private String picture;
    private String email;
    private String locale;
}
