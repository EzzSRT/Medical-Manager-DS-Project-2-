package application;

public class MedicationRefill {
	private int patientId;
	private String medicationId;
	private String lastRefillDate;

	public MedicationRefill(int patientId, String medicationId, String lastRefillDate) {
		this.patientId = patientId;
		this.medicationId = medicationId;
		this.lastRefillDate = lastRefillDate;
	}

	public int getPatientId() {
		return patientId;
	}

	public String getMedicationId() {
		return medicationId;
	}

	public String getLastRefillDate() {
		return lastRefillDate;
	}

	public void setLastRefillDate(String lastRefillDate) {
		this.lastRefillDate = lastRefillDate;
	}
}
