package com.studio.ui;

import com.studio.model.*;
import com.studio.service.StudioManager;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

//JAVAFX PAGES
 //Dashboard – LIVE STATS + PROJECT TABLE
 //CLIENTS - ADD & VIEW CLIENTS
 //PROJECTS - ADD,FILTER,VIEW 
 //PROJECT HUB - LOAD PROJECT, EDIT STATUS , PSOTED EDIT
public class MainApp extends Application {
//COLOURS
    private static final String BG      = "#24273A";
    private static final String CARD      = "#181926";
    private static final String PANEL      = "#1E2030";
    private static final String ACCENT      = "#C6A0F6";
    private static final String ACCENT2      = "#8AADF4";
    private static final String TEXT      = "#CAD3F5";
    private static final String MUTED      = "#8087A2";
    private static final String GREEN      = "#A6DA95";
    private static final String YELLOW      = "#EED49F";
    private static final String BLUE      = "#8AADF4";
    private static final String PURPLE      = "#C6A0F6";

    private final StudioManager manager = new StudioManager();

    private final ObservableList<Client>  clientObsList  = FXCollections.observableArrayList();
    private final ObservableList<Project> projectObsList = FXCollections.observableArrayList();

    private HBox dashStatsRow;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        loadOnStartup();

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:" + BG + "; -fx-tab-min-width:140px;");

        tabs.getTabs().addAll(
            buildDashboardTab(),
            buildClientsTab(),
            buildProjectsTab(),
            buildProjectHubTab()
        );

        Scene scene = new Scene(tabs, 1060, 680);
        try {
            scene.getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());
        } catch(Exception e) {
            System.err.println("Could not load theme.css");
        }
        scene.setFill(Color.web(BG));
        stage.setTitle("Studio Manager — Client & Project Hub");
        stage.setScene(scene);
        stage.setMinWidth(920);
        stage.setMinHeight(620);
        stage.show();
    }
//PAGE - 1 - DASHBOARD
    private Tab buildDashboardTab() {
        Tab tab = new Tab("Dashboard");

        dashStatsRow = new HBox(14);
        dashStatsRow.setAlignment(Pos.CENTER_LEFT);
        dashStatsRow.setPadding(new Insets(6, 0, 18, 0));
        rebuildDashStats();

        TableView<Project> table = buildProjectTable(projectObsList);

        Button refreshBtn = accentBtn("Refresh");
        refreshBtn.setOnAction(e -> {
            refreshAll();
            rebuildDashStats();
        });

        VBox root = new VBox(14,
            sectionHeader("Studio Dashboard"),
            dashStatsRow,
            refreshBtn,
            sectionLabel("All Projects"),
            table
        );
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(root);
        return tab;
    }

    private void rebuildDashStats() {
        dashStatsRow.getChildren().setAll(
            statCard("Total Clients",  manager.totalClients(),                                   BLUE),
            statCard("Total Projects", manager.totalProjects(),                                  ACCENT),
            statCard("Pending",        (int) manager.countByStatus(ProjectStatus.PENDING),       YELLOW),
            statCard("In Progress",    (int) manager.countByStatus(ProjectStatus.IN_PROGRESS),   BLUE),
            statCard("Approved",       (int) manager.countByStatus(ProjectStatus.APPROVED),      PURPLE),
            statCard("Posted",         (int) manager.countByStatus(ProjectStatus.POSTED),        GREEN)
        );
    }

    private VBox statCard(String title, int value, String color) {
        Label num  = new Label(String.valueOf(value));
        num.setStyle("-fx-text-fill:" + color + "; -fx-font-size:26px; -fx-font-weight:bold;");
        Label name = new Label(title);
        name.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11px;");
        VBox box = new VBox(2, num, name);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color:" + CARD + "; -fx-background-radius:12;"
            + "-fx-border-color:" + color + "; -fx-border-radius:12; -fx-border-width:1.5;"
            + "-fx-padding:14 22;");
        box.setMinWidth(120);
        return box;
    }
