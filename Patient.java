package application;

public class Patient {
	private int id;
	private String name;
	private int age;
	private Condition condition;
	private DoubleLinkedList treatments;
	private DoubleLinkedList medications;
	private DoubleLinkedList symptoms;

	public Patient() {
	    this.treatments = new DoubleLinkedList();
	    this.medications = new DoubleLinkedList();
	    this.symptoms = new DoubleLinkedList();
	}

	public Patient(int id, String name, int age, Condition condition) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.condition = condition;
		this.treatments = new DoubleLinkedList();
		this.medications = new DoubleLinkedList();
		this.symptoms = new DoubleLinkedList();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public Condition getCondition() {
		return condition;
	}

	public void setCondition(Condition condition) {
		this.condition = condition;
	}

	public DoubleLinkedList getTreatments() {
		return treatments;
	}

	public void setTreatment(DoubleLinkedList treatments) {
		this.treatments = treatments;
	}

	public DoubleLinkedList getMedications() {
		return medications;
	}

	public void setMedications(DoubleLinkedList medications) {
		this.medications = medications;
	}

	public DoubleLinkedList getSymptoms() {
		return symptoms;
	}

	public void setSymptoms(DoubleLinkedList symptoms) {
		this.symptoms = symptoms;
	}

	@Override
	public String toString() {
		return "Patient [id=" + id + ", name=" + name + ", age=" + age + ", condition=" + condition + "]";
	}
	

}
