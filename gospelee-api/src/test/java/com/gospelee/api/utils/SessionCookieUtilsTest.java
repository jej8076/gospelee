package com.gospelee.api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.gospelee.api.properties.SessionCookieProperties;
import java.util.List;
import org.junit.jupiter.api.Test;

class SessionCookieUtilsTest {

  private static SessionCookieUtils utils(String domain, List<String> domains) {
    SessionCookieProperties p = new SessionCookieProperties();
    p.setDomain(domain);
    p.setDomains(domains);
    return new SessionCookieUtils(p);
  }

  @Test
  void 옛_주소와_새_주소로_들어온_요청은_각자_맞는_쿠키_도메인() {
    SessionCookieUtils u = utils(".po-do.org", List.of(".podo.gospelee.com"));
    assertEquals(".po-do.org", u.domainFor("api.po-do.org"));
    assertEquals(".podo.gospelee.com", u.domainFor("api.podo.gospelee.com"));
    assertEquals(".podo.gospelee.com", u.domainFor("API.PODO.GOSPELEE.COM"));
  }

  @Test
  void 맞는_도메인이_없으면_Domain_을_붙이지_않는다() {
    SessionCookieUtils u = utils(".po-do.org", List.of(".podo.gospelee.com"));
    assertNull(u.domainFor("localhost"));
    assertNull(u.domainFor("evilpo-do.org"));
    assertNull(u.domainFor("gospelee.com"));
  }

  @Test
  void 요청_밖이면_예전처럼_첫_후보() {
    assertEquals(".po-do.org", utils(".po-do.org", List.of()).domainFor(null));
  }

  @Test
  void 후보가_없으면_Domain_없음() {
    assertNull(utils("", List.of()).domainFor("api.po-do.org"));
  }
}
