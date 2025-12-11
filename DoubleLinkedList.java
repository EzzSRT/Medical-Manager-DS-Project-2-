package application;

public class DoubleLinkedList {
	private Node Front, Back;
	private int Size;

	public DoubleLinkedList() {
		Front = null;
		Back = null;
		Size = 0;
	}

	public void addFirst(Object element) {
		Node newNode = new Node(element);
		if (Size == 0)
			Front = Back = newNode;
		else {
			newNode.setNext(Front);
			Front.setPrev(newNode);
			Front = newNode;

		}
		Size++;
	}

	public Object getFirst() {
		if (Size == 0)
			return null;
		else
			return Front.getElement();
	}

	public void addLast(Object element) {
		Node newNode = new Node(element);
		if (Size == 0)
			Front = Back = newNode;
		else {
			Back.setNext(newNode);
			newNode.setPrev(Back);
			Back = newNode;
		}
		Size++;
	}

	public boolean isEmpty() {
		return Size == 0;
	}

	public Node getFront() {
		return Front;
	}

	public Node getBack() {
		return Back;
	}

	public Object getLast() {
		if (Size == 0)
			return null;
		else
			return Back.getElement();
	}

	public int getSize() {
		return Size;
	}

	public Object get(int index) {
		if (Size == 0)
			return null;
		else if (index == 0)
			return getFirst();
		else if (index == Size - 1)
			return getLast();
		else if (index > 0 && index < Size - 1) {
			Node current = Front;
			for (int i = 0; i < index; i++)
				current = current.getNext();
			return current.getElement();

		} else
			return null;

	}

	public void add(int index, Object element) {
		if (index == 0)
			addFirst(element);
		else if (index >= getSize())
			addLast(element);
		else {
			Node newNode = new Node(element);
			Node current = Front;
			for (int i = 0; i < index - 1; i++)
				current = current.getNext();
			newNode.setNext(current.getNext());
			current.getNext().setPrev(newNode);
			current.setNext(newNode);
			newNode.setPrev(current);
			Size++;

		}

	}

	public boolean removeFirst() {
		if (Size == 0)
			return false;
		else if (Size == 1)
			Front = Back = null;
		else {
			Front = Front.getNext();
			Front.setPrev(null);
		}

		Size--;
		return true;

	}

	public boolean removeLast() {
		if (Size == 0)
			return false;
		else if (Size == 1)
			Front = Back = null;
		else {
			Back = Back.getPrev();
			Back.setNext(null);

		}

		Size--;
		return true;
	}

	public boolean remove(int index) {
		if (Size == 0)
			return false;
		else if (index == 0)
			removeFirst();
		else if (index == Size - 1)
			removeLast();
		else if (index > 0 && index < Size - 1) {
			Node current = Front;
			for (int i = 0; i < index; i++) {
				current = current.getNext();
			}

			Node prev = current.getPrev();
			Node next = current.getNext();
			prev.setNext(next);
			next.setPrev(prev);
			Size--;

		}

		return true;
	}

	public void clear() {
		Front = Back = null;
		Size = 0;
	}

	public void print() {
		System.out.println();
		print(Front);
		System.out.println("null");
	}

	private void print(Node current) {
		if (current != null) {
			System.out.print(current.getElement() + " <-> ");
			print(current.getNext());
		}
	}

}