//PAGE - 2 - CLIENTS

    private Tab buildClientsTab() {
        Tab tab = new Tab("Clients");

        TextField idField     = field("e.g. C001");
        TextField nameField   = field("Full Name");
        TextField emailField  = field("Email address");
        TextField phoneField  = field("Phone  (optional)");
        TextField editorField = field("Assigned Editor");
        Label     feedback    = feedbackLabel();
        Button    addBtn      = accentBtn("Add Client");

        GridPane form = formGrid();
        form.addRow(0, formLbl("Client ID"), idField);
        form.addRow(1, formLbl("Name"),      nameField);
        form.addRow(2, formLbl("Email"),     emailField);
        form.addRow(3, formLbl("Phone"),     phoneField);
        form.addRow(4, formLbl("Editor"),    editorField);
        form.addRow(5, new Label(),          addBtn);
        form.addRow(6, new Label(),          feedback);

        addBtn.setOnAction(e -> {
            String id     = idField.getText().trim();
            String name   = nameField.getText().trim();
            String email  = emailField.getText().trim();
            String phone  = phoneField.getText().trim();
            String editor = editorField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || editor.isEmpty()) {
                setFeedback(feedback, "ID, Name, Email and Editor are required.", false);
                return;
            }
            try {
                Client c = new Client(id, name, email, phone, editor);
                manager.addClient(c);
                clientObsList.add(c);
                save();
                rebuildDashStats();
                setFeedback(feedback, "Client '" + name + "' added.", true);
                idField.clear(); nameField.clear(); emailField.clear();
                phoneField.clear(); editorField.clear();
            } catch (IllegalArgumentException ex) {
                setFeedback(feedback, "" + ex.getMessage(), false);
            }
        });

        // ── Client table ─────────────────────────────────────
        TableView<Client> table = new TableView<>(clientObsList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:" + PANEL + ";");

        TableColumn<Client,String> cId = tCol("Client ID", 100);
        cId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientId()));
        TableColumn<Client,String> cName = tCol("Name", 180);
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Client,String> cEmail = tCol("Email", 200);
        cEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        TableColumn<Client,String> cPhone = tCol("Phone", 120);
        cPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        TableColumn<Client,String> cEditor = tCol("Editor", 140);
        cEditor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEditorName()));
        TableColumn<Client,String> cCount = tCol("Projects", 80);
        cCount.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getProjects().size())));
        table.getColumns().addAll(cId, cName, cEmail, cPhone, cEditor, cCount);

        // ── Delete client button ──────────────────────────────
        Button deleteClientBtn = dangerBtn("Delete Selected Client");
        Label  deleteFb = feedbackLabel();
        deleteClientBtn.setOnAction(e -> {
            Client sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                setFeedback(deleteFb, "Select a client from the table first.", false);
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Client");
            confirm.setHeaderText("Delete '" + sel.getName() + "'?");
            confirm.setContentText(
                "This will also delete ALL projects belonging to this client.\nThis cannot be undone.");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    manager.removeClient(sel.getClientId());
                    clientObsList.remove(sel);
                    refreshProjectTable();
                    save();
                    rebuildDashStats();
                    setFeedback(deleteFb, "Client '" + sel.getName() + "' deleted.", true);
                }
            });
        });

        VBox formCard = styledCard(new VBox(10, sectionLabel("Add New Client"), form));
        VBox tableBox = new VBox(8, sectionLabel("All Clients"), table,
                new HBox(10, deleteClientBtn, deleteFb));
        tableBox.setPadding(new Insets(16));
        tableBox.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        SplitPane split = new SplitPane(formCard, tableBox);
        split.setDividerPositions(0.38);
        split.setStyle("-fx-background-color:" + BG + ";");
        tab.setContent(split);
        return tab;
    }

