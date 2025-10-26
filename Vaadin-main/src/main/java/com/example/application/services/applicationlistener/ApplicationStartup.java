package com.example.application.services.applicationlistener;

import com.example.application.services.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
class ApplicationStartup implements ApplicationListener<ContextRefreshedEvent> {

    private final UsersService userService;
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        userService.createDefaultAdmin();
    }
}