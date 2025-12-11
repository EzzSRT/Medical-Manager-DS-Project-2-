package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ConditionManager {
	private DoubleLinkedList conditions;

	public ConditionManager() {
		this.conditions = new DoubleLinkedList();
	}

	public DoubleLinkedList getConditions() {
		return conditions;
	}

	public Condition findByName(String name) {
		if (name == null || name.isEmpty())
			return null;
		Node current = conditions.getFront();
		while (current != null) {
			Condition c = (Condition) current.getElement();
			if (c.getName().equalsIgnoreCase(name))
				return c;
			current = current.getNext();
		}
		return null;

	}

	public boolean addCondition(String name) {
		if (name == null || name.trim().isEmpty())
			return false;
		else if (findByName(name) != null)
			return false;
		else {
			Condition c = new Condition(name);
			conditions.addLast(c);
			return true;
		}
	}

	public boolean updateConditionName(String oldName, String newName) {
		if (oldName == null || newName == null || newName.trim().isEmpty())
			return false;
		if (findByName(newName.trim()) != null)
			return false;
		Condition c = findByName(oldName.trim());
		if (c == null)
			return false;
		c.setName(newName.trim());
		return true;
	}

	public boolean deleteCondition(String name) {
		if (name == null || name.trim().isEmpty())
			return false;
		Node current = conditions.getFront();
		int index = 0;

		while (current != null) {
			Condition c = (Condition) current.getElement();
			if (c.getName().equalsIgnoreCase(name)) {
				conditions.remove(index);
				return true;
			}
			current = current.getNext();
			index++;

		}
		return false;

	}

	public boolean addRecommendedTreatmentToCondition(String conditionName, String treatmentType) {
		if (conditionName == null || treatmentType == null || conditionName.trim().isEmpty()
				|| treatmentType.trim().isEmpty())
			return false;
		Condition c = findByName(conditionName.trim());
		if (c == null)
			return false;
		DoubleLinkedList list = c.getRecommendedTreatments();
		String t = treatmentType.trim();
		if (listContainsIgnoreCase(list, t))
			return false;
		list.addLast(t);
		return true;
	}

	public boolean removeRecommendedTreatmentFromCondition(String conditionName, String treatmentType) {
		if (conditionName == null || treatmentType == null || conditionName.trim().isEmpty()
				|| treatmentType.trim().isEmpty())
			return false;

		Condition c = findByName(conditionName.trim());
		if (c == null)
			return false;

		return removeStringIgnoreCase(c.getRecommendedTreatments(), treatmentType.trim());
	}

	public boolean addRecommendedMedicationToCondition(String conditionName, String medicationName) {
		if (conditionName == null || medicationName == null || conditionName.trim().isEmpty()
				|| medicationName.trim().isEmpty())
			return false;

		Condition c = findByName(conditionName.trim());
		if (c == null)
			return false;

		DoubleLinkedList list = c.getRecommendedMedications();
		String m = medicationName.trim();

		if (listContainsIgnoreCase(list, m))
			return false;
		list.addLast(m);
		return true;
	}

	public boolean removeRecommendedMedicationFromCondition(String conditionName, String medicationName) {
		if (conditionName == null || medicationName == null || conditionName.trim().isEmpty()
				|| medicationName.trim().isEmpty())
			return false;

		Condition c = findByName(conditionName.trim());
		if (c == null)
			return false;

		return removeStringIgnoreCase(c.getRecommendedMedications(), medicationName.trim());
	}

	public boolean isRecommendedTreatment(String conditionName, String treatmentType) {
		if (conditionName == null || conditionName.trim().isEmpty() || treatmentType == null
				|| treatmentType.trim().isEmpty()) {
			return false;
		}
		Condition c = findByName(conditionName);
		if (c == null) {
			return false;
		}

		DoubleLinkedList list = c.getRecommendedTreatments();
		if (list == null || list.isEmpty()) {
			return false;
		}
		Node current = list.getFront();
		while (current != null) {
			String t = (String) current.getElement();
			if (t != null && t.equalsIgnoreCase(treatmentType.trim())) {
				return true;
			}
			current = current.getNext();
		}

		return false;
	}

	public boolean isRecommendedMedication(String conditionName, String medicationName) {
		if (conditionName == null || conditionName.trim().isEmpty() || medicationName == null
				|| medicationName.trim().isEmpty()) {
			return false;
		}

		Condition c = findByName(conditionName);
		if (c == null) {
			return false;
		}

		DoubleLinkedList list = c.getRecommendedMedications();
		if (list == null || list.isEmpty()) {
			return false;
		}

		Node current = list.getFront();
		while (current != null) {
			String t = (String) current.getElement();
			if (t != null && t.equalsIgnoreCase(medicationName.trim())) {
				return true;
			}
			current = current.getNext();
		}

		return false;

	}

	public void loadFromFile(String fileName) {
		conditions = new DoubleLinkedList();
		try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = br.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty())
					continue;
				String[] parts = line.split("\\|");
				if (parts.length == 0)
					continue;
				String conditionName = parts[0].trim();
				if (conditionName.isEmpty())
					continue;
				// create condition
				Condition c = new Condition(conditionName);

				// treatments
				if (parts.length >= 2 && !parts[1].trim().isEmpty()) {
					String[] treatments = parts[1].split(",");
					for (String t : treatments) {
						t = t.trim();
						if (!t.isEmpty()) {
							c.getRecommendedTreatments().addLast(t);
						}
					}
				}
				// medications
				if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
					String[] meds = parts[2].split(",");
					for (String m : meds) {
						m = m.trim();
						if (!m.isEmpty()) {
							c.getRecommendedMedications().addLast(m);
						}
					}
				}

				conditions.addLast(c);
			}

		} catch (IOException e) {

			e.printStackTrace();
		}
	}

	// helper methods for the add/remove recommended treatments and medications

	private boolean listContainsIgnoreCase(DoubleLinkedList list, String value) {
		if (list == null || value == null)
			return false;
		Node cur = list.getFront();
		while (cur != null) {
			String s = (String) cur.getElement();
			if (s != null && s.equalsIgnoreCase(value)) {
				return true;
			}
			cur = cur.getNext();
		}
		return false;
	}

	private boolean removeStringIgnoreCase(DoubleLinkedList list, String value) {
		if (list == null || value == null)
			return false;
		Node cur = list.getFront();
		int index = 0;
		while (cur != null) {
			String s = (String) cur.getElement();
			if (s != null && s.equalsIgnoreCase(value)) {
				return list.remove(index);
			}
			cur = cur.getNext();
			index++;
		}
		return false;
	}

}
