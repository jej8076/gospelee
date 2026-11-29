package com.gospelee.api.dto.biblereading;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 자동 체크 결과: 체크된 통독표 하나
 */
@Getter
@AllArgsConstructor
public class BibleReadingAutoCheckResultDTO {

  private Long goalIdx;
  private String title;
  // 이번 요청으로 새로 체크됐는지 (false 면 이미 체크돼 있던 장)
  private boolean newlyChecked;
}
