package org.example.backend.constants;

public class SecurityConstants {

    public static final String JWT_KEY = System.getenv("JWT_KEY");
    public static final String JWT_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer";

}