//PAGE - 3 - PROJECTS

    private Tab buildProjectsTab() {
        Tab tab = new Tab("Projects");

        TextField pidField  = field("e.g. P001");
        TextField nameField = field("Video / Project title");

        ComboBox<String> clientBox = new ComboBox<>();
        clientBox.setPromptText("Select Client");
        clientBox.setStyle(comboStyle()); clientBox.setPrefWidth(220);

        ComboBox<ContentType> typeBox = new ComboBox<>(
                FXCollections.observableArrayList(ContentType.values()));
        typeBox.setPromptText("Content Type");
        typeBox.setStyle(comboStyle()); typeBox.setPrefWidth(220);

        DatePicker deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Select deadline");
        deadlinePicker.setStyle(comboStyle()); deadlinePicker.setPrefWidth(220);

        Label  feedback = feedbackLabel();
        Button addBtn   = accentBtn("Add Project");

        GridPane form = formGrid();
        form.addRow(0, formLbl("Project ID"), pidField);
        form.addRow(1, formLbl("Title"),      nameField);
        form.addRow(2, formLbl("Client"),     clientBox);
        form.addRow(3, formLbl("Type"),       typeBox);
        form.addRow(4, formLbl("Deadline"),   deadlinePicker);
        form.addRow(5, new Label(),           addBtn);
        form.addRow(6, new Label(),           feedback);

        addBtn.setOnAction(e -> {
            String pid       = pidField.getText().trim();
            String pName     = nameField.getText().trim();
            String clientSel = clientBox.getValue();
            ContentType cType = typeBox.getValue();
            LocalDate dl      = deadlinePicker.getValue();

            if (pid.isEmpty() || pName.isEmpty() || clientSel == null || cType == null || dl == null) {
                setFeedback(feedback, "All fields are required.", false); return;
            }
            String clientId = clientSel.split(" — ")[0].trim();
            try {
                Project p = new Project(pid, pName, cType, dl, clientId);
                manager.addProject(clientId, p);
                projectObsList.add(p);
                clientObsList.setAll(manager.getAllClients()); 
                save();
                rebuildDashStats();
                setFeedback(feedback, "Project '" + pName + "' added.", true);
                pidField.clear(); nameField.clear();
                clientBox.setValue(null); typeBox.setValue(null); deadlinePicker.setValue(null);
            } catch (IllegalArgumentException ex) {
                setFeedback(feedback, "" + ex.getMessage(), false);
            }
        });

   
        ComboBox<String> filterClient = new ComboBox<>();
        filterClient.setPromptText("All Clients"); filterClient.setStyle(comboStyle());
        ComboBox<String> filterStatus = new ComboBox<>(FXCollections.observableArrayList(
                "All", "Pending", "Approved", "In Progress", "Completed", "Posted"));
        filterStatus.setValue("All"); filterStatus.setStyle(comboStyle());
        Button applyBtn = secondaryBtn("Apply");
        Button clearBtn = secondaryBtn("Clear");

        applyBtn.setOnAction(e -> {
            String cSel = filterClient.getValue();
            String sSel = filterStatus.getValue();
            List<Project> all = manager.getAllProjects();
            if (cSel != null && !cSel.isBlank()) {
                String cid = cSel.split(" — ")[0].trim();
                all = all.stream().filter(p -> p.getClientId().equalsIgnoreCase(cid)).toList();
            }
            if (sSel != null && !sSel.equals("All")) {
                ProjectStatus ps = statusFromDisplay(sSel);
                if (ps != null) all = all.stream().filter(p -> p.getStatus() == ps).toList();
            }
            projectObsList.setAll(all);
        });

        clearBtn.setOnAction(e -> {
            filterClient.setValue(null); filterStatus.setValue("All"); refreshProjectTable();
        });

        HBox filterBar = new HBox(10, filterClient, filterStatus, applyBtn, clearBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        TableView<Project> table = buildProjectTable(projectObsList);

        // ── Delete project button ─────────────────────────────
        Button deleteProjBtn = dangerBtn("Delete Selected Project");
        Label  deleteProjFb  = feedbackLabel();
        deleteProjBtn.setOnAction(e -> {
            Project sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                setFeedback(deleteProjFb, "Select a project from the table first.", false);
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Project");
            confirm.setHeaderText("Delete '" + sel.getProjectName() + "'?");
            confirm.setContentText("This cannot be undone.");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    manager.removeProject(sel.getProjectId());
                    projectObsList.remove(sel);
                    clientObsList.setAll(manager.getAllClients()); //REFRESH
                    save();
                    rebuildDashStats();
                    setFeedback(deleteProjFb, "Project '" + sel.getProjectName() + "' deleted.", true);
                }
            });
        });

        tab.setOnSelectionChanged(ev -> {
            if (tab.isSelected()) {
                List<String> items = manager.getAllClients().stream()
                        .map(c -> c.getClientId() + " — " + c.getName()).toList();
                clientBox.getItems().setAll(items);
                filterClient.getItems().setAll(items);
                refreshProjectTable();
            }
        });

        VBox formCard = styledCard(new VBox(10, sectionLabel("Add New Project"), form));
        VBox tableBox = new VBox(10, sectionLabel("All Projects"), filterBar, table,
                new HBox(10, deleteProjBtn, deleteProjFb));
        tableBox.setPadding(new Insets(16));
        tableBox.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        SplitPane split = new SplitPane(formCard, tableBox);
        split.setDividerPositions(0.38);
        split.setStyle("-fx-background-color:" + BG + ";");
        tab.setContent(split);
        return tab;
    }

