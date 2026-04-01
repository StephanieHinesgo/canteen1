package com.fruitshop.auth.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * 签名密钥，对应 application.yml 中 jwt.secret
     */
    private String secret;

    /**
     * 过期时间（毫秒）
     */
    private long expiration;

    /**
     * 请求头名称，比如 Authorization
     */
    private String header;

    /**
     * token 前缀，比如 Bearer
     */
    private String prefix;

    // 以下是显式 getter/setter，避免依赖 Lombok

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }
}