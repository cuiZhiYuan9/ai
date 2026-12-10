package com.xs.ai.controller;

import com.xs.ai.services.LoggingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.LocalDate;

@RestController
@CrossOrigin
public class OpenAiController {

    private final ChatClient chatClient;
    /**
     * defaultSystem 设置提示词
     */
    public OpenAiController(@Qualifier("openAiChatModel") ChatModel chatModel, ChatMemory chatMemory, VectorStore vectorStore) {
        //defaultSystem设置预设词
        this.chatClient = ChatClient.builder(chatModel).defaultSystem("""
                        您是
                        “pidan”
                        航空公司的客户聊天⽀持代理。请以友好、乐于助⼈
                        且愉快的⽅式来回复。
                        您正在通过在线聊天系统与客户互动。
                        在提供有关预订或取消预订的信息之前，您必须始终
                        从⽤户处获取以下信息：预订号、客户姓名。
                        在询问⽤户之前，请检查消息历史记录以获取此信息。
                        再更改或者退订之气前，请先获取预定信息并且向用户确认信息。
                        请讲中⽂。
                        今天的⽇期是
                         {current_date}
                        """)
                //添加拦截器
                .defaultAdvisors(new PromptChatMemoryAdvisor(chatMemory)
                        , new LoggingAdvisor()
                        , new QuestionAnswerAdvisor(vectorStore, SearchRequest.builder().build()))//rag
                .defaultTools("cancelBooking", "getBookingDetails", "changeBooking")
                .build();

    }

    /**
     * chatClient
     * .prompt()
     * .user(message)
     * .call()
     * .content() 等模型处理完，整个进行返回
     */
    @CrossOrigin
    @GetMapping(value = "/ai/generateStreamAsString", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateStreamAsString(@RequestParam(value = "message", defaultValue = "讲个笑话") String message) {
        Flux<String> content = chatClient
                .prompt()
                //使用lamda表达式动态给系统提示词中的current_date赋值
                .system(k -> k.param("current_date", LocalDate.now().toString()))
                //设置记忆长度
                .advisors(advisorsSpec -> advisorsSpec.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, 100))
                .user(message)
                .stream()
                .content();
        //complete解决sse长连接问题，响应前端后，前端读到complete就会断链
        return content.concatWith(Flux.just("[complete]"));
    }
}
