package com.example.application.views.project;

import com.example.application.data.entity.ProjectEntity;
import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;

public class ProjectForm extends FormLayout {
    TextField name = new TextField("Name");
    Button save = new Button("Save");
    Button open = new Button("Open");
    Button delete = new Button("Delete");
    Button close = new Button("Cancel");

    BeanValidationBinder<ProjectEntity> binder = new BeanValidationBinder<>(ProjectEntity.class);

    public ProjectForm() {
        addClassName("project-form");
        binder.bindInstanceFields(this);

        add(name, createButtonsLayout());
    }

    public void setProject(ProjectEntity project) {
        binder.setBean(project);
    }

    private Component createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        open.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        open.addClickListener(event ->
            fireEvent(new OpenEvent(this, binder.getBean())));
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, binder.getBean())));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        return new HorizontalLayout(save, delete, open, close);
    }

    public static abstract class ProjectFormEvent extends ComponentEvent<ProjectForm> {
        private ProjectEntity project;

        protected ProjectFormEvent(ProjectForm source, ProjectEntity project) {
            super(source, false);
            this.project = project;
        }

        public ProjectEntity getProject() {
            return project;
        }
    }

    public static class SaveEvent extends ProjectFormEvent {
        SaveEvent(ProjectForm source, ProjectEntity project) {
            super(source, project);
        }
    }

    public static class DeleteEvent extends ProjectFormEvent {
        DeleteEvent(ProjectForm source, ProjectEntity project) {
            super(source, project);
        }

    }
    public static class OpenEvent extends ProjectFormEvent {
        OpenEvent(ProjectForm source, ProjectEntity project) {
            super(source, project);
        }
    }

    public static class CloseEvent extends ProjectFormEvent {
        CloseEvent(ProjectForm source) {
            super(source, null);
        }
    }

    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }

    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }
    public Registration addOpenListener(ComponentEventListener<OpenEvent> listener) {
        return addListener(OpenEvent.class, listener);
    }

    public Registration addCloseListener(ComponentEventListener<CloseEvent> listener) {
        return addListener(CloseEvent.class, listener);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }
}
