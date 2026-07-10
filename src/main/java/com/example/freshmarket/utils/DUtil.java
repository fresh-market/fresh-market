package com.example.freshmarket.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DUtil {

    /**
     * 입력받은 대상 날짜와 오늘(현재) 날짜의 일(Day) 차이를 계산합니다.
     *
     * @param targetDate 비교할 대상 날짜 (예: 유통기한 마감일)
     * @return 오늘과의 차이 일수
     *         (양수: 타겟이 미래(남은 일수), 음수: 타겟이 과거(지난 일수), 0: 오늘)
     */
    public static long getDaysDifferenceFromNow(LocalDate targetDate) {
        if (targetDate == null) {
            throw new IllegalArgumentException("비교할 대상 날짜가 없습니다.");
        }

        LocalDate today = LocalDate.now();

        // 오늘을 기준으로 대상 날짜까지 며칠 남았는지 계산
        return ChronoUnit.DAYS.between(today, targetDate);
    }
}
