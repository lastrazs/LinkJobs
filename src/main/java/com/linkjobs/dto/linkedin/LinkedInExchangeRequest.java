package com.linkjobs.dto.linkedin;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LinkedInExchangeRequest {

    @NotBlank(message = "El code es obligatorio")
    private String code;

    @NotBlank(message = "El state es obligatorio")
    private String state;
}
