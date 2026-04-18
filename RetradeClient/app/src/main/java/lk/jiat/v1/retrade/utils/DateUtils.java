package lk.jiat.v1.retrade.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {

    private static final String DATE_FORMAT =
            "yyyy-MM-dd'T'HH:mm:ss";

    private static Date parseDate(String endTime) {
        if (endTime == null) return null;
        try {
            String clean = endTime;
            if (endTime.contains(".")) {
                clean = endTime.substring(
                        0, endTime.indexOf("."));
            }
            SimpleDateFormat sdf =
                    new SimpleDateFormat(
                            DATE_FORMAT, Locale.US);
            sdf.setTimeZone(TimeZone.getDefault());
            return sdf.parse(clean);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean isAuctionActive(
            String endTime) {
        Date end = parseDate(endTime);
        if (end == null) return false;
        return end.after(new Date());
    }

    public static long getTimeLeftMillis(
            String endTime) {
        Date end = parseDate(endTime);
        if (end == null) return 0;
        long diff = end.getTime() -
                new Date().getTime();
        return diff > 0 ? diff : 0;
    }
}