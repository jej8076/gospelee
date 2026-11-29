package com.gospelee.api.enums;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 성경 통독 기록의 읽은 방법.
 * <p>
 * 통독표(목표)마다 집계에 포함할 방법을 고른다(READ·SWIPE·WRITE). MANUAL(통독표 화면에서 직접 체크)은 항상 허용한다.
 * <ul>
 *   <li>READ: 그냥 읽기 화면의 '읽음 체크' 버튼</li>
 *   <li>SWIPE: 스와이프하여 읽기에서 장의 마지막 절이 보이면 자동</li>
 *   <li>WRITE: 성경 필사로 한 장을 끝까지 쓰면 자동</li>
 * </ul>
 */
public enum BibleReadingSource {
  MANUAL, READ, SWIPE, WRITE;

  /** 통독표에서 고를 수 있는 방법 (MANUAL 제외) */
  public static final List<BibleReadingSource> SELECTABLE = List.of(READ, SWIPE, WRITE);

  /** 새 통독표의 기본값: 모두 포함 */
  public static final String DEFAULT_GOAL_SOURCES = "READ,SWIPE,WRITE";

  public static BibleReadingSource fromCode(String code, BibleReadingSource fallback) {
    if (code == null || code.isBlank()) {
      return fallback;
    }
    return Arrays.stream(values())
        .filter(s -> s.name().equalsIgnoreCase(code.trim()))
        .findFirst()
        .orElse(fallback);
  }

  /** 요청 목록을 저장용 문자열로. 고를 수 없는 값은 버리고, 비면 null(=기본값 사용) */
  public static String toGoalSources(List<String> codes) {
    if (codes == null) {
      return null;
    }
    Set<String> picked = codes.stream()
        .map(c -> fromCode(c, null))
        .filter(s -> s != null && SELECTABLE.contains(s))
        .map(Enum::name)
        .collect(Collectors.toCollection(LinkedHashSet::new));
    // 순서를 READ, SWIPE, WRITE 로 고정
    return SELECTABLE.stream().map(Enum::name).filter(picked::contains)
        .collect(Collectors.joining(","));
  }

  public static List<String> parseGoalSources(String stored) {
    if (stored == null || stored.isBlank()) {
      return List.of();
    }
    return Arrays.stream(stored.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toList());
  }
}