//PAGE - 4 - PROJECT HUB

    private Tab buildProjectHubTab() {
        Tab tab = new Tab("Project Hub");

        TextField searchField = field("Enter Project ID");
        Button    loadBtn     = accentBtn("Load Project");
        Label     searchFb    = feedbackLabel();
        HBox searchBar = new HBox(10, searchField, loadBtn, searchFb);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle    = boldInfo("—");
        Label lblClient   = boldInfo("—");
        Label lblEditor   = boldInfo("—");
        Label lblType     = boldInfo("—");
        Label lblDeadline = boldInfo("—");

        GridPane infoGrid = formGrid();
        infoGrid.addRow(0, formLbl("Project"),  lblTitle);
        infoGrid.addRow(1, formLbl("Client"),   lblClient);
        infoGrid.addRow(2, formLbl("Editor"),   lblEditor);
        infoGrid.addRow(3, formLbl("Type"),     lblType);
        infoGrid.addRow(4, formLbl("Deadline"), lblDeadline);

        ComboBox<ProjectStatus> statusBox = new ComboBox<>(
                FXCollections.observableArrayList(ProjectStatus.values()));
        statusBox.setStyle(comboStyle()); statusBox.setPrefWidth(220);

        DatePicker postedPicker = new DatePicker();
        postedPicker.setStyle(comboStyle()); postedPicker.setPrefWidth(220);

        TextArea notesInput = new TextArea(); // NOTES FROM CLIENT
        notesInput.setPromptText("Type revision notes / instructions for the editor here…");
        notesInput.setWrapText(true);
        notesInput.setPrefRowCount(5);
        notesInput.setStyle(textAreaStyle());

        Button saveBtn = accentBtn("Save Changes");
        Label  saveFb  = feedbackLabel();

        GridPane editGrid = formGrid();
        editGrid.addRow(0, formLbl("Status"),       statusBox);
        editGrid.addRow(1, formLbl("Posted Date"),  postedPicker);
        editGrid.addRow(2, formLbl("Client Notes"), notesInput);
        editGrid.addRow(3, new Label(),             saveBtn);
        editGrid.addRow(4, new Label(),             saveFb);

        //NOTES PREVIEW PANEL

        Label previewTitle = new Label("Client Notes / Editor Brief");
        previewTitle.setStyle("-fx-text-fill:" + ACCENT + "; -fx-font-size:15px; -fx-font-weight:bold;");

        //STATUS
        Label statusBadge = new Label("Status:  —");
        statusBadge.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:13px; -fx-font-weight:bold;");

        //POSTED DATE
        Label postedLine = new Label("Posted on socials:  Not posted yet");
        postedLine.setStyle("-fx-text-fill:" + YELLOW + "; -fx-font-size:12px;");

        //SEPARATOR
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:" + ACCENT2 + ";");

        //NOTES TEXT
        Label notesText = new Label("(Load a project to see notes here)");
        notesText.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:13px; -fx-line-spacing:4;");
        notesText.setWrapText(true);
        notesText.setMaxWidth(Double.MAX_VALUE);

        //WRAPPER OF NOTES TEXT
        ScrollPane notesScroll = new ScrollPane(notesText);
        notesScroll.setFitToWidth(true);
        notesScroll.setStyle("-fx-background-color:" + PANEL + "; -fx-background:" + PANEL + ";");
        VBox.setVgrow(notesScroll, Priority.ALWAYS);

        VBox previewCard = new VBox(12,
            previewTitle,
            statusBadge,
            postedLine,
            sep,
            new Label("Notes:") {{
                setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11px;");
            }},
            notesScroll
        );
        previewCard.setStyle("-fx-background-color:" + CARD + "; -fx-background-radius:12;"
            + "-fx-padding:20; -fx-effect:dropshadow(gaussian,#000,14,0.4,0,4);");
        VBox.setVgrow(previewCard, Priority.ALWAYS);

        //TRACK LOADED PROJECT
        final Project[] loaded = {null};

        
        notesInput.textProperty().addListener((obs, oldVal, newVal) -> {
            if (loaded[0] != null) {
                notesText.setText(newVal == null || newVal.isBlank() ? "(no notes yet)" : newVal);
            }
        });

       //UPDATE BEFORE SAVING
        statusBox.setOnAction(e -> {
            if (loaded[0] != null && statusBox.getValue() != null) {
                updateStatusBadge(statusBadge, statusBox.getValue());
            }
        });

        postedPicker.setOnAction(e -> {
            if (loaded[0] != null) {
                LocalDate d = postedPicker.getValue();
                postedLine.setText("Posted on socials:  " + (d != null ? d.toString() : "Not posted yet"));
            }
        });

        //LOAD BUTTON
        loadBtn.setOnAction(e -> {
            String pid = searchField.getText().trim();
            if (pid.isEmpty()) { setFeedback(searchFb, "Enter a Project ID.", false); return; }

            Project p = manager.findProjectById(pid);
            if (p == null) { setFeedback(searchFb, "Project '" + pid + "' not found.", false); return; }

            loaded[0] = p;
            Client c = manager.findClientById(p.getClientId());

            lblTitle.setText(p.getProjectName());
            lblClient.setText(c != null ? c.getName() + "  (" + p.getClientId() + ")" : p.getClientId());
            lblEditor.setText(c != null ? c.getEditorName() : "—");
            lblType.setText(p.getContentType().getDisplayName());
            lblDeadline.setText(p.getDeadlineDisplay());

            statusBox.setValue(p.getStatus());
            postedPicker.setValue(p.getPostedDate());
            notesInput.setText(p.getClientNotes());

            updateStatusBadge(statusBadge, p.getStatus());
            postedLine.setText("Posted on socials:  " + p.getPostedDateDisplay());
            notesText.setText(p.getClientNotes() == null || p.getClientNotes().isBlank()
                    ? "(no notes yet)" : p.getClientNotes());

            setFeedback(searchFb, "Loaded: " + p.getProjectName(), true);
        });

        saveBtn.setOnAction(e -> {
            if (loaded[0] == null) { setFeedback(saveFb, "Load a project first.", false); return; }

            Project p = loaded[0];
            if (statusBox.getValue()    != null) p.setStatus(statusBox.getValue());
            if (postedPicker.getValue() != null) p.setPostedDate(postedPicker.getValue());
            p.setClientNotes(notesInput.getText() == null ? "" : notesInput.getText());
            //UPDATE PREVIEW FOR USERS
            updateStatusBadge(statusBadge, p.getStatus());
            postedLine.setText("Posted on socials:  " + p.getPostedDateDisplay());
            notesText.setText(p.getClientNotes().isBlank() ? "(no notes yet)" : p.getClientNotes());

            save();
            refreshAll();
            rebuildDashStats();
            setFeedback(saveFb, "Saved: '" + p.getProjectName() + "'.", true);
        });
        //LAYOUT
        VBox leftCol = new VBox(14,
            styledCard(new VBox(8, sectionLabel("Project Info"), infoGrid)),
            styledCard(new VBox(8, sectionLabel("Edit Project"), editGrid))
        );
        leftCol.setMinWidth(380);
        leftCol.setMaxWidth(420);

        VBox rightCol = new VBox(previewCard);
        VBox.setVgrow(rightCol, Priority.ALWAYS);
        HBox.setHgrow(rightCol, Priority.ALWAYS);

        HBox mainArea = new HBox(16, leftCol, rightCol);
        mainArea.setPadding(new Insets(0));
        VBox.setVgrow(mainArea, Priority.ALWAYS);

        VBox root = new VBox(16,
            sectionHeader("Project Hub — Client - Editor Communication"),
            searchBar,
            mainArea
        );
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(mainArea, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color:" + BG + "; -fx-background:" + BG + ";");

        tab.setContent(scroll);
        return tab;
    }

    private void updateStatusBadge(Label badge, ProjectStatus status) {
        String color = switch (status) {
            case PENDING     -> YELLOW;
            case APPROVED    -> PURPLE;
            case IN_PROGRESS -> BLUE;
            case COMPLETED, POSTED -> GREEN;
        };
        badge.setText("Status:  " + status.getDisplayName());
        badge.setStyle("-fx-text-fill:" + color + "; -fx-font-size:14px; -fx-font-weight:bold;");
    }
    //PROJECT TABLE VIEW

    @SuppressWarnings("unchecked")
    private TableView<Project> buildProjectTable(ObservableList<Project> list) {
        TableView<Project> table = new TableView<>(list);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:" + PANEL + ";");

        TableColumn<Project,String> colId = tCol("ID", 65);
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProjectId()));

        TableColumn<Project,String> colName = tCol("Title", 160);
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProjectName()));

        TableColumn<Project,String> colClient = tCol("Client", 110);
        colClient.setCellValueFactory(c -> {
            Client cl = manager.findClientById(c.getValue().getClientId());
            return new SimpleStringProperty(cl != null ? cl.getName() : c.getValue().getClientId());
        });

        TableColumn<Project,String> colType = tCol("Type", 100);
        colType.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getContentType().getDisplayName()));
        colType.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-text-fill:" + switch (item) {
                    case "Short Form"  -> ACCENT;
                    case "Long Form"   -> GREEN;
                    case "Documentary" -> BLUE;
                    case "Podcast"     -> PURPLE;
                    default            -> TEXT;
                } + "; -fx-font-weight:bold;");
            }
        });

        TableColumn<Project,String> colDeadline = tCol("Deadline", 95);
        colDeadline.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDeadlineDisplay()));

        TableColumn<Project,String> colPosted = tCol("Posted", 95);
        colPosted.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getPostedDateDisplay()));

        TableColumn<Project,String> colStatus = tCol("Status", 100);
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-text-fill:" + switch (item) {
                    case "Pending"     -> YELLOW;
                    case "Approved"    -> PURPLE;
                    case "In Progress" -> BLUE;
                    case "Completed", "Posted" -> GREEN;
                    default            -> TEXT;
                } + "; -fx-font-weight:bold;");
            }
        });

        // Notes column — truncated preview, full text on hover tooltip
        TableColumn<Project,String> colNotes = tCol("Client Notes", 190);
        colNotes.setCellValueFactory(c -> {
            String notes = c.getValue().getClientNotes();
            if (notes == null || notes.isBlank()) return new SimpleStringProperty("—");
            return new SimpleStringProperty(
                    notes.length() > 55 ? notes.substring(0, 52) + "…" : notes);
        });
        colNotes.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setTooltip(null); return; }
                setText(item);
                setStyle("-fx-text-fill:" + (item.equals("—") ? MUTED : TEXT) + ";");
                // Show full notes on hover
                int idx = getIndex();
                if (idx >= 0 && idx < getTableView().getItems().size()) {
                    Project p = getTableView().getItems().get(idx);
                    if (p != null && p.getClientNotes() != null && !p.getClientNotes().isBlank()) {
                        Tooltip tip = new Tooltip(p.getClientNotes());
                        tip.setWrapText(true);
                        tip.setMaxWidth(300);
                        setTooltip(tip);
                    } else {
                        setTooltip(null);
                    }
                }
            }
        });

        table.getColumns().addAll(colId, colName, colClient, colType,
                                  colDeadline, colPosted, colStatus, colNotes);
        return table;
    }


    //LOAD
    private void loadOnStartup() {
        try {
            manager.loadData();
            clientObsList.setAll(manager.getAllClients());
            projectObsList.setAll(manager.getAllProjects());
        } catch (Exception ex) {
            System.err.println("First launch — no saved data: " + ex.getMessage());
        }
    }

    private void save() {
        try { manager.saveData(); }
        catch (Exception ex) {
            alert("Save Error", "Could not save: " + ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    //AFTER EDIT
    private void refreshAll() {
        clientObsList.setAll(manager.getAllClients());
        refreshProjectTable();
    }

    private void refreshProjectTable() {
        projectObsList.setAll(manager.getAllProjects());
    }
    //UI METHODS

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt); tf.setPrefWidth(220);
        tf.setStyle("-fx-background-color:" + PANEL + "; -fx-text-fill:" + TEXT + ";"
            + "-fx-prompt-text-fill:#555; -fx-border-color:" + ACCENT2 + ";"
            + "-fx-border-radius:6; -fx-background-radius:6; -fx-padding:6 10;");
        return tf;
    }

    private Button accentBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + ACCENT + "; -fx-text-fill:#181926;"
            + "-fx-font-weight:bold; -fx-font-size:13px;"
            + "-fx-padding:8 20; -fx-border-radius:6; -fx-background-radius:6; -fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setOpacity(0.85));
        b.setOnMouseExited (e -> b.setOpacity(1.0));
        return b;
    }

    private Button secondaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + ACCENT2 + "; -fx-text-fill:#181926;"
            + "-fx-font-size:12px; -fx-padding:6 14;"
            + "-fx-border-radius:6; -fx-background-radius:6; -fx-cursor:hand;");
        return b;
    }

    private Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#ED8796; -fx-text-fill:#181926;"
            + "-fx-font-weight:bold; -fx-font-size:12px; -fx-padding:6 16;"
            + "-fx-border-radius:6; -fx-background-radius:6; -fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setOpacity(0.82));
        b.setOnMouseExited (e -> b.setOpacity(1.0));
        return b;
    }

    private Label formLbl(String text) {
        Label l = new Label(text + " :");
        l.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:13px;");
        l.setMinWidth(110); l.setAlignment(Pos.CENTER_RIGHT);
        return l;
    }

    private Label boldInfo(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:13px; -fx-font-weight:bold;");
        return l;
    }

    private Label feedbackLabel() {
        Label l = new Label(); l.setWrapText(true); l.setMaxWidth(340);
        l.setStyle("-fx-font-size:12px;"); return l;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:12px; -fx-font-weight:bold;");
        return l;
    }

    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:" + ACCENT + "; -fx-font-size:18px; -fx-font-weight:bold;");
        return l;
    }

    private GridPane formGrid() {
        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(12);
        g.setPadding(new Insets(10, 8, 8, 8));
        return g;
    }

    private VBox styledCard(VBox content) {
        content.setStyle("-fx-background-color:" + CARD + "; -fx-background-radius:12;"
            + "-fx-padding:16; -fx-effect:dropshadow(gaussian,#000,12,0.4,0,3);");
        return content;
    }

    private <T> TableColumn<T,String> tCol(String title, double w) {
        TableColumn<T,String> c = new TableColumn<>(title);
        c.setPrefWidth(w); return c;
    }

    private String comboStyle() {
        return "-fx-background-color:" + PANEL + "; -fx-text-fill:" + TEXT + ";"
             + "-fx-border-color:" + ACCENT2 + "; -fx-border-radius:6;";
    }

    private String textAreaStyle() {
        return "-fx-background-color:" + PANEL + "; -fx-text-fill:" + TEXT + ";"
             + "-fx-border-color:" + ACCENT2 + "; -fx-border-radius:6;"
             + "-fx-control-inner-background:" + PANEL + ";";
    }

    private void setFeedback(Label lbl, String msg, boolean ok) {
        lbl.setText(msg);
        lbl.setStyle("-fx-font-size:12px; -fx-text-fill:" + (ok ? GREEN : ACCENT) + ";");
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private ProjectStatus statusFromDisplay(String display) {
        for (ProjectStatus s : ProjectStatus.values())
            if (s.getDisplayName().equalsIgnoreCase(display)) return s;
        return null;
    }
}
