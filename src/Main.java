import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Тестирование MyArrayList
        List<String> arrayList = new MyArrayList<>();
        arrayList.add("A");
        arrayList.add("B");
        arrayList.add("C");

        System.out.println("ArrayList после добавления: " + arrayList);

        arrayList.remove(0);
        System.out.println("ArrayList после remove(0): " + arrayList);

        arrayList.add(1, "D");
        System.out.println("ArrayList после add(1, 'D'): " + arrayList);

        arrayList.remove("B");
        System.out.println("ArrayList после remove('B'): " + arrayList);

        // Тестирование MyLinkedList
        List<String> linkedList = new MyLinkedList<>();
        linkedList.add("X");
        linkedList.add("Y");
        linkedList.add("Z");

        System.out.println("\nLinkedList после добавления: " + linkedList);

        linkedList.remove(1);
        System.out.println("LinkedList после remove(1): " + linkedList);

        linkedList.add(1, "W");
        System.out.println("LinkedList после add(1, 'W'): " + linkedList);

        linkedList.remove("X");
        System.out.println("LinkedList после remove('X'): " + linkedList);

        // Тест итератора
        System.out.println("\nИтерация по LinkedList:");
        for (String s : linkedList) {
            System.out.println(s);
        }

        // Проверка размера
        System.out.println("\nРазмер ArrayList: " + arrayList.size());
        System.out.println("Размер LinkedList: " + linkedList.size());

        // Проверка contains и get
        System.out.println("\nArrayList содержит 'D': " + arrayList.contains("D"));
        System.out.println("LinkedList содержит 'W': " + linkedList.contains("W"));

        System.out.println("Элемент по индексу 0 в ArrayList: " + arrayList.get(0));
        System.out.println("Элемент по индексу 0 в LinkedList: " + linkedList.get(0));
    }
}