package com.example.application.views.project;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.security.AuthenticatedUser;
import com.example.application.services.ProjectService;
import com.example.application.views.MainLayout;
import com.example.application.views.taskstate.TaskStateView;
import com.vaadin.flow.component.UI;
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
import org.springframework.context.annotation.Scope;

import java.util.Optional;

@org.springframework.stereotype.Component
@Scope("prototype")
@PermitAll
@Route(value="", layout = MainLayout.class)
@PageTitle("Projects | Task Tracker")
public class ProjectView extends VerticalLayout {
    Grid<ProjectEntity> grid = new Grid<>(ProjectEntity.class);
    TextField filterText = new TextField();
    ProjectForm form;
    ProjectService projectService;

    AuthenticatedUser authenticatedUser;

    public ProjectView(ProjectService projectService, AuthenticatedUser authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
        this.projectService = projectService;
        addClassName("project-view");
        setSizeFull();
        configureGrid();
        configureForm();
        add(getHeader(),getToolbar(), getContent());
        updateList();
        closeEditor();
    }
    private H1 getHeader(){
        H1 title = new H1("Projects Management");
        title.getStyle().set("font-weight", "bold");
        title.getStyle().set("color", "#0070D2");
        title.getStyle().set("font-family", "Arial");
        title.addClassName("page-title");
        return title;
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
        form = new ProjectForm();
        form.setWidth("25em");
        form.addSaveListener(this::saveProject);
        form.addDeleteListener(this::deleteProject);
        form.addCloseListener(e -> closeEditor());
        form.addOpenListener(this::openProject);
    }

    private void openProject(ProjectForm.OpenEvent openEvent) {
        ProjectEntity project = openEvent.getProject();
        if (project != null) {
            UI.getCurrent().getSession().setAttribute("currentProject", project);
            UI.getCurrent().navigate(TaskStateView.class);
        }
    }

    private void saveProject(ProjectForm.SaveEvent event) {
        ProjectEntity project = event.getProject();
        if (project.getId() != null) {
            projectService.editProject(project);
        } else {
            projectService.createProject(project.getName());
        }
        updateList();
        closeEditor();
    }

    private void deleteProject(ProjectForm.DeleteEvent event) {
        projectService.deleteProject(event.getProject().getId());
        updateList();
        closeEditor();
    }

    private void configureGrid() {
        grid.addClassNames("project-grid");
        grid.setSizeFull();
        grid.setColumns("name", "createdAt", "updatedAt");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.addItemDoubleClickListener(event -> {
            ProjectEntity selectedProject = grid.asSingleSelect().getValue();
            if (selectedProject != null) {
                UI.getCurrent().getSession().setAttribute("currentProject", selectedProject);
                UI.getCurrent().navigate(TaskStateView.class);
            }
        });
        grid.asSingleSelect().addValueChangeListener(event -> {
            editProject(event.getValue());
        });
    }

    private HorizontalLayout getToolbar() {
        filterText.setPlaceholder("Filter by name...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());

        Button addProjectButton = new Button("Add project");
        addProjectButton.addClickListener(click -> addProject());

        HorizontalLayout toolbar = new HorizontalLayout(filterText, addProjectButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }

    private void editProject(ProjectEntity project) {
        if (project == null) {
            closeEditor();
        } else {
            form.setProject(project);
            form.setVisible(true);
            addClassName("editing");
        }
    }

    private void closeEditor() {
        form.setProject(null);
        form.setVisible(false);
        removeClassName("editing");
    }

    private void addProject() {
        grid.asSingleSelect().clear();
        editProject(new ProjectEntity());
    }

    private void updateList() {
        grid.setItems(projectService.fetchProjectsByUser(Optional.ofNullable(filterText.getValue())));
    }
}