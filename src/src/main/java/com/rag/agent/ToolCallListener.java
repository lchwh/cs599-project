package com.rag.agent;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 工具调用事件发布/订阅器。AgentTools 发布事件，AgentController 订阅后通过 SSE 推送。
 */
@Component
public class ToolCallListener {

    private final List<Consumer<ToolCallEvent>> subscribers = new CopyOnWriteArrayList<>();

    public void subscribe(Consumer<ToolCallEvent> subscriber) {
        subscribers.add(subscriber);
    }

    public void unsubscribe(Consumer<ToolCallEvent> subscriber) {
        subscribers.remove(subscriber);
    }

    public void publish(ToolCallEvent event) {
        for (Consumer<ToolCallEvent> sub : subscribers) {
            try {
                sub.accept(event);
            } catch (Exception e) {
                // ignore subscriber errors
            }
        }
    }
}
