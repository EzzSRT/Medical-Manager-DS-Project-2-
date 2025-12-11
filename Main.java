package application;

import java.time.LocalDate;
import java.util.Optional;
import javafx.application.Application;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.cell.PropertyValueFactory;

public class Main extends Application {

	// Managers
	private PatientManager patientManager;
	private ConditionManager conditionManager;
	private TreatmentManager treatmentManager;
	private MedicationManager medicationManager;
	private SymptomManager symptomManager;
	private ComboBox<String> patientSortComboBox;

	// UI Components
	private TableView<Patient> patientTable;
	private TableView<Treatment> treatmentTable;
	private TableView<Medication> medicationTable;
	private TableView<Symptom> symptomTable;

	private Label currentPatientLabel;
	private Button nextButton;
	private Button prevButton;

	private ObservableList<Patient> patientData;

	@Override
	public void start(Stage primaryStage) {

		initManagers();

		BorderPane root = new BorderPane();

		MenuBar menuBar = buildMenuBar();
		root.setTop(menuBar);

		VBox centerBox = buildCenterArea();
		root.setCenter(centerBox);

		HBox bottomBox = buildBottomArea();
		root.setBottom(bottomBox);

		Scene scene = new Scene(root, 900, 600);
		primaryStage.setTitle("Medical Management System");
		primaryStage.setScene(scene);
		primaryStage.show();

		loadPatientsIntoTable();
		updateCurrentPatientView();
	}

	private void showReportWindow(String title, String content) {
		Stage reportStage = new Stage();
		reportStage.setTitle(title);

		TextArea area = new TextArea(content);
		area.setEditable(false);
		area.setWrapText(true);
		area.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12;");

		BorderPane pane = new BorderPane();
		pane.setCenter(area);
		pane.setPadding(new Insets(10));

		Scene scene = new Scene(pane, 800, 500);
		reportStage.setScene(scene);

		reportStage.initModality(Modality.NONE);

		reportStage.show();
	}

	private void initManagers() {
		conditionManager = new ConditionManager();
		patientManager = new PatientManager(conditionManager);
		treatmentManager = new TreatmentManager(patientManager, conditionManager);
		medicationManager = new MedicationManager(patientManager, conditionManager);
		symptomManager = new SymptomManager(patientManager);

		conditionManager.loadFromFile("conditions.txt");
		patientManager.loadFromFile("patients.txt");
		treatmentManager.loadFromFile("treatments.txt");
		medicationManager.loadFromFile("medications.txt");

	}

	private MenuBar buildMenuBar() {
		MenuBar menuBar = new MenuBar();

		// Patients Menu
		Menu patientMenu = new Menu("Patients");

		MenuItem addPatientItem = new MenuItem("Add Patient");
		MenuItem updatePatientItem = new MenuItem("Update Patient");
		MenuItem deletePatientItem = new MenuItem("Delete Patient");
		MenuItem searchPatientItem = new MenuItem("Search by ID");

		addPatientItem.setOnAction(e -> handleAddPatient());
		updatePatientItem.setOnAction(e -> handleUpdatePatient());
		deletePatientItem.setOnAction(e -> handleDeletePatient());
		searchPatientItem.setOnAction(e -> handleSearchPatient());

		patientMenu.getItems().addAll(addPatientItem, updatePatientItem, deletePatientItem, searchPatientItem);

		// Conditions Menu
		Menu conditionMenu = new Menu("Conditions");

		MenuItem addConditionItem = new MenuItem("Add Condition");
		MenuItem updateConditionItem = new MenuItem("Rename Condition");
		MenuItem deleteConditionItem = new MenuItem("Delete Condition");

		MenuItem addRecTreatmentItem = new MenuItem("Add Recommended Treatment");
		MenuItem removeRecTreatmentItem = new MenuItem("Remove Recommended Treatment");

		MenuItem addRecMedicationItem = new MenuItem("Add Recommended Medication");
		MenuItem removeRecMedicationItem = new MenuItem("Remove Recommended Medication");

		MenuItem viewPatientsByCondItem = new MenuItem("View Patients with Condition");

		addConditionItem.setOnAction(e -> handleAddCondition());
		updateConditionItem.setOnAction(e -> handleRenameCondition());
		deleteConditionItem.setOnAction(e -> handleDeleteCondition());

		addRecTreatmentItem.setOnAction(e -> handleAddRecommendedTreatment());
		removeRecTreatmentItem.setOnAction(e -> handleRemoveRecommendedTreatment());

		addRecMedicationItem.setOnAction(e -> handleAddRecommendedMedication());
		removeRecMedicationItem.setOnAction(e -> handleRemoveRecommendedMedication());

		viewPatientsByCondItem.setOnAction(e -> handleViewPatientsByCondition());

		conditionMenu.getItems().addAll(addConditionItem, updateConditionItem, deleteConditionItem,
				new SeparatorMenuItem(), addRecTreatmentItem, removeRecTreatmentItem, addRecMedicationItem,
				removeRecMedicationItem, new SeparatorMenuItem(), viewPatientsByCondItem);
		// Treatment
		Menu treatmentMenu = new Menu("Treatments");

		MenuItem addTreatmentItem = new MenuItem("Add Treatment (Current Patient)");
		MenuItem updateTreatmentItem = new MenuItem("Update Selected Treatment");
		MenuItem deleteTreatmentItem = new MenuItem("Delete Selected Treatment");
		MenuItem sortByTypeItem = new MenuItem("Sort Treatments by Type");
		MenuItem sortByStartDateItem = new MenuItem("Sort Treatments by Start Date");

		addTreatmentItem.setOnAction(e -> handleAddTreatment());
		updateTreatmentItem.setOnAction(e -> handleUpdateTreatment());
		deleteTreatmentItem.setOnAction(e -> handleDeleteTreatment());
		sortByTypeItem.setOnAction(e -> handleSortTreatmentsByType());
		sortByStartDateItem.setOnAction(e -> handleSortTreatmentsByStartDate());

		treatmentMenu.getItems().addAll(addTreatmentItem, updateTreatmentItem, deleteTreatmentItem, sortByTypeItem,
				sortByStartDateItem);

		// Medications Menu
		Menu medicationMenu = new Menu("Medications");

		MenuItem addMedicationItem = new MenuItem("Add Medication (Current Patient)");
		MenuItem updateMedicationItem = new MenuItem("Update Selected Medication");
		MenuItem deleteMedicationItem = new MenuItem("Delete Selected Medication");
		MenuItem sortByNameItem = new MenuItem("Sort Medications by Name");
		MenuItem sortByFrequencyItem = new MenuItem("Sort Medications by Frequency");

		addMedicationItem.setOnAction(e -> handleAddMedication());
		updateMedicationItem.setOnAction(e -> handleUpdateMedication());
		deleteMedicationItem.setOnAction(e -> handleDeleteMedication());
		sortByNameItem.setOnAction(e -> handleSortMedicationsByName());
		sortByFrequencyItem.setOnAction(e -> handleSortMedicationsByFrequency());

		medicationMenu.getItems().addAll(addMedicationItem, updateMedicationItem, deleteMedicationItem, sortByNameItem,
				sortByFrequencyItem);

		// Symptoms Menu
		Menu symptomMenu = new Menu("Symptoms");

		MenuItem addSymptomItem = new MenuItem("Add Symptom (Current Patient)");
		MenuItem removeSymptomItem = new MenuItem("Remove Selected Symptom");

		addSymptomItem.setOnAction(e -> handleAddSymptom());
		removeSymptomItem.setOnAction(e -> handleRemoveSymptom());

		symptomMenu.getItems().addAll(addSymptomItem, removeSymptomItem);
		// Reports
		Menu reportsMenu = new Menu("Reports");

		MenuItem condReportItem = new MenuItem("Condition Summary Report");
		MenuItem patientReportItem = new MenuItem("Patient Treatment Report");
		MenuItem medReportItem = new MenuItem("Medication Adherence Report");

		condReportItem.setOnAction(e -> {
			String report = buildConditionSummaryReport();
			showReportWindow("Condition Summary Report", report);
		});

		patientReportItem.setOnAction(e -> {
			String report = buildPatientTreatmentReport();
			showReportWindow("Patient Treatment Report", report);
		});

		medReportItem.setOnAction(e -> {
			String report = buildMedicationReport();
			showReportWindow("Medication Adherence Report", report);
		});

		reportsMenu.getItems().addAll(condReportItem, patientReportItem, medReportItem);

		menuBar.getMenus().addAll(patientMenu, conditionMenu, treatmentMenu, medicationMenu, symptomMenu,

				reportsMenu);

		return menuBar;
	}

