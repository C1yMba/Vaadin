package com.example.application.views.taskstate;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.data.entity.TaskEntity;
import com.example.application.data.entity.TaskStateEntity;
import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.UserRepository;
import com.example.application.services.TaskService;
import com.example.application.services.TaskStateService;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.dnd.DragSource;
import com.vaadin.flow.component.dnd.DropEffect;
import com.vaadin.flow.component.dnd.DropTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.listbox.MultiSelectListBox;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Scope("prototype")
@PermitAll
@Route(value = "TaskStateView", layout = MainLayout.class)
@PageTitle("Task States | Task Tracker")
public class TaskStateView extends VerticalLayout {
    private final TaskStateService taskStateService;
    private final TaskService taskService;
    private TaskStateForm form;
    private MultiSelectComboBox<TaskStateEntity> taskStateFilter;
    private final UserRepository userRepository;
    private final Button addButton = new Button("Add Task State");
    @Autowired
    public TaskStateView(TaskStateService taskStateService, TaskService taskService, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.taskService = taskService;
        this.taskStateService = taskStateService;
        addClassName("task-state-view");
        setSizeFull();
        configureAddButton();
        configureTaskStateFilter();
        configureForm();
        add(getToolbar(), getContent());
        updateList();
        closeEditor();
    }
    private void configureTaskStateFilter() {
        List<TaskStateEntity> allTaskStates = taskStateService.getTaskStates(getCurrentProject().getId());
        taskStateFilter = new MultiSelectComboBox<>();
        taskStateFilter.setPlaceholder("Filter Task States..");
        taskStateFilter.setItems(allTaskStates);
        taskStateFilter.setItemLabelGenerator(TaskStateEntity::getName);
        taskStateFilter.addValueChangeListener(event -> {
            updateList();
        });
        HorizontalLayout filterLayout = new HorizontalLayout(taskStateFilter);
        add(filterLayout);
    }

    private VerticalLayout getContent() {
        VerticalLayout content = new VerticalLayout(form);
        content.setFlexGrow(1, form);
        content.addClassNames("content");
        content.setSizeFull();
        return content;
    }

    private void configureForm() {
        form = new TaskStateForm();
        form.setWidth("25em");
        form.addSaveListener(this::saveTaskState);
        form.addDeleteListener(this::deleteTaskState);
        form.addCloseListener(e -> {
            form.setVisible(false);
            remove(form);
        });
    }

    private void configureGrid(Set<TaskStateEntity> selectedTaskStates) {
        removeAll();
        ProjectEntity project = getCurrentProject();
        setupHeader(project);
        Div container = setupContainer();
        List<TaskStateEntity> taskStateEntities;
        if (selectedTaskStates != null && !selectedTaskStates.isEmpty()) {
            taskStateEntities = new ArrayList<>(selectedTaskStates);
        } else {
            taskStateEntities = taskStateService.getTaskStates(project.getId());
        }
        setupTaskStates(container, taskStateEntities);
    }


    private ProjectEntity getCurrentProject() {
        return (ProjectEntity) UI.getCurrent().getSession().getAttribute("currentProject");
    }

