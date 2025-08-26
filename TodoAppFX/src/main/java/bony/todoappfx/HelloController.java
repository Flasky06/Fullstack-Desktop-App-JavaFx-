package bony.todoappfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class HelloController {

    @FXML private TableView<TaskDTO> taskTable;
    @FXML private TableColumn<TaskDTO, String> idCol;
    @FXML private TableColumn<TaskDTO, String> titleCol;
    @FXML private TableColumn<TaskDTO, String> descCol;
    @FXML private TableColumn<TaskDTO, String> statusCol;
    @FXML private TableColumn<TaskDTO, String> dueDateCol;

    @FXML private TextField titleField;
    @FXML private TextField descField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private DatePicker dueDatePicker;

    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    private final ObservableList<TaskDTO> taskList = FXCollections.observableArrayList();

    private final String API_URL = "http://localhost:8080/api/tasks";

    @FXML
    public void initialize() {
        // Table column mappings
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        taskTable.setItems(taskList);

        // Fill status combo
        statusCombo.getItems().addAll("PENDING", "IN_PROGRESS", "DONE");

        // Add listener for table selection
        taskTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldSelection, newSelection) -> {
            boolean isSelected = newSelection != null;
            updateButton.setDisable(!isSelected);
            deleteButton.setDisable(!isSelected);
            if (isSelected) {
                populateForm(newSelection);
            } else {
                clearForm();
            }
        });
    }

    @FXML
    private void onLoadTasks() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                var tasks = objectMapper.readValue(response.body(), new TypeReference<java.util.List<TaskDTO>>() {});
                taskList.setAll(tasks);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Tasks loaded successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load tasks. Status: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Exception: " + e.getMessage());
        }
    }

    @FXML
    private void onAddTask() {
        if (!validateForm()) return;

        TaskDTO newTask = new TaskDTO();
        newTask.setTitle(titleField.getText());
        newTask.setDescription(descField.getText());
        newTask.setStatus(statusCombo.getValue());
        newTask.setDueDate(dueDatePicker.getValue().toString() + "T00:00:00");

        try {
            String taskJson = objectMapper.writeValueAsString(newTask);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(taskJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Accept both 200 (OK) and 201 (Created) status codes
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                onLoadTasks();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Task added successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add task. Status: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Exception: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdateTask() {
        TaskDTO selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask == null) return;
        if (!validateForm()) return;

        try {
            TaskDTO updatedTask = new TaskDTO();
            updatedTask.setTitle(titleField.getText());
            updatedTask.setDescription(descField.getText());
            updatedTask.setStatus(statusCombo.getValue());
            updatedTask.setDueDate(dueDatePicker.getValue().toString() + "T00:00:00");

            String taskJson = objectMapper.writeValueAsString(updatedTask);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/" + selectedTask.getId()))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(taskJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                onLoadTasks();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Task updated successfully!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update task. Status: " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Exception: " + e.getMessage());
        }
    }

    @FXML
    private void onDeleteTask() {
        TaskDTO selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask == null) return;

        Optional<ButtonType> result = showAlert(Alert.AlertType.CONFIRMATION, "Confirm Deletion", "Are you sure you want to delete this task?");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API_URL + "/" + selectedTask.getId()))
                        .DELETE()
                        .build();

                HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() == 204) {
                    onLoadTasks();
                    clearForm();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Task deleted successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete task. Status: " + response.statusCode());
                }
            } catch (IOException | InterruptedException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Exception: " + e.getMessage());
            }
        }
    }

    private boolean validateForm() {
        if (titleField.getText().isEmpty() || descField.getText().isEmpty() ||
                statusCombo.getValue() == null || dueDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "All fields are required!");
            return false;
        }
        return true;
    }

    private void populateForm(TaskDTO task) {
        titleField.setText(task.getTitle());
        descField.setText(task.getDescription());
        statusCombo.setValue(task.getStatus());
        if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
            dueDatePicker.setValue(LocalDate.parse(task.getDueDate().substring(0, 10)));
        }
    }

    private void clearForm() {
        taskTable.getSelectionModel().clearSelection();
        titleField.clear();
        descField.clear();
        statusCombo.getSelectionModel().clearSelection();
        dueDatePicker.setValue(null);
    }

    private Optional<ButtonType> showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        return alert.showAndWait();
    }
}