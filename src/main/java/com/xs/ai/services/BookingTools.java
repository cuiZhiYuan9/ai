package com.xs.ai.services;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.xs.ai.data.BookingStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.time.LocalDate;
import java.util.function.Function;

@Configuration
public class BookingTools {

	private final FlightBookingService flightBookingService;
    public BookingTools(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }
    @JsonInclude(Include.NON_NULL)
	public record BookingDetails(String bookingNumber, String name, LocalDate date, BookingStatus bookingStatus,
			String from, String to, String bookingClass) {
	}
	//jdk17新特性密封类，如下直接完成get ,set操作，无需手动编写，并且初始化包含两个参数
	public record CancelBookingRequest(String bookingNumber,String name) {}
	@Bean
	@Description("处理机票退订")
	public Function<CancelBookingRequest,String> cancelBooking() {
		return cancelBookingRequest-> {
			//apply调用退订方法
			flightBookingService.cancelBooking(cancelBookingRequest.bookingNumber(), cancelBookingRequest.name());
			return "Booking cancelled successfully";
		};
	}
}
