package util;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeUtil {
	
    private static final ZoneId KST_ZONE = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    
    /**
     * 현재 시각을 'yyyy-MM-dd HH:mm:ss' 포맷의 문자열로 반환합니다. (KST 기준)
     * @return 포맷팅된 시각 문자열
     */
    public static String getFormattedCurrentTime() {
    	String formattedTime = LocalDateTime.now(KST_ZONE).format(DATE_TIME_FORMATTER);
    	return "[" + formattedTime + "]";
    }

    
    /**
     * 현재 시각을 초 단위 유닉스 타임스탬프로 반환합니다.
     * @return long 타입의 초 단위 타임스탬프
     */
    public static long getCurrentTimestampSeconds() {
        return Instant.now().getEpochSecond();
    }
    
    
    /**
     * 측정일시 문자열에서 모든 숫자만 추출하여 'yyyymmddhhmmss' 형태의 14자리 문자열로 가정하고 
     * 이를 Timestamp 객체로 변환합니다.
     * @param timestampString 따옴표, 공백, 특수 기호 등이 포함된 날짜/시간 문자열
     * @return 유효한 Timestamp 객체, 파싱 실패 시 null 반환
     */
    public static Timestamp parseDynamicTimestamp(String timestampString) {
        if (timestampString == null || timestampString.isEmpty()) {
            return null;
        }

        String cleanedString = timestampString.replaceAll("[^0-9]", "");
        
        final DateTimeFormatter CLEAN_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss"); 

        if (cleanedString.length() == 14) {
            try {
                LocalDateTime localDateTime = LocalDateTime.parse(cleanedString, CLEAN_DATE_FORMATTER);
                
                return Timestamp.valueOf(localDateTime); 
            } catch (DateTimeParseException e) {
                return null;
            }
        } else {
            return null;
        }
    }
    
}
