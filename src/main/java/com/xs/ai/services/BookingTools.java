package com.xs.ai.services;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.xs.ai.data.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import org.springframework.core.NestedExceptionUtils;

import java.time.LocalDate;
import java.util.function.Function;

@Configuration
public class BookingTools {
    private static final Logger logger = LoggerFactory.getLogger(BookingTools.class);


    private final FlightBookingService flightBookingService;

    public BookingTools(FlightBookingService flightBookingService) {
        this.flightBookingService = flightBookingService;
    }

    @JsonInclude(Include.NON_NULL)
    public record BookingDetails(String bookingNumber, String name, LocalDate date, BookingStatus bookingStatus,
                                 String from, String to, String bookingClass) {
    }

    //jdk17新特性密封类，如下直接完成get ,set操作，无需手动编写，并且初始化包含两个参数
    public record CancelBookingRequest(String bookingNumber, String name) {
    }

    @Bean
    @Description("处理机票退订")
    public Function<CancelBookingRequest, String> cancelBooking() {
        return cancelBookingRequest -> {
            //apply调用退订方法
            flightBookingService.cancelBooking(cancelBookingRequest.bookingNumber(), cancelBookingRequest.name());
            return "Booking cancelled successfully";
        };
    }


    @Bean
    @Description("获取机票预定详细信息")
    public Function<BookingDetailsRequest, BookingDetails> getBookingDetails() {
        return request -> {
            try {
                return flightBookingService.getBookingDetails(request.bookingNumber(), request.name());
            } catch (Exception e) {
                logger.warn("Booking details: {}", NestedExceptionUtils.getMostSpecificCause(e).getMessage());
                return new BookingDetails(request.bookingNumber(), request.name(), null, null, null, null, null);
            }
        };
    }


    public record BookingDetailsRequest(String bookingNumber, String name) {
    }
    @Bean
    @Description("修改机票预定日期")
    public Function<ChangeBookingDatesRequest, String> changeBooking() {
        return request -> {
            flightBookingService.changeBooking(request.bookingNumber(), request.name(), request.date(), request.from(),
                    request.to());
            return "";
        };
    }
    //这个 Schema 会跟描述一起被塞进 Chat Completion 请求的 tools 数组。record 的组件名就是协议字段名：字段名一旦改了，Schema 就跟着变，模型也按新名字生成。
    //
    //  ② 模型推理时：生成 JSON 字符串，不碰 Java
    //
    //  模型拿到 system prompt、ChatMemory 里的历史消息和用户这句话，再结合工具 Schema，输出一个 tool_calls：
    //
    //  {
    //    "role": "assistant",
    //    "tool_calls": [{
    //      "id": "call_abc",
    //      "type": "function",
    //      "function": {
    //        "name": "changeBooking",
    //        "arguments": "{\"bookingNumber\":\"1002\",\"name\":\"诸葛\",\"date\":\"2025-01-05\",\"from\":\"北京\",\"to\":\"上海\"}"
    //      }
    //    }]
    //  }
    //
    //  注意，arguments 是字符串。模型只是照 Schema 编了段文本，它并不知道 Java 类型（这也解释了 system prompt
    //  里为什么要写“先获取预订号、姓名并向用户确认”：模型得自己从对话历史里凑出这五个值）。
    //
    //  ③ Spring AI 侧：JSON → record
    //
    //  FunctionToolCallback 用 ObjectMapper 把 arguments 反序列化成 ChangeBookingDatesRequest。能成功是因为：
    //
    //  - 组件名和 JSON key 完全一致；
    //  - Jackson 2.12+ 对 record 支持 canonical constructor，new ChangeBookingDatesRequest(a,b,c,d,e) 这一步由 Jackson 调，不是模型。
    public record ChangeBookingDatesRequest(String bookingNumber, String name, String date, String from, String to) {
    }

}
