package application;

public class Condition {
	private String name;
	private DoubleLinkedList recommendedTreatments;
	private DoubleLinkedList recommendedMedications;

	public Condition() {
		this.recommendedTreatments = new DoubleLinkedList();
		this.recommendedMedications = new DoubleLinkedList();
	}

	public Condition(String name) {
		this.name = name;
		this.recommendedTreatments = new DoubleLinkedList();
		this.recommendedMedications = new DoubleLinkedList();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public DoubleLinkedList getRecommendedTreatments() {
		return recommendedTreatments;
	}

	public void setRecommendedTreatments(DoubleLinkedList recommendedTreatments) {
		this.recommendedTreatments = recommendedTreatments;
	}

	public DoubleLinkedList getRecommendedMedications() {
		return recommendedMedications;
	}

	public void setRecommendedMedications(DoubleLinkedList recommendedMedications) {
		this.recommendedMedications = recommendedMedications;
	}

	@Override
	public String toString() {
		return name;
	}

}
