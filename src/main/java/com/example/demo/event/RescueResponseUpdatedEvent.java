package com.example.demo.event;

import com.example.demo.entity.RescueResponse;
import org.springframework.context.ApplicationEvent;

public class RescueResponseUpdatedEvent extends ApplicationEvent {
    private final RescueResponse rescueResponse;

    public RescueResponseUpdatedEvent(Object source, RescueResponse rescueResponse) {
        super(source);
        this.rescueResponse = rescueResponse;
    }

    public RescueResponse getRescueResponse() {
        return rescueResponse;
    }
}
