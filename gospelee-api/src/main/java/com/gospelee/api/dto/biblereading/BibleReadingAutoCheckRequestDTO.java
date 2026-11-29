package com.gospelee.api.dto.biblereading;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 읽기 방법이 '한 장을 다 읽었다'고 판단했을 때의 자동 체크 요청 (예: 스와이프에서 마지막 절이 보임)
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BibleReadingAutoCheckRequestDTO {

  @NotNull(message = "성경 책 번호를 지정해주세요.")
  private Integer book;

  @NotNull(message = "장을 지정해주세요.")
  private Integer chapter;

  // SWIPE (필사 WRITE 는 서버가 필사 저장 때 직접 처리)
  @NotBlank(message = "읽기 방법을 지정해주세요.")
  private String source;

  @Builder
  public BibleReadingAutoCheckRequestDTO(Integer book, Integer chapter, String source) {
    this.book = book;
    this.chapter = chapter;
    this.source = source;
  }
}
