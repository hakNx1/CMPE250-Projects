public class Queue {

    private static class Node {
        String value;
        Node next;

        Node(String value){
            this.value = value;
        }
    }

    private Node head; // front
    private Node tail; // back
    private int size = 0;

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void push(String value) {
        Node node = new Node(value);
        if(tail != null){
            tail.next = node;
        }
        else{
            head = node;
        }
        tail = node;
        size++;
    }

    public String pop() {
        if(size == 0) return null;
        String value = head.value;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return value;
    }

    public String peek() {
        if(size == 0) return null;
        return head.value;
    }
}
