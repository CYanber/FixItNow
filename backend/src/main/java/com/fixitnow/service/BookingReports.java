package com.fixitnow.service;

import com.fixitnow.dto.EarningsResponse;
import com.fixitnow.dto.RevenueReport;
import com.fixitnow.dto.RevenueReport.Line;
import com.fixitnow.model.Booking;
import com.fixitnow.model.BookingStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Report calculations. Plain functions over a list of bookings, so they are easy to test. */
public final class BookingReports {

    private BookingReports() {
    }

    public static boolean isPaid(Booking b) {
        return b.receiptNo() != null;
    }

    /** Completed but not yet paid by the customer. */
    public static boolean isAwaitingPayment(Booking b) {
        return b.status() == BookingStatus.COMPLETED && !isPaid(b);
    }

    public static EarningsResponse earnings(List<Booking> bookings) {
        return new EarningsResponse(
                sum(bookings, BookingReports::isPaid), count(bookings, BookingReports::isPaid),
                sum(bookings, BookingReports::isAwaitingPayment), count(bookings, BookingReports::isAwaitingPayment));
    }

    public static RevenueReport revenue(List<Booking> bookings, Function<String, String> providerName) {
        List<Booking> paid = bookings.stream().filter(BookingReports::isPaid).toList();
        return new RevenueReport(
                sum(bookings, BookingReports::isPaid), paid.size(),
                sum(bookings, BookingReports::isAwaitingPayment), count(bookings, BookingReports::isAwaitingPayment),
                lines(paid, b -> b.serviceType()),
                lines(paid, b -> providerName.apply(b.providerId())));
    }

    private static List<Line> lines(List<Booking> paid, Function<Booking, String> key) {
        Map<String, List<Booking>> groups = paid.stream().collect(Collectors.groupingBy(key));
        return groups.entrySet().stream()
                .map(e -> new Line(e.getKey(), e.getValue().size(), e.getValue().stream().mapToInt(Booking::price).sum()))
                .sorted(Comparator.comparingInt(Line::amount).reversed())
                .toList();
    }

    private static int sum(List<Booking> bookings, java.util.function.Predicate<Booking> test) {
        return bookings.stream().filter(test).mapToInt(Booking::price).sum();
    }

    private static int count(List<Booking> bookings, java.util.function.Predicate<Booking> test) {
        return (int) bookings.stream().filter(test).count();
    }
}
