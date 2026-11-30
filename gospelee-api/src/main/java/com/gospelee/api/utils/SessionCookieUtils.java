package com.gospelee.api.utils;

import com.gospelee.api.properties.SessionCookieProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SessionCookieUtils {

  private final SessionCookieProperties properties;

  public SessionCookieUtils(SessionCookieProperties properties) {
    this.properties = properties;
  }

  /**
   * 세션 쿠키를 응답에 추가한다.
   */
  public void setSessionCookie(HttpServletResponse response, String sessionId) {
    String cookieValue = buildCookieHeader(sessionId, properties.getMaxAge());
    response.addHeader("Set-Cookie", cookieValue);
  }

  /**
   * 세션 쿠키를 만료시킨다 (값을 비우고 Max-Age=0).
   */
  public void clearSessionCookie(HttpServletResponse response) {
    String cookieValue = buildCookieHeader("", 0);
    response.addHeader("Set-Cookie", cookieValue);
  }

  /**
   * 요청에서 세션 ID를 추출한다.
   */
  public String extractSessionId(HttpServletRequest request) {
    Cookie[] cookies = request.getCookies();
    if (cookies == null) {
      return null;
    }
    for (Cookie cookie : cookies) {
      if (properties.getName().equals(cookie.getName())) {
        String value = cookie.getValue();
        return (value == null || value.isBlank()) ? null : value;
      }
    }
    return null;
  }

  private String buildCookieHeader(String value, long maxAgeSeconds) {
    StringBuilder sb = new StringBuilder();
    sb.append(properties.getName()).append('=').append(value);
    sb.append("; Path=").append(properties.getPath());
    sb.append("; Max-Age=").append(maxAgeSeconds);
    sb.append("; HttpOnly");
    if (properties.isSecure()) {
      sb.append("; Secure");
    }
    if (properties.getSameSite() != null && !properties.getSameSite().isBlank()) {
      sb.append("; SameSite=").append(properties.getSameSite());
    }
    String domain = domainFor(currentHost());
    if (domain != null) {
      sb.append("; Domain=").append(domain);
    }
    return sb.toString();
  }

  /**
   * 요청 주소(host)에 맞는 Cookie Domain. 후보(domain, domains) 중 host 가 그 도메인이거나 그 아래 주소인 것.
   * 맞는 것이 없으면 null (Domain 없이 그 호스트만). host 를 모르면(요청 밖) 예전처럼 domain 그대로.
   */
  String domainFor(String host) {
    List<String> candidates = new ArrayList<>();
    if (properties.getDomain() != null && !properties.getDomain().isBlank()) {
      candidates.add(properties.getDomain().trim());
    }
    if (properties.getDomains() != null) {
      for (String d : properties.getDomains()) {
        if (d != null && !d.isBlank()) {
          candidates.add(d.trim());
        }
      }
    }
    if (candidates.isEmpty()) {
      return null;
    }
    if (host == null || host.isBlank()) {
      return candidates.get(0);
    }
    String h = host.toLowerCase();
    for (String d : candidates) {
      String bare = (d.startsWith(".") ? d.substring(1) : d).toLowerCase();
      if (h.equals(bare) || h.endsWith("." + bare)) {
        return d;
      }
    }
    return null;
  }

  private static String currentHost() {
    if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
      return attrs.getRequest().getServerName();
    }
    return null;
  }
}
