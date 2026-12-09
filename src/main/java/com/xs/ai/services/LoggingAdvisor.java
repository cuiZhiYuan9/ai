package com.xs.ai.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

public class LoggingAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {
    private static final Logger logger = LoggerFactory.getLogger(LoggingAdvisor.class);

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public String getName() {
        return "LoggingAdvisor";
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest request, CallAroundAdvisorChain chain) {
        //System.out.println("Request: " + request);
        logger.debug("Request: {}", request);
        AdvisedResponse response = chain.nextAroundCall(request);
       // System.out.println("Response: " + response);
        logger.debug("Request: {}", request);
        return response;
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest request, StreamAroundAdvisorChain chain) {
        //System.out.println("Stream Request: " + request.userText());
        logger.debug("Stream Request: {}", request.userText());
        return chain.nextAroundStream(request)
                .doOnNext(response -> {
                    String text = "";
                    if (response.response().getResult().getOutput() == null) {
                        text="";
                    } else {
                        text = response.response().getResult().getOutput().getText();
                    }
                    if (text != null && !text.isEmpty()) {
                        //System.out.print("Stream Response: " + text);
                        logger.debug("Stream Response: {}", text);
                    }
                });
    }
}
