package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MedicationManager {

	private PatientManager patientManager;
	private ConditionManager conditionManager;
	private DoubleLinkedList refills;

	public MedicationManager(PatientManager pm, ConditionManager cm) {
		this.patientManager = pm;
		this.conditionManager = cm;
		this.refills = new DoubleLinkedList();
	}

	public void loadFromFile(String fileName) {
		try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = br.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty())
					continue;

				String[] parts = line.split(",");
				if (parts.length < 5)
					continue;

				String id = parts[0].trim();
				String pid = parts[1].trim();
				String name = parts[2].trim();
				String dosage = parts[3].trim();
				String freq = parts[4].trim();

				int patientId;
				try {
					patientId = Integer.parseInt(pid);
				} catch (NumberFormatException e) {
					continue;
				}

				addMedication(patientId, id, name, dosage, freq);
			}
		} catch (IOException e) {
			System.out.println("Error reading medications file: " + e.getMessage());
		}
	}

	public boolean addMedication(int patientId, String id, String name, String dosage, String freq) {
		Patient p = patientManager.findById(patientId);
		if (p == null || p.getCondition() == null)
			return false;
		if (id == null || id.isEmpty() || name == null || name.isEmpty())
			return false;

		String cond = p.getCondition().getName();
		if (!conditionManager.isRecommendedMedication(cond, name))
			return false;

		// prevent duplicate IDs 
		Node current = p.getMedications().getFront();
		while (current != null) {
			Medication m = (Medication) current.getElement();
			if (m.getId().equalsIgnoreCase(id))
				return false;
			current = current.getNext();
		}

		Medication med = new Medication(id, name, dosage, freq);
		p.getMedications().addLast(med);
		return true;
	}

	public boolean updateMedication(int patientId, String id, String newName, String newDosage, String newFreq) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		Node current = p.getMedications().getFront();
		while (current != null) {
			Medication m = (Medication) current.getElement();
			if (m.getId().equalsIgnoreCase(id)) {
				if (newName != null && !newName.isEmpty()) {
					String cond = p.getCondition().getName();
					if (!conditionManager.isRecommendedMedication(cond, newName))
						return false;
					m.setName(newName);
				}
				if (newDosage != null && !newDosage.isEmpty())
					m.setDosage(newDosage);
				if (newFreq != null && !newFreq.isEmpty())
					m.setFrequency(newFreq);
				return true;
			}
			current = current.getNext();
		}
		return false;
	}

	public boolean deleteMedication(int patientId, String id) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		Node current = p.getMedications().getFront();
		int index = 0;
		while (current != null) {
			Medication m = (Medication) current.getElement();
			if (m.getId().equalsIgnoreCase(id)) {
				p.getMedications().remove(index);
				return true;
			}
			current = current.getNext();
			index++;
		}
		return false;
	}

	public void sortByName(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return;

		DoubleLinkedList list = p.getMedications();
		if (list.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node current = list.getFront();

			while (current != null && current.getNext() != null) {
				Medication a = (Medication) current.getElement();
				Medication b = (Medication) current.getNext().getElement();

				String nameA = a.getName();
				String nameB = b.getName();

				if (nameA == null)
					nameA = "";
				if (nameB == null)
					nameB = "";

				if (nameA.compareToIgnoreCase(nameB) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}

				current = current.getNext();
			}
		} while (swapped);
	}

	public void sortByFrequency(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return;

		DoubleLinkedList list = p.getMedications();
		if (list.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node current = list.getFront();

			while (current != null && current.getNext() != null) {
				Medication a = (Medication) current.getElement();
				Medication b = (Medication) current.getNext().getElement();

				String freqA = a.getFrequency();
				String freqB = b.getFrequency();

				if (freqA == null)
					freqA = "";
				if (freqB == null)
					freqB = "";

				if (freqA.compareToIgnoreCase(freqB) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}

				current = current.getNext();
			}
		} while (swapped);
	}

	private MedicationRefill findRefill(int patientId, String medicationId) {
		if (refills == null || refills.isEmpty())
			return null;

		Node current = refills.getFront();
		while (current != null) {
			MedicationRefill r = (MedicationRefill) current.getElement();
			if (r.getPatientId() == patientId && r.getMedicationId().equalsIgnoreCase(medicationId)) {
				return r;
			}
			current = current.getNext();
		}
		return null;
	}

	public void updateLastRefill(int patientId, String medicationId, String date) {
		if (date == null || date.trim().isEmpty())
			return;

		if (refills == null)
			refills = new DoubleLinkedList();

		MedicationRefill existing = findRefill(patientId, medicationId);
		if (existing != null) {

			existing.setLastRefillDate(date.trim());
		} else {

			MedicationRefill r = new MedicationRefill(patientId, medicationId, date.trim());
			refills.addLast(r);
		}
	}

	public String getLastRefill(int patientId, String medicationId) {
		MedicationRefill r = findRefill(patientId, medicationId);
		if (r == null)
			return "";
		return r.getLastRefillDate();
	}

}
