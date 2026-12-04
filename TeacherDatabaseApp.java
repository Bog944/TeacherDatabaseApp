import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class TeacherDatabaseApp extends Application {

    // ===== МОДЕЛЬ ДАНИХ =====
    public static class Teacher {
        private String lastName;
        private String firstName;
        private String subject;
        private int experience;

        public Teacher(String lastName, String firstName, String subject, int experience) {
            this.lastName = lastName;
            this.firstName = firstName;
            this.subject = subject;
            this.experience = experience;
        }

        public String getLastName() { return lastName; }
        public String getFirstName() { return firstName; }
        public String getSubject() { return subject; }
        public int getExperience() { return experience; }

        @Override
        public String toString() {
            return lastName + " " + firstName;
        }
    }

    // ===== БАЗА ДАНИХ =====
    public static class TeacherDatabase {
        private final List<Teacher> teachers = new ArrayList<>();

        public void addTeacher(Teacher t) {
            teachers.add(t);
        }

        public List<Teacher> searchByLastName(String query) {
            List<Teacher> result = new ArrayList<>();
            for (Teacher t : teachers) {
                if (t.getLastName().toLowerCase().contains(query.toLowerCase())) {
                    result.add(t);
                }
            }
            return result;
        }

        // Bubble Sort
        public void bubbleSortByLastName() {
            for (int i = 0; i < teachers.size() - 1; i++) {
                for (int j = 0; j < teachers.size() - i - 1; j++) {
                    if (teachers.get(j).getLastName()
                            .compareToIgnoreCase(teachers.get(j + 1).getLastName()) > 0) {

                        Teacher temp = teachers.get(j);
                        teachers.set(j, teachers.get(j + 1));
                        teachers.set(j + 1, temp);
                    }
                }
            }
        }

        public List<Teacher> getAll() {
            return teachers;
        }
    }

    // ===== GUI =====
    private final TeacherDatabase database = new TeacherDatabase();
    private final ObservableList<Teacher> tableData = FXCollections.observableArrayList();

    private TableView<Teacher> table;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        stage.setTitle("База даних учителів");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        root.setTop(createMenu());
        root.setCenter(createTable());
        root.setRight(createControlPanel());
        root.setBottom(createStatusBar());

        stage.setScene(new Scene(root, 900, 500));
        stage.show();
    }

    // ===== МЕНЮ =====
    private MenuBar createMenu() {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("Файл");
        MenuItem exitItem = new MenuItem("Вихід");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().add(exitItem);

        Menu helpMenu = new Menu("Допомога");
        MenuItem about = new MenuItem("Про програму");
        about.setOnAction(e -> showAbout());
        helpMenu.getItems().add(about);

        menuBar.getMenus().addAll(fileMenu, helpMenu);
        return menuBar;
    }

    // ===== ТАБЛИЦЯ =====
    private TableView<Teacher> createTable() {
        table = new TableView<>(tableData);

        TableColumn<Teacher, String> colLastName = new TableColumn<>("Прізвище");
        colLastName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLastName()));

        TableColumn<Teacher, String> colFirstName = new TableColumn<>("Ім’я");
        colFirstName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFirstName()));

        TableColumn<Teacher, String> colSubject = new TableColumn<>("Предмет");
        colSubject.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSubject()));

        TableColumn<Teacher, Integer> colExp = new TableColumn<>("Стаж (років)");
        colExp.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getExperience()).asObject());

        table.getColumns().addAll(colLastName, colFirstName, colSubject, colExp);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        return table;
    }

    // ===== ПАНЕЛЬ КЕРУВАННЯ =====
    private VBox createControlPanel() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setPrefWidth(250);

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Прізвище");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Ім’я");

        TextField subjectField = new TextField();
        subjectField.setPromptText("Предмет");

        TextField expField = new TextField();
        expField.setPromptText("Стаж");

        Button addBtn = new Button("Додати вчителя");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> {
            try {
                Teacher t = new Teacher(
                        lastNameField.getText(),
                        firstNameField.getText(),
                        subjectField.getText(),
                        Integer.parseInt(expField.getText())
                );
                database.addTeacher(t);
                refreshTable(database.getAll());
                updateStatus();
                lastNameField.clear();
                firstNameField.clear();
                subjectField.clear();
                expField.clear();
            } catch (Exception ex) {
                showError("Помилка введення");
            }
        });

        TextField searchField = new TextField();
        searchField.setPromptText("Пошук за прізвищем");

        Button searchBtn = new Button("Пошук");
        searchBtn.setMaxWidth(Double.MAX_VALUE);
        searchBtn.setOnAction(e ->
                refreshTable(database.searchByLastName(searchField.getText()))
        );

        Button sortBtn = new Button("Сортувати (Bubble Sort)");
        sortBtn.setMaxWidth(Double.MAX_VALUE);
        sortBtn.setOnAction(e -> {
            database.bubbleSortByLastName();
            refreshTable(database.getAll());
        });

        box.getChildren().addAll(
                new Label("Дані вчителя:"),
                lastNameField, firstNameField, subjectField, expField,
                addBtn,
                new Separator(),
                searchField, searchBtn,
                sortBtn
        );

        return box;
    }

    // ===== СТАТУС =====
    private HBox createStatusBar() {
        statusLabel = new Label("Записів: 0");
        HBox box = new HBox(statusLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(5));
        return box;
    }

    private void refreshTable(List<Teacher> data) {
        tableData.setAll(data);
    }

    private void updateStatus() {
        statusLabel.setText("Записів: " + database.getAll().size());
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Про програму");
        alert.setHeaderText("База даних учителів");
        alert.setContentText(
                "Навчальний програмний продукт.\n" +
                "Демонстрація алгоритмів додавання,\n" +
                "пошуку та сортування (Bubble Sort).\n\n" +
                "Мова: Java, GUI: JavaFX"
        );
        alert.showAndWait();
    }

    private void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Помилка");
        alert.setContentText(text);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