	private VBox buildCenterArea() {
		VBox box = new VBox(10);
		box.setPadding(new Insets(10));

		patientTable = new TableView<>();
		buildPatientTableColumns();

		patientSortComboBox = new ComboBox<>();
		patientSortComboBox.getItems().addAll("Sort by Name (A-Z)", "Sort by Name (Z-A)");
		patientSortComboBox.setValue("Sort by Name (A-Z)");
		patientSortComboBox.setOnAction(e -> applyPatientSorting());

		HBox sortBox = new HBox(5);
		sortBox.getChildren().addAll(new Label("Sort patients:"), patientSortComboBox);

		treatmentTable = new TableView<>();
		buildTreatmentTableColumns();

		medicationTable = new TableView<>();
		buildMedicationTableColumns();

		symptomTable = new TableView<>();
		buildSymptomTableColumns();

		box.getChildren().addAll(sortBox, new Label("Patients:"), patientTable,
				new Label("Treatments for current patient:"), treatmentTable,
				new Label("Medications for current patient:"), medicationTable,
				new Label("Symptoms for current patient:"), symptomTable);

		return box;
	}

	private HBox buildBottomArea() {
		HBox box = new HBox(10);
		box.setPadding(new Insets(10));
		box.setAlignment(Pos.CENTER_LEFT);

		prevButton = new Button("Previous Patient");
		nextButton = new Button("Next Patient");
		currentPatientLabel = new Label("Current: (none)");

		prevButton.setOnAction(e -> handlePrevious());
		nextButton.setOnAction(e -> handleNext());

		box.getChildren().addAll(prevButton, nextButton, currentPatientLabel);

		return box;
	}

	private void buildPatientTableColumns() {
		TableColumn<Patient, Integer> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Patient, String> nameCol = new TableColumn<>("Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Patient, Integer> ageCol = new TableColumn<>("Age");
		ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));

		TableColumn<Patient, String> conditionCol = new TableColumn<>("Condition");
		conditionCol.setCellValueFactory(new PropertyValueFactory<>("condition"));

