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
    public static String generateProCode(String prefix) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));

        String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        return String.format("%s-%s-%s", prefix.substring(0, Math.min(3, prefix.length())).toUpperCase(), dateStr, randomStr);
    }
}
