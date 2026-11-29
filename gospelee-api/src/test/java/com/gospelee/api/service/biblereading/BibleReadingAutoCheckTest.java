package com.gospelee.api.service.biblereading;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gospelee.api.dto.biblereading.BibleReadingAutoCheckResultDTO;
import com.gospelee.api.entity.AccountBibleRead;
import com.gospelee.api.entity.AccountBibleReadingGoal;
import com.gospelee.api.enums.BibleReadingSource;
import com.gospelee.api.repository.jpa.account.AccountBibleReadRepository;
import com.gospelee.api.repository.jpa.account.AccountBibleReadingGoalMemberRepository;
import com.gospelee.api.repository.jpa.account.AccountBibleReadingGoalRepository;
import com.gospelee.api.repository.jpa.account.AccountRepository;
import com.gospelee.api.service.BibleReadingServiceImpl;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 읽기 방법별 통독 자동 체크: 그 방법을 포함하고 범위 안에 있는 진행 중 통독표에만 기록한다
 */
class BibleReadingAutoCheckTest {

  private static final long UID = 7L;

  private AccountBibleReadingGoalRepository goalRepository;
  private AccountBibleReadRepository readRepository;
  private BibleReadingServiceImpl service;

  @BeforeEach
  void setUp() {
    goalRepository = mock(AccountBibleReadingGoalRepository.class);
    readRepository = mock(AccountBibleReadRepository.class);
    AccountBibleReadingGoalMemberRepository memberRepository = mock(AccountBibleReadingGoalMemberRepository.class);
    when(memberRepository.findAllByAccountUidAndStatusOrderByJoinedAtDesc(UID, "JOINED")).thenReturn(List.of());
    when(readRepository.getCompletedChaptersByGoal(anyLong(), anyLong())).thenReturn(List.of());
    when(readRepository.findFirstByAccountUidAndGoalIdxAndBookAndChapter(anyLong(), anyLong(), anyInt(), anyInt()))
        .thenReturn(Optional.empty());
    service = new BibleReadingServiceImpl(goalRepository, readRepository, memberRepository,
        mock(AccountRepository.class));
  }

  private AccountBibleReadingGoal goal(long idx, String rangeType, String sources) {
    return AccountBibleReadingGoal.builder()
        .idx(idx).accountUid(UID).title("통독" + idx).rangeType(rangeType)
        .startDate(LocalDate.now()).totalChapters(1189).inviteCode("code" + idx)
        .countSources(sources).build();
  }

  @Test
  void 필사는_필사를_포함한_통독표에만_기록한다() {
    when(goalRepository.findAllByAccountUidAndStatusOrderByIdxDesc(UID, "PROGRESS")).thenReturn(List.of(
        goal(1, "ALL", "READ,SWIPE,WRITE"),
        goal(2, "ALL", "READ")));

    List<BibleReadingAutoCheckResultDTO> results = service.autoCheck(UID, 1, 3, BibleReadingSource.WRITE);

    assertEquals(1, results.size());
    assertEquals(1L, results.get(0).getGoalIdx());
    assertTrue(results.get(0).isNewlyChecked());
    ArgumentCaptor<AccountBibleRead> saved = ArgumentCaptor.forClass(AccountBibleRead.class);
    verify(readRepository, times(1)).save(saved.capture());
    assertEquals("WRITE", saved.getValue().getSource());
    assertEquals(1L, saved.getValue().getGoalIdx());
  }

  @Test
  void 범위_밖의_책은_기록하지_않는다() {
    // 신약 통독표에 창세기(1권)
    when(goalRepository.findAllByAccountUidAndStatusOrderByIdxDesc(UID, "PROGRESS"))
        .thenReturn(List.of(goal(1, "NEW", "SWIPE")));

    assertTrue(service.autoCheck(UID, 1, 1, BibleReadingSource.SWIPE).isEmpty());
    verify(readRepository, never()).save(any());
  }

  @Test
  void 이미_체크된_장은_다시_기록하지_않는다() {
    when(goalRepository.findAllByAccountUidAndStatusOrderByIdxDesc(UID, "PROGRESS"))
        .thenReturn(List.of(goal(1, "ALL", "SWIPE")));
    when(readRepository.findFirstByAccountUidAndGoalIdxAndBookAndChapter(UID, 1L, 43, 3))
        .thenReturn(Optional.of(mock(AccountBibleRead.class)));

    List<BibleReadingAutoCheckResultDTO> results = service.autoCheck(UID, 43, 3, BibleReadingSource.SWIPE);

    assertEquals(1, results.size());
    assertFalse(results.get(0).isNewlyChecked());
    verify(readRepository, never()).save(any());
  }

  @Test
  void 없는_장은_무시한다() {
    assertTrue(service.autoCheck(UID, 1, 51, BibleReadingSource.WRITE).isEmpty());
    verify(goalRepository, never()).findAllByAccountUidAndStatusOrderByIdxDesc(eq(UID), any());
  }

  @Test
  void 통독표_읽기_방법_저장값() {
    assertEquals("READ,WRITE", BibleReadingSource.toGoalSources(List.of("write", "READ", "MANUAL", "x")));
    assertEquals("", BibleReadingSource.toGoalSources(List.of()));
    assertEquals(null, BibleReadingSource.toGoalSources(null));
    // 직접 체크는 어떤 통독표든 허용
    assertTrue(goal(1, "ALL", "").countsSource(BibleReadingSource.MANUAL));
    assertFalse(goal(1, "ALL", "").countsSource(BibleReadingSource.READ));
    // 값을 주지 않으면 모두 포함
    assertTrue(goal(1, "ALL", null).countsSource(BibleReadingSource.SWIPE));
  }
}
