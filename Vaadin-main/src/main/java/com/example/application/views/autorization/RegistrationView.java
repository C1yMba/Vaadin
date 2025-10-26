package com.example.application.views.autorization;

import ch.qos.logback.core.Layout;
import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.UserRepository;
import com.example.application.services.UsersService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
@Route("registration")
public class RegistrationView extends VerticalLayout {

    private final UserRepository userRepository;

    private final UsersService usersService;

    public RegistrationView(UserRepository userRepository, UsersService usersService) {
        this.userRepository = userRepository;
        this.usersService = usersService;

        TextField usernameField = new TextField("Username");
        usernameField.setWidth("300px");

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidth("300px");

        Button registerButton = new Button("Register", e -> registerUser(usernameField.getValue(), passwordField.getValue()));
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.getStyle().setWidth("300px");

        addClassName("registration-view");

        VerticalLayout registrationFormLayout = new VerticalLayout();
        registrationFormLayout.addClassName("registration-form-layout");
        registrationFormLayout.add(new H2("Registration Form"),usernameField, passwordField, registerButton);
        registrationFormLayout.setWidth("400px");
        registrationFormLayout.setAlignItems(Alignment.CENTER);
        registrationFormLayout.setJustifyContentMode(JustifyContentMode.CENTER);

        H1 header = new H1("Task Tracker");
        header.addClassName("header");

        add(header, registrationFormLayout);

        setAlignItems(Alignment.CENTER);
        setSizeFull();
    }

    private void registerUser(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            Notification.show("Username already exists", 3000, Notification.Position.TOP_CENTER);
            return;
        }
        usersService.createUser(username, password);
        Notification.show("Registration successful", 3000, Notification.Position.TOP_CENTER);
        UI.getCurrent().navigate(LoginView.class);
    }
}

