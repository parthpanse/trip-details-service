package com.orionbus.service.routeinfo.helpers;

import com.orionbus.service.routeinfo.controller.outbound.ScheduleResponse;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopSchedule;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.Interval;
import org.joda.time.Period;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.joda.time.format.PeriodFormatter;
import org.joda.time.format.PeriodFormatterBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DurationUtils {

  private static final Logger log = LoggerFactory.getLogger(DurationUtils.class);

  private static final PeriodFormatter DURATION_FORMATTER =
      new PeriodFormatterBuilder()
          .printZeroIfSupported()
          .appendDays()
          .appendLiteral("d")
          .appendSeparator(" ")
          .appendHours()
          .appendLiteral("h")
          .appendSeparator(" ")
          .appendMinutes()
          .appendLiteral("m")
          .toFormatter();

  private DurationUtils() throws UnsupportedOperationException {
    throw new UnsupportedOperationException("Cannot be instantiated");
  }

  public static String getDuration(Object departureDateTime, Object arrivalDateTime) {

    DateTime arrivalDate;
    DateTime departureDate;
    Period period = null;

    if (departureDateTime instanceof ScheduleResponse dep
        && arrivalDateTime instanceof ScheduleResponse arr) {
      arrivalDate = convertToDateTime(arr.getDate(), arr.getTime(), arr.getTimezone());
      departureDate = convertToDateTime(dep.getDate(), dep.getTime(), dep.getTimezone());
    } else if (departureDateTime instanceof J3RouteItineraryStopSchedule dep
        && arrivalDateTime instanceof J3RouteItineraryStopSchedule arr) {
      arrivalDate = convertToDateTime(arr.getDate(), arr.getTime(), null);
      departureDate = convertToDateTime(dep.getDate(), dep.getTime(), null);
    } else {
      arrivalDate = new DateTime(arrivalDateTime);
      departureDate = new DateTime(departureDateTime);
    }

    period = getPeriod(departureDate, arrivalDate);

    String duration = DURATION_FORMATTER.print(period).replace("0d", "");

    return duration.trim();
  }

  private static Period getPeriod(DateTime departureDate, DateTime arrivalDate) {
    Interval interval;
    if (departureDate.isBefore(arrivalDate)) {
      interval = new Interval(departureDate.getMillis(), arrivalDate.getMillis());
    } else {
      interval = new Interval(departureDate.getMillis(), arrivalDate.plusHours(1).getMillis());
    }

    return interval.toPeriod();
  }

  private static DateTime convertToDateTime(String date, String time, String timezone) {
    DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");

    String timeWithSeconds = time.length() >= 8 ? time.substring(0, 8) : time + ":00";

    var dateTime = formatter.parseDateTime((date + " " + timeWithSeconds).trim());
    if (timezone != null) {
      return dateTime.withZone(DateTimeZone.forID(timezone));
    }
    return dateTime;
  }
}
