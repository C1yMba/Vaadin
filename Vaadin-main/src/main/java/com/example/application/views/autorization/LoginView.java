package com.example.application.views.autorization;

import com.example.application.security.AuthenticatedUser;
import com.example.application.views.project.ProjectView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.component.login.LoginOverlay;
import org.springframework.beans.factory.annotation.Autowired;

@AnonymousAllowed
@Route("login")
@PageTitle("Login | Vaadin CRM")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final LoginForm login = new LoginForm();
    private final Button registerButton = new Button("Registration",
            e -> UI.getCurrent().navigate(RegistrationView.class));
    public LoginView(){
        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        login.setForgotPasswordButtonVisible(false);
        login.setAction("login");
        registerButton.addClassName("register-button");
        registerButton.getElement().getStyle().set("font-size", "14px");
        registerButton.getElement().getStyle().set("padding", "5px 10px");
        registerButton.getElement().getStyle().set("border", "none");
        registerButton.getElement().getStyle().set("background-color", "transparent");
        registerButton.getStyle().set("cursor", "pointer");
        registerButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        H1 header = new H1("Task Tracker");
        FlexLayout layout = new FlexLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setJustifyContentMode(JustifyContentMode.CENTER);
        layout.setFlexDirection(FlexLayout.FlexDirection.COLUMN);
        layout.add(login, registerButton);
        layout.addClassName("login-form-layout");
        layout.getStyle().set("gap", "10px");


        add(header,layout);
    }




    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if(beforeEnterEvent.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            login.setError(true);
        }
    }
}
