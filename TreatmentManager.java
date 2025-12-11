package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TreatmentManager {
	private PatientManager patientManager;
	private ConditionManager conditionManager;

	public TreatmentManager(PatientManager pm, ConditionManager cm) {
		this.patientManager = pm;
		this.conditionManager = cm;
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
				String type = parts[2].trim();
				String start = parts[3].trim();
				String end = parts[4].trim();

				int patientId;
				try {
					patientId = Integer.parseInt(pid);
				} catch (NumberFormatException e) {
					continue;
				}

				addTreatment(patientId, id, type, start, end);

			}

		} catch (IOException e) {
			System.out.println("Error reading treatments file: " + e.getMessage());
		}

	}

	public boolean addTreatment(int patientId, String id, String type, String start, String end) {
		Patient p = patientManager.findById(patientId);
		if (p == null || p.getCondition() == null)
			return false;
		if (id == null || id.isEmpty() || type == null || type.isEmpty())
			return false;

		String conditionName = p.getCondition().getName();
		if (!conditionManager.isRecommendedTreatment(conditionName, type))
			return false;

		Node current = p.getTreatments().getFront();
		while (current != null) {
			Treatment t = (Treatment) current.getElement();
			if (t.getId().equalsIgnoreCase(id))
				return false;
			current = current.getNext();
		}

		Treatment newT = new Treatment(id, type, start, end);
		p.getTreatments().addLast(newT);
		return true;
	}

	public boolean updateTreatment(int patientId, String id, String newType, String newStart, String newEnd) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		Node current = p.getTreatments().getFront();
		while (current != null) {
			Treatment t = (Treatment) current.getElement();
			if (t.getId().equalsIgnoreCase(id)) {
				if (newType != null && !newType.isEmpty()) {
					String conditionName = p.getCondition().getName();
					if (!conditionManager.isRecommendedTreatment(conditionName, newType))
						return false;
					t.setType(newType);
				}
				if (newStart != null && !newStart.isEmpty())
					t.setStartDate(newStart);
				if (newEnd != null && !newEnd.isEmpty())
					t.setEndDate(newEnd);
				return true;
			}
			current = current.getNext();
		}
		return false;
	}

	public boolean deleteTreatment(int patientId, String id) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		Node current = p.getTreatments().getFront();
		int index = 0;

		while (current != null) {
			Treatment t = (Treatment) current.getElement();
			if (t.getId().equalsIgnoreCase(id)) {
				p.getTreatments().remove(index);
				return true;
			}
			current = current.getNext();
			index++;
		}
		return false;
	}

	public void sortById(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return;

		DoubleLinkedList list = p.getTreatments();
		if (list.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node current = list.getFront();
			while (current != null && current.getNext() != null) {
				Treatment a = (Treatment) current.getElement();
				Treatment b = (Treatment) current.getNext().getElement();

				if (a.getId().compareToIgnoreCase(b.getId()) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}
				current = current.getNext();
			}
		} while (swapped);
	}

	public void sortByType(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return;

		DoubleLinkedList list = p.getTreatments();
		if (list.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node current = list.getFront();
			while (current != null && current.getNext() != null) {
				Treatment a = (Treatment) current.getElement();
				Treatment b = (Treatment) current.getNext().getElement();

				if (a.getType().compareToIgnoreCase(b.getType()) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}
				current = current.getNext();
			}
		} while (swapped);
	}

	public void sortByStartDate(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return;

		DoubleLinkedList list = p.getTreatments();
		if (list.getSize() < 2)
			return;

		boolean swapped;
		do {
			swapped = false;
			Node current = list.getFront();
			while (current != null && current.getNext() != null) {
				Treatment a = (Treatment) current.getElement();
				Treatment b = (Treatment) current.getNext().getElement();

				if (a.getStartDate().compareToIgnoreCase(b.getStartDate()) > 0) {
					Object temp = a;
					current.setElement(b);
					current.getNext().setElement(temp);
					swapped = true;
				}
				current = current.getNext();
			}
		} while (swapped);
	}

}
