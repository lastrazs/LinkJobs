package com.linkjobs.service;

import com.linkjobs.dto.AuthResponse;
import com.linkjobs.dto.linkedin.LinkedInAuthUrlResponse;
import com.linkjobs.dto.linkedin.LinkedInExchangeRequest;

public interface LinkedInAuthService {
    LinkedInAuthUrlResponse buildAuthorizationUrl();
    AuthResponse authenticateCandidate(LinkedInExchangeRequest request);
}
