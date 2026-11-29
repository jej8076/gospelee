package com.gospelee.api.dto.biblereading;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BibleReadingCheckRequestDTO {

  // 특정 목표에 귀속시켜 체크할 경우의 목표 idx
  private Long goalIdx;

  @NotNull(message = "성경 책 번호를 지정해주세요.")
  private Integer book;

  @NotEmpty(message = "선택할 장 목록을 지정해주세요.")
  private List<Integer> chapters;

  // "READ" 또는 "UNREAD"
  @NotNull(message = "액션을 지정해주세요. (READ / UNREAD)")
  private String action;

  // 캘린더 읽은 일자 (null이면 오늘)
  private LocalDate readDate;

  // 체크한 곳: MANUAL(통독표 화면, 기본값) 또는 READ(그냥 읽기 버튼)
  private String source;

  @Builder
  public BibleReadingCheckRequestDTO(Long goalIdx, Integer book, List<Integer> chapters,
      String action, LocalDate readDate, String source) {
    this.goalIdx = goalIdx;
    this.book = book;
    this.chapters = chapters;
    this.action = action;
    this.readDate = readDate;
    this.source = source;
  }
}
