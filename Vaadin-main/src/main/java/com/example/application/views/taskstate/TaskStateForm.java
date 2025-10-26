package com.example.application.views.taskstate;

import com.example.application.data.entity.TaskStateEntity;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;
import lombok.Getter;

public class TaskStateForm extends FormLayout {
    TextField name = new TextField("Name");
    Button save = new Button("Save");
    Button delete = new Button("Delete");
    Button close = new Button("Cancel");

    BeanValidationBinder<TaskStateEntity> binder = new BeanValidationBinder<>(TaskStateEntity.class);

    public TaskStateForm() {
        addClassName("task-state-form");
        binder.bindInstanceFields(this);
        add(name, createButtonsLayout());
    }

    public void setTaskState(TaskStateEntity taskState) {
        binder.setBean(taskState);
    }

    private Component createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, binder.getBean())));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        return new HorizontalLayout(save, delete, close);
    }

    @Getter
    public static abstract class TaskStateFormEvent extends ComponentEvent<TaskStateForm> {
        private final TaskStateEntity taskState;

        protected TaskStateFormEvent(TaskStateForm source, TaskStateEntity taskState) {
            super(source, false);
            this.taskState = taskState;
        }

    }

    public static class DeleteEvent extends TaskStateFormEvent {
        DeleteEvent(TaskStateForm source, TaskStateEntity taskState) {
            super(source, taskState);
        }
    }

    public static class CloseEvent extends TaskStateFormEvent {
        CloseEvent(TaskStateForm source) {
            super(source, null);
        }
    }

    public static class SaveEvent extends TaskStateFormEvent {
        SaveEvent(TaskStateForm source, TaskStateEntity taskState) {
            super(source, taskState);
        }
    }

    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }

    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }

    public Registration addCloseListener(ComponentEventListener<CloseEvent> listener) {
        return addListener(CloseEvent.class, listener);
    }
    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new TaskStateForm.SaveEvent(this, binder.getBean()));
        }
    }
}
