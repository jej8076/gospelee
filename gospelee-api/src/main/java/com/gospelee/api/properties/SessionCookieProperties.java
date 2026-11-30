package com.gospelee.api.properties;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "session.cookie")
public class SessionCookieProperties {

  /** Cookie 이름. 기본 SESSION. */
  private String name = "SESSION";

  /** Cookie Domain. 비어 있으면 미설정 (정확한 호스트만 매칭). domains 와 함께 후보가 된다. */
  private String domain = "";

  /**
   * Cookie Domain 후보들 (예: ".po-do.org", ".podo.gospelee.com"). 요청 주소(Host)가 속한 것을 골라 쓴다.
   * 도메인을 옮기는 동안 옛 주소와 새 주소로 들어온 요청이 각자 맞는 쿠키를 받게 한다. 맞는 것이 없으면 Domain 을 붙이지 않는다.
   */
  private List<String> domains = new ArrayList<>();

  /** Cookie Path. */
  private String path = "/";

  /** Secure 플래그. 운영은 true (HTTPS 필수), 로컬은 false. */
  private boolean secure = false;

  /** SameSite 정책. Lax 권장. */
  private String sameSite = "Lax";

  /** Max-Age (초). 7일 = 604800. */
  private long maxAge = 604800;
}
