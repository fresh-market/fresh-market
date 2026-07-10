package com.example.freshmarket.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class SUtil {

    /**
     * 상품 코드를 생성합니다.
     *
     * @param prefix 카테고리나 브랜드의 짧은 접두사 (예: "FRU", "ELEC")
     * @return 생성된 상품코드 (예: "FRU-260707-A1B2")
     */
    public static String generate(String prefix) {
        // 1. 오늘 날짜 포맷팅 (예: 260707)
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));

        // 2. 고유 난수 4자리 추출 (UUID 활용)
        // UUID는 550e8400-e29b... 형태로 생성되므로 맨 앞 4자리만 잘라서 대문자로 변환
        String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        // 3. 조합 (FRU-260707-A1B2)
        return String.format("%s-%s-%s", prefix.toUpperCase(), dateStr, randomStr);
    }
}
