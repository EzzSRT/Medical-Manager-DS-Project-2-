package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class PatientManager {
	private DoubleLinkedList patients;
	private Node currentPatient;
	private ConditionManager conditionManager;

	public PatientManager(ConditionManager conditionManager) {
		this.conditionManager = conditionManager;
		this.patients = new DoubleLinkedList();
		this.currentPatient = null;
	}

	public void loadFromFile(String fileName) {
		patients = new DoubleLinkedList();
		currentPatient = null;

		try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = br.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty()) {
					continue;
				}

				String[] parts = line.split(",");
				if (parts.length < 4) {
					continue;
				}
				String idS = parts[0].trim();
				String name = parts[1].trim();
				String ageS = parts[2].trim();
				String conditionName = parts[3].trim();

				if (idS.isEmpty() || name.isEmpty() || ageS.isEmpty() || conditionName.isEmpty()) {
					continue;
				}

				int id;
				int age;
				try {
					id = Integer.parseInt(idS);
					age = Integer.parseInt(ageS);
				} catch (NumberFormatException e) {
					continue;
				}
				Condition condition = conditionManager.findByName(conditionName);
				if (condition == null) {
					continue;
				}

				Patient p = new Patient(id, name, age, condition);
				patients.addLast(p);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		if (!patients.isEmpty()) {
			currentPatient = patients.getFront();
		}

	}

	public Patient findById(int id) {
		if (patients == null || patients.isEmpty()) {
			return null;
		}

		Node current = patients.getFront();
		while (current != null) {
			Patient p = (Patient) current.getElement();
			if (p.getId() == id) {
				return p;
			}
			current = current.getNext();
		}

		return null;
	}

	public boolean addPatient(int id, String name, int age, String conditionName) {

		if (id <= 0 || age <= 0 || name == null || name.trim().isEmpty() || conditionName == null
				|| conditionName.trim().isEmpty()) {
			return false;
		}

		if (findById(id) != null) {
			return false;
		}

		Condition condition = conditionManager.findByName(conditionName.trim());
		if (condition == null) {
			return false;
		}

		Patient p = new Patient(id, name.trim(), age, condition);

		patients.addLast(p);

		if (currentPatient == null && !patients.isEmpty()) {
			currentPatient = patients.getFront();
		}

		return true;
	}

	public boolean updatePatient(int id, String newName, int newAge, String newConditionName) {

		Patient p = findById(id);
		if (p == null) {
			return false;
		}

		if (newName != null && !newName.trim().isEmpty()) {
			p.setName(newName.trim());
		}

		if (newAge > 0) {
			p.setAge(newAge);
		}

		if (newConditionName != null && !newConditionName.trim().isEmpty()) {
			Condition newCondition = conditionManager.findByName(newConditionName.trim());
			if (newCondition == null) {
				return false;
			}
			p.setCondition(newCondition);
		}

		return true;
	}

	public boolean deletePatient(int id) {
		if (patients == null || patients.isEmpty()) {
			return false;
		}

		Node current = patients.getFront();
		int index = 0;

		while (current != null) {
			Patient p = (Patient) current.getElement();
			if (p.getId() == id) {

				p.getTreatments().clear();
				p.getMedications().clear();
				p.getSymptoms().clear();

				if (currentPatient == current) {
					if (current.getNext() != null) {
						currentPatient = current.getNext();
					} else if (current.getPrev() != null) {
						currentPatient = current.getPrev();
					} else {
						currentPatient = null;
					}
				}

				patients.remove(index);

				return true;
			}

			current = current.getNext();
			index++;
		}

		return false;
	}

	public DoubleLinkedList getPatientsByCondition(String conditionName) {
		DoubleLinkedList result = new DoubleLinkedList();
		if (conditionName == null || conditionName.trim().isEmpty() || patients == null || patients.isEmpty())
			return result;

		Node cur = patients.getFront();
		while (cur != null) {
			Patient p = (Patient) cur.getElement();
			if (p.getCondition() != null && p.getCondition().getName().equalsIgnoreCase(conditionName.trim())) {
				result.addLast(p);
			}
			cur = cur.getNext();
		}
		return result;
	}

	public boolean assignTreatmentToPatient(int patientId, String treatmentId, String type, String start, String end) {
		Patient p = findById(patientId);
		if (p == null || p.getCondition() == null)
			return false;
		String cond = p.getCondition().getName();
		if (!conditionManager.isRecommendedTreatment(cond, type))
			return false;
		Treatment t = new Treatment(treatmentId, type, start, end);
		p.getTreatments().addLast(t);
		return true;
	}

	public boolean assignMedicationToPatient(int patientId, String medId, String name, String dosage,
			String frequency) {
		Patient p = findById(patientId);
		if (p == null || p.getCondition() == null)
			return false;

		String cond = p.getCondition().getName();
		if (!conditionManager.isRecommendedMedication(cond, name))
			return false;

		Medication m = new Medication(medId, name, dosage, frequency);
		p.getMedications().addLast(m);
		return true;
	}

	public void sortPatientsByNameAscending() {
		if (patients == null)
			return;
		if (patients.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node cur = patients.getFront();

			while (cur != null && cur.getNext() != null) {
				Patient a = (Patient) cur.getElement();
				Patient b = (Patient) cur.getNext().getElement();

				String nameA = a.getName();
				String nameB = b.getName();

				if (nameA == null)
					nameA = "";
				if (nameB == null)
					nameB = "";

				if (nameA.compareToIgnoreCase(nameB) > 0) {
					Object temp = a;
					cur.setElement(b);
					cur.getNext().setElement(temp);
					swapped = true;
				}

				cur = cur.getNext();
			}
		} while (swapped);
	}

	public void sortPatientsByNameDescending() {
		if (patients == null)
			return;
		if (patients.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node cur = patients.getFront();

			while (cur != null && cur.getNext() != null) {
				Patient a = (Patient) cur.getElement();
				Patient b = (Patient) cur.getNext().getElement();

				String nameA = a.getName();
				String nameB = b.getName();

				if (nameA == null)
					nameA = "";
				if (nameB == null)
					nameB = "";

				if (nameA.compareToIgnoreCase(nameB) < 0) {
					Object temp = a;
					cur.setElement(b);
					cur.getNext().setElement(temp);
					swapped = true;
				}

				cur = cur.getNext();
			}
		} while (swapped);
	}

	public DoubleLinkedList getAllPatients() {
		return patients;
	}

	public Patient getCurrentPatient() {
		if (currentPatient == null)
			return null;
		return (Patient) currentPatient.getElement();
	}

	public void setFirstPatient() {
		if (patients != null && !patients.isEmpty()) {
			currentPatient = patients.getFront();
		} else {
			currentPatient = null;
		}
	}

	public Patient nextPatient() {
		if (currentPatient != null && currentPatient.getNext() != null) {
			currentPatient = currentPatient.getNext();
		}
		return getCurrentPatient();
	}

	public Patient previousPatient() {
		if (currentPatient != null && currentPatient.getPrev() != null) {
			currentPatient = currentPatient.getPrev();
		}
		return getCurrentPatient();
	}

}
