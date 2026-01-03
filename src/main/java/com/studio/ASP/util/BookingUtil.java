package com.studio.ASP.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class BookingUtil {

//    private static final String CHAR_POOL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$*";
	 private static final String CHAR_POOL = "0123456789!@#$*";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd");
    
    public String generateBookingId() {
    	
        // Prefix
        String prefix = "BOOK_AKAAY_STUDIO-";

        // Current date for easy traceability
        String datePart = LocalDateTime.now().format(DATE_FORMAT);

        // 4 random alphanumeric characters
        StringBuilder randomPart = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            randomPart.append(CHAR_POOL.charAt(RANDOM.nextInt(CHAR_POOL.length())));
        }

        return prefix+datePart+"-"+randomPart;
    }
    
    public String generateReceiptId() {
    	
        // Prefix
        String prefix = "AKAAY_STUDIO";

        // Current date for easy traceability
        String datePart = LocalDateTime.now().format(DATE_FORMAT);

        // 4 random alphanumeric characters
        StringBuilder randomPart = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            randomPart.append(CHAR_POOL.charAt(RANDOM.nextInt(CHAR_POOL.length())));
        }

        return prefix+"-"+datePart+"-"+randomPart;
    }

}
