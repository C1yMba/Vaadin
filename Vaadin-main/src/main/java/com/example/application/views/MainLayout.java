package com.example.application.views;

import com.example.application.security.AuthenticatedUser;
import com.example.application.views.project.ProjectView;
import com.example.application.views.user.UserView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AccessAnnotationChecker;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.util.ArrayList;
import java.util.List;

public class MainLayout extends AppLayout {
    private final AuthenticatedUser authenticatedUser;
    private final AccessAnnotationChecker accessChecker;

    public MainLayout(AuthenticatedUser authenticatedUser, AccessAnnotationChecker accessChecker) {
        this.authenticatedUser = authenticatedUser;
        this.accessChecker = accessChecker;
        createHeader();

    }

    private void createHeader() {
        H1 logo = new H1("Task Tracker");
        logo.getStyle().setWidth("200px").set("margin", "0");

        logo.addClassNames(
                LumoUtility.FontSize.LARGE,
                LumoUtility.Margin.MEDIUM);

        Button logout = new Button("Log out ");
        logout.addClickListener(e -> authenticatedUser.logout());

        List<Component> components = new ArrayList<>();
        components.add(logo);
        if (accessChecker.hasAccess(UserView.class)) {
            components.add(new RouterLink("Users", UserView.class));
        }
        components.add(new RouterLink("Projects", ProjectView.class));
        components.add(logout);
        var header = new HorizontalLayout(components.toArray(new Component[0]));
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames(
                LumoUtility.Padding.Vertical.NONE,
                LumoUtility.Padding.Horizontal.MEDIUM);

        addToNavbar(header);
    }


}