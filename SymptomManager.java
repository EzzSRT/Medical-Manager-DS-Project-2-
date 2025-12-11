package application;

public class SymptomManager {
	private PatientManager patientManager;

	public SymptomManager(PatientManager pm) {
		this.patientManager = pm;
	}

	public boolean addSymptom(int patientId, String description, String date) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		if (description == null || description.isEmpty())
			return false;

		if (date == null)
			date = "";

		Symptom s = new Symptom(description, date);
		p.getSymptoms().addLast(s);
		return true;
	}

	public boolean removeSymptomByIndex(int patientId, int index) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		DoubleLinkedList list = p.getSymptoms();
		if (index < 0 || index >= list.getSize())
			return false;

		return list.remove(index);
	}

	public boolean removeSymptom(int patientId, String description, String date) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return false;

		DoubleLinkedList list = p.getSymptoms();
		Node current = list.getFront();
		int index = 0;

		while (current != null) {
			Symptom s = (Symptom) current.getElement();

			String desc1 = s.getDescription();
			String date1 = s.getDate();

			if (desc1 == null)
				desc1 = "";
			if (date1 == null)
				date1 = "";
			if (description == null)
				description = "";
			if (date == null)
				date = "";

			if (desc1.equalsIgnoreCase(description) && date1.equalsIgnoreCase(date)) {
				return list.remove(index);
			}

			current = current.getNext();
			index++;
		}

		return false;
	}

	public DoubleLinkedList getSymptomHistory(int patientId) {
		Patient p = patientManager.findById(patientId);
		if (p == null)
			return new DoubleLinkedList();

		return p.getSymptoms();
	}

}
