package lk.jiat.v1.retradeadmin.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {

    private static Date parseDate(String endTime) {
        if (endTime == null) return null;
        try {

            String clean = endTime;
            if (endTime.contains(".")) {
                clean = endTime.substring(0, endTime.indexOf("."));
            }

            if (clean.contains("T")) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
                return sdf.parse(clean);
            } else {

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                return sdf.parse(clean);
            }
        } catch (ParseException e) {
            return null;
        }
    }

    public static boolean isAuctionActive(String endTime) {
        Date end = parseDate(endTime);
        if (end == null) return false;
        return end.after(new Date());
    }

    public static long getTimeLeftMillis(String endTime) {
        Date end = parseDate(endTime);
        if (end == null) return 0;
        long diff = end.getTime() - new Date().getTime();
        return diff > 0 ? diff : 0;
    }

    public static String formatForDisplay(String endTime) {
        Date end = parseDate(endTime);
        if (end == null) return "N/A";
        SimpleDateFormat display = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);
        return display.format(end);
    }
}