		patientTable.getColumns().addAll(idCol, nameCol, ageCol, conditionCol);
	}

	private void buildTreatmentTableColumns() {
		TableColumn<Treatment, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Treatment, String> typeCol = new TableColumn<>("Type");
		typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

		TableColumn<Treatment, String> startCol = new TableColumn<>("Start Date");
		startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));

		TableColumn<Treatment, String> endCol = new TableColumn<>("End Date");
		endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));

		treatmentTable.getColumns().addAll(idCol, typeCol, startCol, endCol);
	}

	private void buildMedicationTableColumns() {
		TableColumn<Medication, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Medication, String> nameCol = new TableColumn<>("Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Medication, String> dosageCol = new TableColumn<>("Dosage");
		dosageCol.setCellValueFactory(new PropertyValueFactory<>("dosage"));

		TableColumn<Medication, String> freqCol = new TableColumn<>("Frequency");
		freqCol.setCellValueFactory(new PropertyValueFactory<>("frequency"));

		medicationTable.getColumns().addAll(idCol, nameCol, dosageCol, freqCol);
	}

	private void buildSymptomTableColumns() {
		TableColumn<Symptom, String> descCol = new TableColumn<>("Description");
		descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

		TableColumn<Symptom, String> dateCol = new TableColumn<>("Date");
		dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

		symptomTable.getColumns().addAll(descCol, dateCol);
	}

	private void loadPatientsIntoTable() {
		patientData = FXCollections.observableArrayList();
		DoubleLinkedList list = patientManager.getAllPatients();
		if (list != null && !list.isEmpty()) {
			Node current = list.getFront();
			while (current != null) {
				Patient p = (Patient) current.getElement();
				patientData.add(p);
				current = current.getNext();
			}
		}
		patientTable.setItems(patientData);

		if (!patientData.isEmpty()) {
			patientTable.getSelectionModel().select(0);
		}
	}

	private void updateCurrentPatientView() {
		Patient currentPatient = patientManager.getCurrentPatient();
		if (currentPatient == null) {
			currentPatientLabel.setText("Current: (none)");
			treatmentTable.getItems().clear();
			medicationTable.getItems().clear();
			return;
		}

		currentPatientLabel.setText("Current: " + currentPatient.getName() + " (ID: " + currentPatient.getId()
				+ ", Condition: "
				+ (currentPatient.getCondition() != null ? currentPatient.getCondition().getName() : "-") + ")");

		ObservableList<Treatment> tData = FXCollections.observableArrayList();
		DoubleLinkedList tList = currentPatient.getTreatments();
		if (tList != null && !tList.isEmpty()) {
			Node node = tList.getFront();
			while (node != null) {
				tData.add((Treatment) node.getElement());
				node = node.getNext();
			}
		}
		treatmentTable.setItems(tData);

		ObservableList<Medication> mData = FXCollections.observableArrayList();
		DoubleLinkedList mList = currentPatient.getMedications();
		if (mList != null && !mList.isEmpty()) {
			Node node = mList.getFront();
			while (node != null) {
				mData.add((Medication) node.getElement());
				node = node.getNext();
			}
		}
		medicationTable.setItems(mData);

		ObservableList<Symptom> sData = FXCollections.observableArrayList();
		DoubleLinkedList sList = currentPatient.getSymptoms();
		if (sList != null && !sList.isEmpty()) {
			Node node = sList.getFront();
			while (node != null) {
				Symptom s = (Symptom) node.getElement();
				sData.add(s);
				node = node.getNext();
			}
		}
		symptomTable.setItems(sData);

	}

	private void showPatientInTables(Patient p) {
		if (p == null)
			return;

		patientTable.getItems().clear();
		patientTable.getItems().add(p);

		treatmentTable.getItems().clear();
		Node tNode = p.getTreatments().getFront();
		while (tNode != null) {
			Treatment t = (Treatment) tNode.getElement();
			treatmentTable.getItems().add(t);
			tNode = tNode.getNext();
		}

		medicationTable.getItems().clear();
		Node mNode = p.getMedications().getFront();
		while (mNode != null) {
			Medication m = (Medication) mNode.getElement();
			medicationTable.getItems().add(m);
			mNode = mNode.getNext();
		}

		symptomTable.getItems().clear();
		DoubleLinkedList sList = p.getSymptoms();
		if (sList != null && !sList.isEmpty()) {
			Node sNode = sList.getFront();
			while (sNode != null) {
				Symptom s = (Symptom) sNode.getElement();
				symptomTable.getItems().add(s);
				sNode = sNode.getNext();
			}
		}

		currentPatientLabel
				.setText("Current: " + p.getName() + " (ID: " + p.getId() + ", Condition: " + p.getCondition() + ")");
	}

	private void handleNext() {
		Patient p = patientManager.nextPatient();
		showPatientInTables(p);
	}

	private void handlePrevious() {
		Patient p = patientManager.previousPatient();
		showPatientInTables(p);
	}

	private void handleAddSymptom() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		TextInputDialog descDialog = new TextInputDialog();
		descDialog.setTitle("Add Symptom");
		descDialog.setHeaderText("Add Symptom for " + current.getName());
		descDialog.setContentText("Description:");

		Optional<String> descResult = descDialog.showAndWait();
		if (!descResult.isPresent() || descResult.get().trim().isEmpty()) {
			return;
		}
		String description = descResult.get().trim();

		Dialog<LocalDate> dialog = new Dialog<>();
		dialog.setTitle("Select Date");
		dialog.setHeaderText("Choose symptom date");

		DatePicker datePicker = new DatePicker();

		dialog.getDialogPane().setContent(datePicker);

		ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
		dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

		dialog.setResultConverter(button -> {
			if (button == okButton) {
				return datePicker.getValue();
			}
			return null;
		});

		Optional<LocalDate> result = dialog.showAndWait();
		if (!result.isPresent() || result.get() == null) {
			return;
		}

		LocalDate localDate = result.get();

		String date = localDate.getDayOfMonth() + "." + localDate.getMonthValue() + "." + localDate.getYear();

		boolean added = symptomManager.addSymptom(current.getId(), description, date);
		if (!added) {
			System.out.println("Failed to add symptom.");
			return;
		}

		showPatientInTables(current);
	}

	private void handleRemoveSymptom() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		Symptom selected = symptomTable.getSelectionModel().getSelectedItem();
		int index = symptomTable.getSelectionModel().getSelectedIndex();

		if (selected == null || index < 0) {
			System.out.println("No symptom selected.");
			return;
		}

		boolean removed = symptomManager.removeSymptomByIndex(current.getId(), index);
		if (!removed) {
			System.out.println("Failed to remove symptom.");
			return;
		}

		showPatientInTables(current);
	}

	private void handleAddTreatment() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		TextInputDialog idDialog = new TextInputDialog();
		idDialog.setTitle("Add Treatment");
		idDialog.setHeaderText("Add Treatment for " + current.getName());
		idDialog.setContentText("Treatment ID:");

		Optional<String> idResult = idDialog.showAndWait();
		if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
			return;
		}
		String treatmentId = idResult.get().trim();

		TextInputDialog typeDialog = new TextInputDialog();
		typeDialog.setTitle("Add Treatment");
		typeDialog.setHeaderText("Add Treatment for " + current.getName());
		typeDialog.setContentText("Type (e.g. Insulin therapy):");

		Optional<String> typeResult = typeDialog.showAndWait();
		if (!typeResult.isPresent() || typeResult.get().trim().isEmpty()) {
			return;
		}
		String type = typeResult.get().trim();

		Dialog<Boolean> dateDialog = new Dialog<>();
		dateDialog.setTitle("Select Dates");
		dateDialog.setHeaderText("Select start and end date for treatment");

		DatePicker startPicker = new DatePicker();
		DatePicker endPicker = new DatePicker();

		VBox box = new VBox(10);
		box.getChildren().addAll(new Label("Start Date:"), startPicker, new Label("End Date:"), endPicker);

		dateDialog.getDialogPane().setContent(box);

		ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
		dateDialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

		dateDialog.setResultConverter(button -> {
			if (button == okButton) {
				return true;
			}
			return false;
		});

		Optional<Boolean> dateResult = dateDialog.showAndWait();
		if (!dateResult.isPresent() || !dateResult.get()) {
			return;
		}

		if (startPicker.getValue() == null || endPicker.getValue() == null) {
			System.out.println("Dates are required.");
			return;
		}

		LocalDate sd = startPicker.getValue();
		LocalDate ed = endPicker.getValue();

		String startDate = sd.getDayOfMonth() + "." + sd.getMonthValue() + "." + sd.getYear();
		String endDate = ed.getDayOfMonth() + "." + ed.getMonthValue() + "." + ed.getYear();

		boolean added = treatmentManager.addTreatment(current.getId(), treatmentId, type, startDate, endDate);

		if (!added) {
			System.out.println("Failed to add treatment (maybe not recommended or invalid?)");
			return;
		}

		showPatientInTables(current);
	}

	private void handleDeleteTreatment() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		Treatment selected = treatmentTable.getSelectionModel().getSelectedItem();
		int index = treatmentTable.getSelectionModel().getSelectedIndex();

		if (selected == null || index < 0) {
			System.out.println("No treatment selected.");
			return;
		}

		boolean removed = treatmentManager.deleteTreatment(current.getId(), selected.getId());
		if (!removed) {
			System.out.println("Failed to delete treatment.");
			return;
		}

		showPatientInTables(current);
	}

	private void handleSortTreatmentsByType() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null)
			return;

		treatmentManager.sortByType(current.getId());
		showPatientInTables(current);
	}

	private void handleSortTreatmentsByStartDate() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null)
			return;

		treatmentManager.sortByStartDate(current.getId());
		showPatientInTables(current);
	}

	private void handleUpdateTreatment() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		Treatment selected = treatmentTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			System.out.println("No treatment selected.");
			return;
		}

		String treatmentId = selected.getId();

		TextInputDialog typeDialog = new TextInputDialog(selected.getType());
		typeDialog.setTitle("Update Treatment");
		typeDialog.setHeaderText("Update Treatment for " + current.getName());
		typeDialog.setContentText("Type:");

		Optional<String> typeResult = typeDialog.showAndWait();
		if (!typeResult.isPresent() || typeResult.get().trim().isEmpty()) {
			return;
		}
		String newType = typeResult.get().trim();

		Dialog<Boolean> dateDialog = new Dialog<>();
		dateDialog.setTitle("Update Dates");
		dateDialog.setHeaderText("Update start/end date for treatment\n" + "Current start: " + selected.getStartDate()
				+ "\n" + "Current end  : " + selected.getEndDate());

		DatePicker startPicker = new DatePicker();
		DatePicker endPicker = new DatePicker();

		VBox box = new VBox(10);
		box.getChildren().addAll(new Label("New Start Date:"), startPicker, new Label("New End Date:"), endPicker);

		dateDialog.getDialogPane().setContent(box);

		ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
		dateDialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

		dateDialog.setResultConverter(button -> {
			if (button == okButton) {
				return true;
			}
			return false;
		});

		Optional<Boolean> dateResult = dateDialog.showAndWait();
		if (!dateResult.isPresent() || !dateResult.get()) {
			return;
		}

		if (startPicker.getValue() == null || endPicker.getValue() == null) {
			System.out.println("Dates are required.");
			return;
		}

		LocalDate sd = startPicker.getValue();
		LocalDate ed = endPicker.getValue();

		String newStartDate = sd.getDayOfMonth() + "." + sd.getMonthValue() + "." + sd.getYear();
		String newEndDate = ed.getDayOfMonth() + "." + ed.getMonthValue() + "." + ed.getYear();

		boolean updated = treatmentManager.updateTreatment(current.getId(), treatmentId, newType, newStartDate,
				newEndDate);

		if (!updated) {
			System.out.println("Failed to update treatment. (maybe new type is not recommended for this condition)");
			return;
		}

		showPatientInTables(current);
	}

	private void handleAddMedication() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		TextInputDialog idDialog = new TextInputDialog();
		idDialog.setTitle("Add Medication");
		idDialog.setHeaderText("Add Medication for " + current.getName());
		idDialog.setContentText("Medication ID:");

		Optional<String> idResult = idDialog.showAndWait();
		if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
			return;
		}
		String medId = idResult.get().trim();

		TextInputDialog nameDialog = new TextInputDialog();
		nameDialog.setTitle("Add Medication");
		nameDialog.setHeaderText("Add Medication for " + current.getName());
		nameDialog.setContentText("Name:");

		Optional<String> nameResult = nameDialog.showAndWait();
		if (!nameResult.isPresent() || nameResult.get().trim().isEmpty()) {
			return;
		}
		String name = nameResult.get().trim();

		TextInputDialog dosageDialog = new TextInputDialog();
		dosageDialog.setTitle("Add Medication");
		dosageDialog.setHeaderText("Add Medication for " + current.getName());
		dosageDialog.setContentText("Dosage (e.g. 500 mg):");

		Optional<String> dosageResult = dosageDialog.showAndWait();
		if (!dosageResult.isPresent() || dosageResult.get().trim().isEmpty()) {
			return;
		}
		String dosage = dosageResult.get().trim();

		TextInputDialog freqDialog = new TextInputDialog();
		freqDialog.setTitle("Add Medication");
		freqDialog.setHeaderText("Add Medication for " + current.getName());
		freqDialog.setContentText("Frequency (e.g. Daily / Twice Daily):");

		Optional<String> freqResult = freqDialog.showAndWait();
		if (!freqResult.isPresent() || freqResult.get().trim().isEmpty()) {
			return;
		}
		String frequency = freqResult.get().trim();

		boolean added = medicationManager.addMedication(current.getId(), medId, name, dosage, frequency);

		if (!added) {
			System.out.println("Failed to add medication (maybe not recommended for this condition).");
			return;
		}

		TextInputDialog dateDialog = new TextInputDialog();
		dateDialog.setTitle("Last Refill Date");
		dateDialog.setHeaderText("Enter last refill date (optional) for " + name);
		dateDialog.setContentText("Date (e.g. 05.11.2025):");

		Optional<String> dateResult = dateDialog.showAndWait();
		if (dateResult.isPresent()) {
			String dateStr = dateResult.get().trim();
			if (!dateStr.isEmpty()) {
				medicationManager.updateLastRefill(current.getId(), medId, dateStr);
			}
		}

		showPatientInTables(current);

	}

	private void handleDeleteMedication() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		Medication selected = medicationTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			System.out.println("No medication selected.");
			return;
		}

		boolean removed = medicationManager.deleteMedication(current.getId(), selected.getId());

		if (!removed) {
			System.out.println("Failed to delete medication.");
			return;
		}

		showPatientInTables(current);
	}

	private void handleUpdateMedication() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null) {
			System.out.println("No current patient selected.");
			return;
		}

		Medication selected = medicationTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			System.out.println("No medication selected.");
			return;
		}

		String medId = selected.getId();

		// Name
		TextInputDialog nameDialog = new TextInputDialog(selected.getName());
		nameDialog.setTitle("Update Medication");
		nameDialog.setHeaderText("Update Medication for " + current.getName());
		nameDialog.setContentText("Name:");
		Optional<String> nameResult = nameDialog.showAndWait();
		if (!nameResult.isPresent() || nameResult.get().trim().isEmpty()) {
			return;
		}
		String newName = nameResult.get().trim();

		// Dosage
		TextInputDialog dosageDialog = new TextInputDialog(selected.getDosage());
		dosageDialog.setTitle("Update Medication");
		dosageDialog.setHeaderText("Update Medication for " + current.getName());
		dosageDialog.setContentText("Dosage:");
		Optional<String> dosageResult = dosageDialog.showAndWait();
		if (!dosageResult.isPresent() || dosageResult.get().trim().isEmpty()) {
			return;
		}
		String newDosage = dosageResult.get().trim();

		// Frequency
		TextInputDialog freqDialog = new TextInputDialog(selected.getFrequency());
		freqDialog.setTitle("Update Medication");
		freqDialog.setHeaderText("Update Medication for " + current.getName());
		freqDialog.setContentText("Frequency:");
		Optional<String> freqResult = freqDialog.showAndWait();
		if (!freqResult.isPresent() || freqResult.get().trim().isEmpty()) {
			return;
		}
		String newFrequency = freqResult.get().trim();

		boolean updated = medicationManager.updateMedication(current.getId(), medId, newName, newDosage, newFrequency);

		if (!updated) {
			System.out.println("Failed to update medication.");
			return;
		}

		String oldRefill = medicationManager.getLastRefill(current.getId(), medId);
		TextInputDialog dateDialog = new TextInputDialog(oldRefill.equals("N/A") ? "" : oldRefill);
		dateDialog.setTitle("Update Last Refill");
		dateDialog.setHeaderText("Update last refill date (optional)");
		dateDialog.setContentText("New last refill date (leave empty to keep current):");

		Optional<String> dateResult = dateDialog.showAndWait();
		if (dateResult.isPresent()) {
			String dateStr = dateResult.get().trim();
			if (!dateStr.isEmpty()) {
				medicationManager.updateLastRefill(current.getId(), medId, dateStr);
			}
		}

		showPatientInTables(current);

	}

	private void handleSortMedicationsByName() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null)
			return;

		medicationManager.sortByName(current.getId());
		showPatientInTables(current);
	}

	private void handleSortMedicationsByFrequency() {
		Patient current = patientManager.getCurrentPatient();
		if (current == null)
			return;

		medicationManager.sortByFrequency(current.getId());
		showPatientInTables(current);
	}

	private void handleAddPatient() {
		// ID
		TextInputDialog idDialog = new TextInputDialog();
		idDialog.setTitle("Add Patient");
		idDialog.setHeaderText("Add new patient");
		idDialog.setContentText("Patient ID (integer):");

		Optional<String> idResult = idDialog.showAndWait();
		if (!idResult.isPresent() || idResult.get().trim().isEmpty()) {
			return;
		}

		int id;
		try {
			id = Integer.parseInt(idResult.get().trim());
		} catch (NumberFormatException ex) {
			System.out.println("Invalid ID (must be integer).");
			return;
		}

		// Name
		TextInputDialog nameDialog = new TextInputDialog();
		nameDialog.setTitle("Add Patient");
		nameDialog.setHeaderText("Add new patient");
		nameDialog.setContentText("Name:");

		Optional<String> nameResult = nameDialog.showAndWait();
		if (!nameResult.isPresent() || nameResult.get().trim().isEmpty()) {
			return;
		}
		String name = nameResult.get().trim();

		// Age
		TextInputDialog ageDialog = new TextInputDialog();
		ageDialog.setTitle("Add Patient");
		ageDialog.setHeaderText("Add new patient");
		ageDialog.setContentText("Age (integer):");

		Optional<String> ageResult = ageDialog.showAndWait();
		if (!ageResult.isPresent() || ageResult.get().trim().isEmpty()) {
			return;
		}

		int age;
		try {
			age = Integer.parseInt(ageResult.get().trim());
		} catch (NumberFormatException ex) {
			System.out.println("Invalid age (must be integer).");
			return;
		}

		// Condition name
		TextInputDialog condDialog = new TextInputDialog();
		condDialog.setTitle("Add Patient");
		condDialog.setHeaderText("Add new patient");
		condDialog.setContentText("Condition name (must exist):");

		Optional<String> condResult = condDialog.showAndWait();
		if (!condResult.isPresent() || condResult.get().trim().isEmpty()) {
			return;
		}
		String conditionName = condResult.get().trim();

		boolean added = patientManager.addPatient(id, name, age, conditionName);
		if (!added) {
			System.out.println("Failed to add patient (ID exists or condition not found).");
			return;
		}

		loadPatientsIntoTable();

		Patient p = patientManager.findById(id);
		if (p != null) {
			showPatientInTables(p);
		}
	}

	private void handleUpdatePatient() {
		Patient selected = patientTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			System.out.println("No patient selected to update.");
			return;
		}

		int id = selected.getId();

		TextInputDialog nameDialog = new TextInputDialog(selected.getName());
		nameDialog.setTitle("Update Patient");
		nameDialog.setHeaderText("Update patient " + selected.getName());
		nameDialog.setContentText("Name:");

		Optional<String> nameResult = nameDialog.showAndWait();
		if (!nameResult.isPresent() || nameResult.get().trim().isEmpty()) {
			return;
		}
		String newName = nameResult.get().trim();

		TextInputDialog ageDialog = new TextInputDialog(String.valueOf(selected.getAge()));
		ageDialog.setTitle("Update Patient");
		ageDialog.setHeaderText("Update patient " + selected.getName());
		ageDialog.setContentText("Age:");

		Optional<String> ageResult = ageDialog.showAndWait();
		if (!ageResult.isPresent() || ageResult.get().trim().isEmpty()) {
			return;
		}

		int newAge;
		try {
			newAge = Integer.parseInt(ageResult.get().trim());
		} catch (NumberFormatException ex) {
			System.out.println("Invalid age.");
			return;
		}

		String oldConditionName = (selected.getCondition() != null) ? selected.getCondition().getName() : "";
		TextInputDialog condDialog = new TextInputDialog(oldConditionName);
		condDialog.setTitle("Update Patient");
		condDialog.setHeaderText("Update patient " + selected.getName());
		condDialog.setContentText("Condition name:");

		Optional<String> condResult = condDialog.showAndWait();
		if (!condResult.isPresent() || condResult.get().trim().isEmpty()) {
			return;
		}
		String newConditionName = condResult.get().trim();

		boolean updated = patientManager.updatePatient(id, newName, newAge, newConditionName);
		if (!updated) {
			System.out.println("Failed to update patient (maybe condition not found?).");
			return;
		}

		loadPatientsIntoTable();
		Patient p = patientManager.findById(id);
		if (p != null) {
			showPatientInTables(p);
		}
	}

	private void handleDeletePatient() {
		Patient selected = patientTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			System.out.println("No patient selected to delete.");
			return;
		}

		int id = selected.getId();

		boolean deleted = patientManager.deletePatient(id);
		if (!deleted) {
			System.out.println("Failed to delete patient.");
			return;
		}

		loadPatientsIntoTable();

		Patient current = patientManager.getCurrentPatient();
		if (current != null) {
			showPatientInTables(current);
		} else {
			patientTable.getItems().clear();
			treatmentTable.getItems().clear();
			medicationTable.getItems().clear();
			symptomTable.getItems().clear();
			currentPatientLabel.setText("No current patient");
		}
	}

	private void handleSearchPatient() {
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Search Patient");
		dialog.setHeaderText("Search patient by ID");
		dialog.setContentText("Patient ID:");

		Optional<String> result = dialog.showAndWait();
		if (!result.isPresent() || result.get().trim().isEmpty()) {
			return;
		}

		int id;
		try {
			id = Integer.parseInt(result.get().trim());
		} catch (NumberFormatException ex) {
			System.out.println("Invalid ID.");
			return;
		}

		Patient p = patientManager.findById(id);
		if (p == null) {
			System.out.println("No patient found with ID " + id);
			return;
		}

		showPatientInTables(p);
	}

	private void handleAddCondition() {
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Add Condition");
		dialog.setHeaderText("Add new condition");
		dialog.setContentText("Condition name:");

		Optional<String> result = dialog.showAndWait();
		if (!result.isPresent() || result.get().trim().isEmpty())
			return;

		String name = result.get().trim();

		boolean added = conditionManager.addCondition(name);
		if (!added) {
			System.out.println("Failed to add condition (maybe exists or invalid name).");
			return;
		}

		System.out.println("Condition added: " + name);
	}

	private void handleRenameCondition() {

		TextInputDialog oldDialog = new TextInputDialog();
		oldDialog.setTitle("Rename Condition");
		oldDialog.setHeaderText("Rename condition");
		oldDialog.setContentText("Current condition name:");

		Optional<String> oldResult = oldDialog.showAndWait();
		if (!oldResult.isPresent() || oldResult.get().trim().isEmpty())
			return;
		String oldName = oldResult.get().trim();

		TextInputDialog newDialog = new TextInputDialog();
		newDialog.setTitle("Rename Condition");
		newDialog.setHeaderText("Rename condition");
		newDialog.setContentText("New condition name:");

		Optional<String> newResult = newDialog.showAndWait();
		if (!newResult.isPresent() || newResult.get().trim().isEmpty())
			return;
		String newName = newResult.get().trim();

		boolean updated = conditionManager.updateConditionName(oldName, newName);
		if (!updated) {
			System.out.println("Failed to rename condition (not found or new name exists).");
			return;
		}

		System.out.println("Condition renamed from " + oldName + " to " + newName);
	}

	private void handleDeleteCondition() {
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("Delete Condition");
		dialog.setHeaderText("Delete condition");
		dialog.setContentText("Condition name:");

		Optional<String> result = dialog.showAndWait();
		if (!result.isPresent() || result.get().trim().isEmpty())
			return;

		String name = result.get().trim();

		boolean deleted = conditionManager.deleteCondition(name);
		if (!deleted) {
			System.out.println("Failed to delete condition (maybe not found).");
			return;
		}

		System.out.println("Condition deleted: " + name);
	}

	private void handleAddRecommendedTreatment() {

		TextInputDialog condDialog = new TextInputDialog();
		condDialog.setTitle("Add Recommended Treatment");
		condDialog.setHeaderText("Add recommended treatment");
		condDialog.setContentText("Condition name:");

		Optional<String> cRes = condDialog.showAndWait();
		if (!cRes.isPresent() || cRes.get().trim().isEmpty())
			return;
		String conditionName = cRes.get().trim();

		TextInputDialog tDialog = new TextInputDialog();
		tDialog.setTitle("Add Recommended Treatment");
		tDialog.setHeaderText("Add recommended treatment for " + conditionName);
		tDialog.setContentText("Treatment type:");

		Optional<String> tRes = tDialog.showAndWait();
		if (!tRes.isPresent() || tRes.get().trim().isEmpty())
			return;
		String treatmentType = tRes.get().trim();

		boolean added = conditionManager.addRecommendedTreatmentToCondition(conditionName, treatmentType);
		if (!added) {
			System.out.println("Failed to add recommended treatment (condition not found or already exists).");
			return;
		}

		System.out.println("Recommended treatment added to " + conditionName + ": " + treatmentType);
	}

	private void handleRemoveRecommendedTreatment() {
		TextInputDialog condDialog = new TextInputDialog();
		condDialog.setTitle("Remove Recommended Treatment");
		condDialog.setHeaderText("Remove recommended treatment");
		condDialog.setContentText("Condition name:");

		Optional<String> cRes = condDialog.showAndWait();
		if (!cRes.isPresent() || cRes.get().trim().isEmpty())
			return;
		String conditionName = cRes.get().trim();

		TextInputDialog tDialog = new TextInputDialog();
		tDialog.setTitle("Remove Recommended Treatment");
		tDialog.setHeaderText("Remove recommended treatment for " + conditionName);
		tDialog.setContentText("Treatment type:");

		Optional<String> tRes = tDialog.showAndWait();
		if (!tRes.isPresent() || tRes.get().trim().isEmpty())
			return;
		String treatmentType = tRes.get().trim();

		boolean removed = conditionManager.removeRecommendedTreatmentFromCondition(conditionName, treatmentType);
		if (!removed) {
			System.out.println("Failed to remove recommended treatment.");
			return;
		}

		System.out.println("Recommended treatment removed from " + conditionName + ": " + treatmentType);
	}

	private void handleAddRecommendedMedication() {
		TextInputDialog condDialog = new TextInputDialog();
		condDialog.setTitle("Add Recommended Medication");
		condDialog.setHeaderText("Add recommended medication");
		condDialog.setContentText("Condition name:");

		Optional<String> cRes = condDialog.showAndWait();
		if (!cRes.isPresent() || cRes.get().trim().isEmpty())
			return;
		String conditionName = cRes.get().trim();

		TextInputDialog mDialog = new TextInputDialog();
		mDialog.setTitle("Add Recommended Medication");
		mDialog.setHeaderText("Add recommended medication for " + conditionName);
		mDialog.setContentText("Medication name:");

		Optional<String> mRes = mDialog.showAndWait();
		if (!mRes.isPresent() || mRes.get().trim().isEmpty())
			return;
		String medName = mRes.get().trim();

		boolean added = conditionManager.addRecommendedMedicationToCondition(conditionName, medName);
		if (!added) {
			System.out.println("Failed to add recommended medication.");
			return;
		}

		System.out.println("Recommended medication added to " + conditionName + ": " + medName);
	}

	private void handleRemoveRecommendedMedication() {
		TextInputDialog condDialog = new TextInputDialog();
		condDialog.setTitle("Remove Recommended Medication");
		condDialog.setHeaderText("Remove recommended medication");
		condDialog.setContentText("Condition name:");

		Optional<String> cRes = condDialog.showAndWait();
		if (!cRes.isPresent() || cRes.get().trim().isEmpty())
			return;
		String conditionName = cRes.get().trim();

		TextInputDialog mDialog = new TextInputDialog();
		mDialog.setTitle("Remove Recommended Medication");
		mDialog.setHeaderText("Remove recommended medication for " + conditionName);
		mDialog.setContentText("Medication name:");

		Optional<String> mRes = mDialog.showAndWait();
		if (!mRes.isPresent() || mRes.get().trim().isEmpty())
			return;
		String medName = mRes.get().trim();

		boolean removed = conditionManager.removeRecommendedMedicationFromCondition(conditionName, medName);
		if (!removed) {
			System.out.println("Failed to remove recommended medication.");
			return;
		}

		System.out.println("Recommended medication removed from " + conditionName + ": " + medName);
	}

	private void handleViewPatientsByCondition() {
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle("View Patients by Condition");
		dialog.setHeaderText("Show all patients with a specific condition");
		dialog.setContentText("Condition name:");

		Optional<String> res = dialog.showAndWait();
		if (!res.isPresent() || res.get().trim().isEmpty())
			return;

		String conditionName = res.get().trim();

		Condition c = conditionManager.findByName(conditionName);
		if (c == null) {
			System.out.println("Condition not found: " + conditionName);
			return;
		}

		patientTable.getItems().clear();

		DoubleLinkedList list = patientManager.getAllPatients();
		if (list == null || list.isEmpty())
			return;

		Node pNode = list.getFront();
		while (pNode != null) {
			Patient p = (Patient) pNode.getElement();
			if (p.getCondition() != null && p.getCondition().getName().equalsIgnoreCase(conditionName)) {
				patientTable.getItems().add(p);
			}
			pNode = pNode.getNext();
		}

		currentPatientLabel.setText("Patients with condition: " + conditionName);
	}

	private String buildConditionSummaryReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("===== CONDITION SUMMARY REPORT =====\n\n");

		DoubleLinkedList condList = conditionManager.getConditions();
		if (condList == null || condList.getSize() == 0) {
			sb.append("No conditions.\n");
			return sb.toString();
		}

		boolean swapped;
		do {
			swapped = false;
			Node current = condList.getFront();
			while (current != null && current.getNext() != null) {
				Condition a = (Condition) current.getElement();
				Condition b = (Condition) current.getNext().getElement();

				String nameA = (a.getName() == null) ? "" : a.getName();
				String nameB = (b.getName() == null) ? "" : b.getName();

				if (nameA.compareToIgnoreCase(nameB) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}
				current = current.getNext();
			}
		} while (swapped);

		DoubleLinkedList patientsList = patientManager.getAllPatients();

		Node cNode = condList.getFront();
		while (cNode != null) {
			Condition c = (Condition) cNode.getElement();

			int patientCount = 0;
			if (patientsList != null && patientsList.getSize() > 0) {
				Node pNode = patientsList.getFront();
				while (pNode != null) {
					Patient p = (Patient) pNode.getElement();
					if (p.getCondition() != null && p.getCondition().getName().equalsIgnoreCase(c.getName())) {
						patientCount++;
					}
					pNode = pNode.getNext();
				}
			}

			String treatmentsStr = "";
			DoubleLinkedList tList = c.getRecommendedTreatments();
			if (tList != null && !tList.isEmpty()) {
				Node tNode = tList.getFront();
				while (tNode != null) {
					String t = (String) tNode.getElement();
					treatmentsStr += t;
					tNode = tNode.getNext();
					if (tNode != null)
						treatmentsStr += ", ";
				}
			}

			String medsStr = "";
			DoubleLinkedList mList = c.getRecommendedMedications();
			if (mList != null && !mList.isEmpty()) {
				Node mNode = mList.getFront();
				while (mNode != null) {
					String m = (String) mNode.getElement();
					medsStr += m;
					mNode = mNode.getNext();
					if (mNode != null)
						medsStr += ", ";
				}
			}

			sb.append("Condition: ").append(c.getName()).append("\n");
			sb.append("  Patients: ").append(patientCount).append("\n");
			sb.append("  Treatments: ").append(treatmentsStr).append("\n");
			sb.append("  Medications: ").append(medsStr).append("\n\n");

			cNode = cNode.getNext();
		}

		return sb.toString();
	}

	private String buildPatientTreatmentReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("===== PATIENT TREATMENT REPORT =====\n\n");

		DoubleLinkedList pList = patientManager.getAllPatients();
		if (pList == null || pList.getSize() == 0) {
			sb.append("No patients.\n");
			return sb.toString();
		}

		boolean swapped;
		do {
			swapped = false;
			Node current = pList.getFront();
			while (current != null && current.getNext() != null) {
				Patient a = (Patient) current.getElement();
				Patient b = (Patient) current.getNext().getElement();

				String nameA = (a.getName() == null) ? "" : a.getName();
				String nameB = (b.getName() == null) ? "" : b.getName();

				if (nameA.compareToIgnoreCase(nameB) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}
				current = current.getNext();
			}
		} while (swapped);

		Node pNode = pList.getFront();
		while (pNode != null) {
			Patient p = (Patient) pNode.getElement();
			String conditionName = (p.getCondition() != null) ? p.getCondition().getName() : "-";

			// Treatments string
			String treatmentsStr = "";
			DoubleLinkedList tList = p.getTreatments();
			if (tList != null && !tList.isEmpty()) {
				Node tNode = tList.getFront();
				while (tNode != null) {
					Treatment t = (Treatment) tNode.getElement();
					treatmentsStr += t.getType();
					tNode = tNode.getNext();
					if (tNode != null)
						treatmentsStr += ", ";
				}
			}

			String medsStr = "";
			DoubleLinkedList mList = p.getMedications();
			if (mList != null && !mList.isEmpty()) {
				Node mNode = mList.getFront();
				while (mNode != null) {
					Medication m = (Medication) mNode.getElement();
					medsStr += m.getName();
					mNode = mNode.getNext();
					if (mNode != null)
						medsStr += ", ";
				}
			}

			sb.append("Patient: ").append(p.getName()).append(" | Condition: ").append(conditionName).append("\n");
			sb.append("  Treatments: ").append(treatmentsStr).append("\n");
			sb.append("  Medications: ").append(medsStr).append("\n\n");

			pNode = pNode.getNext();
		}

		return sb.toString();
	}

	private String buildMedicationReport() {
		StringBuilder sb = new StringBuilder();
		sb.append("===== MEDICATION ADHERENCE REPORT =====\n\n");

		DoubleLinkedList pList = patientManager.getAllPatients();
		if (pList == null || pList.getSize() == 0) {
			sb.append("No patients.\n");
			return sb.toString();
		}

		Node pNode = pList.getFront();
		while (pNode != null) {
			Patient p = (Patient) pNode.getElement();

			DoubleLinkedList meds = p.getMedications();
			if (meds != null && !meds.isEmpty()) {
				Node mNode = meds.getFront();
				while (mNode != null) {
					Medication m = (Medication) mNode.getElement();

					String lastRefill = medicationManager.getLastRefill(p.getId(), m.getId());

					sb.append("Patient: ").append(p.getName()).append(" | Medication: ").append(m.getName())
							.append(" | Frequency: ").append(m.getFrequency()).append(" | Last Refill: ")
							.append(lastRefill).append("\n");

					mNode = mNode.getNext();
				}
			}

			pNode = pNode.getNext();
		}

		return sb.toString();
	}

	private void applyPatientSorting() {
		if (patientSortComboBox == null)
			return;

		String choice = patientSortComboBox.getValue();
		if (choice == null)
			return;

		if (choice.equals("Sort by Name (A-Z)")) {
			patientManager.sortPatientsByNameAscending();
		}

		if (choice.equals("Sort by Name (Z-A)")) {
			patientManager.sortPatientsByNameDescending();
		}

		loadPatientsIntoTable();
		updateCurrentPatientView();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
