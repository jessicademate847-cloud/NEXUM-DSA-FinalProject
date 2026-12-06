package NEXUM;

import java.util.ArrayList;
import java.util.List;

public class MyQueue<T> {
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public MyQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    public void enqueue(T data) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    public Passenger removeByTicket(String ticketNumber) {
        if (isEmpty() || ticketNumber == null) {
            return null;
        }

        Node<T> current = front;
        Node<T> previous = null;

        while (current != null) {
            if (current.data instanceof Passenger) {
                Passenger p = (Passenger) current.data;
                if (p.getTicketNumber().equalsIgnoreCase(ticketNumber.trim())) {
                    if (previous == null) {
                        front = current.next;
                    } else {
                        previous.next = current.next;
                    }

                    if (current == rear) {
                        rear = previous;
                    }

                    size--;
                    reindexQueue();
                    return p;
                }
            }
            previous = current;
            current = current.next;
        }

        return null;
    }

    private void reindexQueue() {
        Node<T> current = front;
        int index = 0;
        while (current != null) {
            if (current.data instanceof Passenger) {
                Passenger p = (Passenger) current.data;
                p.setJeepneyNumber((index / 22) + 1);
                p.setSeatNumber((index % 22) + 1);
            }
            current = current.next;
            index++;
        }
    }

    public List<T> getAllPassengers() {
        List<T> list = new ArrayList<>();
        Node<T> current = front;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
}