    private void setupHeader(ProjectEntity project) {
        H1 projectNameLabel = new H1(project.getName() + " Project Task States");
        projectNameLabel.getStyle().set("font-weight", "bold");
        projectNameLabel.getStyle().set("color", "#0070D2");
        projectNameLabel.getStyle().set("font-family", "Arial");
        add(projectNameLabel);
        FlexLayout header = new FlexLayout();
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.START);
        header.setWidthFull();
        header.getStyle().set("justify-content", "start");
        header.getStyle().set("gap", "10px");
        add(header);
        header.add(addButton);
        header.add(taskStateFilter);
    }

    private Div setupContainer() {
        Div container = new Div();
        container.getStyle().set("text-align", "center");
        add(container);
        return container;
    }

    private void setupTaskStates(Div container, List<TaskStateEntity> taskStateEntities) {
        HorizontalLayout rowLayout = new HorizontalLayout();
        rowLayout.setWidthFull();
        rowLayout.getStyle().set("flex-wrap", "wrap");
        container.add(rowLayout);
        for (TaskStateEntity taskState : taskStateEntities) {
            Div taskStateLayout = setupTaskStateLayout(taskState);
            rowLayout.add(taskStateLayout);
        }
    }

    private Div setupTaskStateLayout(TaskStateEntity taskState) {
        Div taskStateLayout = new Div();
        taskStateLayout.setWidth("400px");
        taskStateLayout.getStyle().set("padding", "10px");
        taskStateLayout.getStyle().set("margin", "5px");
        taskStateLayout.getStyle().set("border", "3px solid #4CAF50"); /* Зеленая граница */
        taskStateLayout.getStyle().set("border-radius", "10px");
        taskStateLayout.getStyle().set("cursor", "pointer");
        Span taskStateName = new Span(taskState.getName());
        taskStateName.getStyle().set("margin-right", "20px");
        taskStateName.getStyle().set("padding", "5px 10px");
        Button addTaskButton = setupAddTaskButton(taskState);
        Div content = new Div(taskStateName, addTaskButton);
        content.getStyle().set("background-color", "#f2f2f2");
        content.getStyle().set("display", "flex");
        content.getStyle().set("align-items", "center");
        content.getStyle().set("justify-content", "space-between");
        content.getStyle().set("border-radius", "10px");
        content.getStyle().set("box-shadow", "2px 2px 5px rgba(0, 0, 0, 0.2)");
        taskStateLayout.add(content);
        taskStateLayout.addDoubleClickListener(clickEvent -> editTaskState(taskState));
        setupTasks(taskStateLayout, taskState);
        return taskStateLayout;
    }

    private Button setupAddTaskButton(TaskStateEntity taskState) {
        return new Button("Add Task", event -> {
            Dialog dialog = setupDialog(taskState);
            dialog.open();
        });
    }

    private Dialog setupDialog(TaskStateEntity taskState) {
        Dialog dialog = new Dialog();
        TextField taskNameField = new TextField("Task Name");
        TextField taskDescriptionField = new TextField("Task Description");
        Button saveButton = new Button("Save", saveEvent -> {
            saveTask(taskState, taskNameField.getValue(), taskDescriptionField.getValue());
            dialog.close();
        });
        Button cancelButton = new Button("Cancel", cancelEvent -> dialog.close());
        dialog.add(taskNameField, taskDescriptionField, new HorizontalLayout(saveButton, cancelButton));
        return dialog;
    }

    private void saveTask(TaskStateEntity taskState, String taskName, String taskDescription) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        Optional<UserEntity> user = userRepository.findByUsername(username);
        Long userId = null;
        if (user.isPresent()) {
            userId = user.get().getId();
        }
        taskService.createTask(taskState.getId(), taskName, taskDescription, userId);
        updateList();
    }

    private void setupTasks(Div taskStateLayout, TaskStateEntity taskState) {
        List<TaskEntity> tasks = taskService.getTasks(taskState.getId());
        DropTarget<Div> dropTarget = DropTarget.create(taskStateLayout);
        dropTarget.setDropEffect(DropEffect.MOVE);
        dropTarget.setActive(true);
        dropTarget.addDropListener(event -> {
            String taskId = (String) event.getDragData().orElse(null);
            if (taskId != null) {
                taskService.changeTaskPosition(Long.valueOf(taskId), taskState.getId());
                updateList();
            }
        });

        for (TaskEntity task : tasks) {
            VerticalLayout taskLayout = setupTaskLayout(task);
            DragSource<VerticalLayout> dragSource = DragSource.create(taskLayout);
            dragSource.setDraggable(true);
            dragSource.addDragStartListener(event -> {
                event.setDragData(task.getId().toString());
            });
            taskStateLayout.add(taskLayout);
        }
    }

    private VerticalLayout setupTaskLayout(TaskEntity task) {
        VerticalLayout taskLayout = new VerticalLayout();
        taskLayout.setPadding(true);
        taskLayout.setSpacing(false);
        taskLayout.getStyle().set("margin-top", "10px");
        Span taskNameSpan = new Span("Name: " + task.getName());
        Span taskDescriptionSpan = new Span("Description: " + task.getDescription());
        taskLayout.add(taskNameSpan, taskDescriptionSpan);
        taskLayout.addClickListener(clickEvent -> editTask(task));
        taskLayout.getStyle().set("background-color", "#E6F7FF"); // Бледно-голубой цвет
        taskLayout.getStyle().set("border-radius", "10px"); // Закругленные края
        return taskLayout;
    }

    private void editTask(TaskEntity task) {
        Dialog dialog = new Dialog();
        TextField taskNameField = new TextField("Task Name");
        taskNameField.setValue(task.getName());
        TextField taskDescriptionField = new TextField("Task Description");
        taskDescriptionField.setValue(task.getDescription());
        Button saveButton = new Button("Save", saveEvent -> {
            taskService.updateTask(task.getId(), Optional.ofNullable(taskNameField.getValue()), Optional.ofNullable(taskDescriptionField.getValue()));
            updateList();
            dialog.close();
        });
        Button deleteButton = new Button("Delete", deleteEvent -> {
            taskService.deleteTask(task.getId());
            updateList();
            dialog.close();
        });
        Button cancelButton = new Button("Cancel", cancelEvent -> dialog.close());
        dialog.add(taskNameField, taskDescriptionField, new HorizontalLayout(saveButton, deleteButton, cancelButton));
        dialog.open();
    }

    private void configureAddButton() {
        addButton.addClickListener(e -> {
            Dialog dialog = new Dialog();
            TaskStateForm form = new TaskStateForm();
            form.setWidth("300px");
            form.setTaskState(new TaskStateEntity());
            form.addSaveListener(event -> {
                TaskStateEntity taskState = event.getTaskState();
                ProjectEntity project = (ProjectEntity) UI.getCurrent().getSession().getAttribute("currentProject");
                taskStateService.createTaskState(project.getId(), taskState.getName());
                updateList();
                dialog.close();
            });
            form.addCloseListener(event -> dialog.close());
            dialog.add(form);
            dialog.open();
        });
    }

    private HorizontalLayout getToolbar() {
            if (taskStateFilter == null || !taskStateFilter.isAttached()) {
                configureTaskStateFilter();
            }
        return new HorizontalLayout(addButton, taskStateFilter);
    }

    private void closeEditor() {
        form.setTaskState(null);
        form.setVisible(false);
        removeClassName("editing");
    }

    private void saveTaskState(TaskStateForm.SaveEvent event) {
        TaskStateEntity taskState = event.getTaskState();
        taskStateService.updateTaskState(taskState.getId(), taskState.getName());
        updateList();
        closeEditor();
    }

    private void editTaskState(TaskStateEntity taskState) {
        if (taskState != null) {
            Dialog dialog = new Dialog();
            TaskStateForm editForm = new TaskStateForm();
            editForm.setTaskState(taskState);
            editForm.addSaveListener(event -> {
                taskStateService.updateTaskState(event.getTaskState().getId(), event.getTaskState().getName());
                updateList();
                dialog.close();
            });
            editForm.addDeleteListener(event -> {
                taskStateService.deleteTaskState(event.getTaskState().getId());
                updateList();
                dialog.close();
            });
            editForm.addCloseListener(event -> dialog.close());
            dialog.add(editForm);
            dialog.open();
        } else {
            closeEditor();
        }
    }

    private void deleteTaskState(TaskStateForm.DeleteEvent event) {
        taskStateService.deleteTaskState(event.getTaskState().getId());
        updateList();
        closeEditor();
    }
    private void updateList() {
        configureGrid(taskStateFilter.getValue());
    }
}
