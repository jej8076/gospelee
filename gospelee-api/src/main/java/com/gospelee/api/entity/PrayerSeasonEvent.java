package com.gospelee.api.entity;

import com.gospelee.api.entity.common.EditInfomation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 포도 전체에 기간으로 적용하는 기도 쪽지 시즌 연출(크리스마스 등).
 * 교회별 트리 이벤트({@link PrayerTreeEvent})와 별개이며, 운영 관리자만 바꾼다(지금은 DB 직접 수정).
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "prayer_season_event")
public class PrayerSeasonEvent extends EditInfomation {

  /** 크리스마스 시즌 코드 */
  public static final String CHRISTMAS = "CHRISTMAS";

  @Id
  @Column(name = "code", length = 30)
  private String code;

  @Column(name = "enabled", nullable = false)
  private boolean enabled;

  @Column(name = "start_at")
  private LocalDateTime startAt;

  @Column(name = "end_at")
  private LocalDateTime endAt;

  public PrayerSeasonEvent(String code, boolean enabled, LocalDateTime startAt,
      LocalDateTime endAt) {
    this.code = code;
    this.enabled = enabled;
    this.startAt = startAt;
    this.endAt = endAt;
  }

  /** 켜져 있고 기간 안인지 (시작/종료가 비어 있으면 그쪽은 제한 없음) */
  public boolean isRunning(LocalDateTime now) {
    return enabled
        && (startAt == null || !now.isBefore(startAt))
        && (endAt == null || !now.isAfter(endAt));
  }
}
