package com.example.application.views.user;

import com.example.application.data.entity.UserEntity;
import com.example.application.services.UsersService;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.context.annotation.Scope;

import java.util.Optional;

@org.springframework.stereotype.Component
@Scope("prototype")
@PermitAll
@Route(value="UserView", layout = MainLayout.class)
@PageTitle("Users | User Tracker")
@RolesAllowed("ADMIN")
public class UserView extends VerticalLayout {
    Grid<UserEntity> grid = new Grid<>(UserEntity.class);
    TextField filterText = new TextField();
    UserForm form;
    UsersService userService;
    public UserView(UsersService userService) {
        this.userService = userService;
        addClassName("user-view");
        setSizeFull();
        configureGrid();
        configureForm();
        add(getHeader(),getToolbar(), getContent());
        updateList();
        closeEditor();
    }

    private HorizontalLayout getContent() {
        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setFlexGrow(2, grid);
        content.setFlexGrow(1, form);
        content.addClassNames("content");
        content.setSizeFull();
        return content;
    }

    private void configureForm() {
        form = new UserForm();
        form.setWidth("25em");
        form.addSaveListener(this::saveUser);
        form.addDeleteListener(this::deleteUser);
        form.addCloseListener(e -> closeEditor());
        form.password.clear();
        form.password.setPlaceholder("Enter new password!");
    }

    private void saveUser(UserForm.SaveEvent event) {
        UserEntity user = event.getUser();
        if (!user.getPassword().isEmpty()) {
            if (user.getId() != null) {
                userService.editUser(user.getId(), Optional.ofNullable(user.getUsername()), Optional.of(user.getPassword()));
            } else {
                userService.createUser(user.getUsername(), user.getPassword());
            }
        } else {
            if (user.getId() != null) {
                userService.editUser(user.getId(), Optional.ofNullable(user.getUsername()), Optional.empty());
            } else {
                userService.createUser(user.getUsername(), user.getPassword());
            }
        }
        updateList();
        closeEditor();
    }

    private void deleteUser(UserForm.DeleteEvent event) {
        userService.deleteUser(event.getUser().getId());
        updateList();
        closeEditor();
    }

    private void configureGrid() {
        grid.addClassNames("user-grid");
        grid.setSizeFull();
        grid.setColumns("username", "role");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.asSingleSelect().addValueChangeListener(event -> {
            editUser(event.getValue());
        });
    }
    private H1 getHeader(){
        H1 title = new H1("Users Management");
        title.getStyle().set("font-weight", "bold");
        title.getStyle().set("color", "#0070D2");
        title.getStyle().set("font-family", "Arial");
        title.addClassName("page-title");
        return title;
    }

    private HorizontalLayout getToolbar() {
        filterText.setPlaceholder("Filter by username...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());

        Button addUserButton = new Button("Add user");
        addUserButton.addClickListener(click -> addUser());

        HorizontalLayout toolbar = new HorizontalLayout(filterText, addUserButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }

    private void editUser(UserEntity user) {
        if (user == null) {
            closeEditor();
        } else {
            form.setUser(user);
            form.password.clear();
            form.setVisible(true);
            addClassName("editing");
        }
    }

    private void closeEditor() {
        form.setUser(null);
        form.setVisible(false);
        removeClassName("editing");
    }

    private void addUser() {
        grid.asSingleSelect().clear();
        editUser(new UserEntity());
    }

    private void updateList() {
        grid.setItems(userService.fetchUsers(Optional.ofNullable(filterText.getValue())));
    }
}

