import java.util.AbstractSequentialList;
import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> extends AbstractSequentialList<E> {

    // Основные поля класса
    private int size = 0; // Текущее количество элементов в списке
    private Node<E> first; // Ссылка на первый узел списка
    private Node<E> last; // Ссылка на последний узел списка

    // Внутренний класс для представления узла двусвязного списка
    private static class Node<E> {
        E item; // Данные, хранящиеся в узле
        Node<E> next; // Ссылка на следующий узел
        Node<E> prev; // Ссылка на предыдущий узел

        // Конструктор узла
        Node(Node<E> prev, E element, Node<E> next) {
            this.item = element;
            this.prev = prev;
            this.next = next;
        }
    }

    // Конструктор 1: создает пустой список
    public MyLinkedList() {
    }

    // Конструктор 2: создает список, содержащий элементы указанной коллекции
    public MyLinkedList(Collection<? extends E> c) {
        this(); // Вызываем пустой конструктор
        addAll(c);
    }

    // Возвращает количество элементов в списке
    @Override
    public int size() {
        return size;
    }

    // Добавляет элемент в конец списка
    @Override
    public boolean add(E element) {
        linkLast(element); // Связываем элемент как последний
        return true;
    }

    // Вставляет элемент в указанную позицию
    @Override
    public void add(int index, E element) {
        checkPositionIndex(index); // Проверяем допустимость индекса

        if (index == size) {
            // Если индекс равен размеру, добавляем в конец
            linkLast(element);
        } else {
            // Иначе вставляем перед существующим узлом
            linkBefore(element, node(index));
        }
    }

    // Добавляет все элементы коллекции в конец списка
    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size, c); // Вызываем версию с индексом (в конец)
    }

    // Добавляет все элементы коллекции, начиная с указанной позиции
    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        checkPositionIndex(index); // Проверяем допустимость индекса

        Object[] a = c.toArray();
        int numNew = a.length; // Количество добавляемых элементов
        if (numNew == 0) {
            return false; // Если коллекция пуста, ничего не делаем
        }

        // Определяем узлы-соседи для вставки
        Node<E> pred, succ; // pred - узел перед вставкой, succ - узел после вставки
        if (index == size) {
            // Если вставляем в конец
            succ = null; // После вставки ничего нет
            pred = last; // Предшественник - последний элемент
        } else {
            // Если вставляем в середину
            succ = node(index); // Узел, который будет после вставки
            pred = succ.prev; // Узел, который будет перед вставкой
        }

        // Добавляем все элементы коллекции
        for (Object o : a) {
            @SuppressWarnings("unchecked") E e = (E) o; // Безопасное приведение типа
            Node<E> newNode = new Node<>(pred, e, null); // Создаем новый узел

            if (pred == null) {
                // Если pred null, значит вставляем в начало
                first = newNode;
            } else {
                // Иначе связываем pred с новым узлом
                pred.next = newNode;
            }
            pred = newNode; // Перемещаем pred на новый узел
        }

        // Связываем последний добавленный узел с succ
        if (succ == null) {
            // Если вставляли в конец, обновляем last
            last = pred;
        } else {
            // Иначе связываем с succ
            pred.next = succ;
            succ.prev = pred;
        }

        size += numNew;
        modCount++;
        return true;
    }

    // Возвращает элемент по указанному индексу
    @Override
    public E get(int index) {
        checkElementIndex(index); // Проверяем корректность индекса
        return node(index).item; // Находим узел и возвращаем его элемент
    }

    // Заменяет элемент в указанной позиции и возвращает старый элемент
    @Override
    public E set(int index, E element) {
        checkElementIndex(index); // Проверяем корректность индекса
        Node<E> x = node(index); // Находим узел
        E oldVal = x.item; // Сохраняем старое значение
        x.item = element; // Устанавливаем новое значение
        return oldVal; // Возвращаем старое значение
    }

    // Удаляет элемент по указанному индексу и возвращает его
    @Override
    public E remove(int index) {
        checkElementIndex(index); // Проверяем корректность индекса
        return unlink(node(index)); // Находим узел и отвязываем его
    }

    // Удаляет первое вхождение указанного элемента
    @Override
    public boolean remove(Object o) {
        if (o == null) {
            // Поиск null элемента
            for (Node<E> x = first; x != null; x = x.next) {
                if (x.item == null) {
                    unlink(x); // Отвязываем узел
                    return true;
                }
            }
        } else {
            // Поиск не-null элемента с помощью equals()
            for (Node<E> x = first; x != null; x = x.next) {
                if (o.equals(x.item)) {
                    unlink(x); // Отвязываем узел
                    return true;
                }
            }
        }
        return false; // Элемент не найден
    }

    // Возвращает индекс первого вхождения указанного элемента
    @Override
    public int indexOf(Object o) {
        int index = 0; // Текущий индекс
        if (o == null) {
            // Поиск null элемента
            for (Node<E> x = first; x != null; x = x.next) {
                if (x.item == null) {
                    return index; // Нашли null
                }
                index++; // Увеличиваем индекс
            }
        } else {
            // Поиск не-null элемента с помощью equals()
            for (Node<E> x = first; x != null; x = x.next) {
                if (o.equals(x.item)) {
                    return index; // Нашли элемент
                }
                index++; // Увеличиваем индекс
            }
        }
        return -1; // Элемент не найден
    }

    // Проверяет, содержит ли список указанный элемент
    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1; // Используем indexOf()
    }

    // Удаляет все элементы из списка
    @Override
    public void clear() {
        // Проходим по всем узлам и обнуляем ссылки для помощи сборщику мусора
        for (Node<E> x = first; x != null; ) {
            Node<E> next = x.next; // Сохраняем ссылку на следующий узел
            x.item = null; // Обнуляем данные
            x.next = null; // Обнуляем ссылку на следующий узел
            x.prev = null; // Обнуляем ссылку на предыдущий узел
            x = next; // Переходим к следующему узлу
        }
        first = last = null; // Обнуляем ссылки на первый и последний узлы
        size = 0; // Сбрасываем размер
        modCount++;
    }

    // Возвращает итератор списка для указанной позиции
    @Override
    public ListIterator<E> listIterator(int index) {
        checkPositionIndex(index); // Проверяем допустимость индекса
        return new ListItr(index); // Создаем новый итератор
    }

    // Возвращает итератор для обхода списка с начала
    @Override
    public Iterator<E> iterator() {
        return listIterator(0); // Создаем итератор, начинающий с первого элемента
    }

    // Добавляет элемент в начало списка
    public void addFirst(E e) {
        linkFirst(e); // Связываем элемент как первый
    }

    // Добавляет элемент в конец списка (дублирует add())
    public void addLast(E e) {
        linkLast(e); // Связываем элемент как последний
    }

    // Возвращает первый элемент списка
    public E getFirst() {
        final Node<E> f = first; // Сохраняем ссылку на первый узел
        if (f == null) {
            throw new NoSuchElementException(); // Список пуст
        }
        return f.item; // Возвращаем данные первого узла
    }

    // Возвращает последний элемент списка
    public E getLast() {
        final Node<E> l = last; // Сохраняем ссылку на последний узел
        if (l == null) {
            throw new NoSuchElementException(); // Список пуст
        }
        return l.item; // Возвращаем данные последнего узла
    }

    // Удаляет и возвращает первый элемент списка
    public E removeFirst() {
        final Node<E> f = first; // Сохраняем ссылку на первый узел
        if (f == null) {
            throw new NoSuchElementException(); // Список пуст
        }
        return unlinkFirst(f); // Отвязываем первый узел
    }

    // Удаляет и возвращает последний элемент списка
    public E removeLast() {
        final Node<E> l = last; // Сохраняем ссылку на последний узел
        if (l == null) {
            throw new NoSuchElementException(); // Список пуст
        }
        return unlinkLast(l); // Отвязываем последний узел
    }

    // Внутренний метод: связывает элемент как первый в списке
    private void linkFirst(E e) {
        final Node<E> f = first; // Текущий первый узел
        final Node<E> newNode = new Node<>(null, e, f); // Создаем новый узел
        first = newNode; // Новый узел становится первым

        if (f == null) {
            // Если список был пуст
            last = newNode; // Новый узел также является последним
        } else {
            // Если список не был пуст
            f.prev = newNode; // Старый первый узел теперь ссылается на новый
        }
        size++;
        modCount++; // Увеличиваем счетчик модификаций
    }

    // Внутренний метод: связывает элемент как последний в списке
    private void linkLast(E e) {
        final Node<E> l = last; // Текущий последний узел
        final Node<E> newNode = new Node<>(l, e, null); // Создаем новый узел
        last = newNode; // Новый узел становится последним

        if (l == null) {
            // Если список был пуст
            first = newNode; // Новый узел также является первым
        } else {
            // Если список не был пуст
            l.next = newNode; // Старый последний узел теперь ссылается на новый
        }
        size++; // Увеличиваем размер
        modCount++; // Увеличиваем счетчик модификаций
    }

    // Внутренний метод: вставляет элемент перед указанным узлом
    private void linkBefore(E e, Node<E> succ) {
        final Node<E> pred = succ.prev; // Узел перед succ
        final Node<E> newNode = new Node<>(pred, e, succ); // Создаем новый узел
        succ.prev = newNode; // succ теперь ссылается назад на новый узел

        if (pred == null) {
            // Если вставляем в начало
            first = newNode; // Новый узел становится первым
        } else {
            // Если вставляем в середину
            pred.next = newNode; // pred теперь ссылается вперед на новый узел
        }
        size++; // Увеличиваем размер
        modCount++; // Увеличиваем счетчик модификаций
    }

    // Внутренний метод: отвязывает узел от списка и возвращает его элемент
    private E unlink(Node<E> x) {
        final E element = x.item; // Сохраняем данные узла
        final Node<E> next = x.next; // Следующий узел
        final Node<E> prev = x.prev; // Предыдущий узел

        // Обновляем ссылки предыдущего узла
        if (prev == null) {
            // Если удаляем первый узел
            first = next; // Первым становится следующий узел
        } else {
            prev.next = next; // Иначе связываем предыдущий узел со следующим
            x.prev = null; // Обнуляем ссылку на предыдущий узел
        }

        // Обновляем ссылки следующего узла
        if (next == null) {
            // Если удаляем последний узел
            last = prev; // Последним становится предыдущий узел
        } else {
            next.prev = prev; // Иначе связываем следующий узел с предыдущим
            x.next = null; // Обнуляем ссылку на следующий узел
        }

        x.item = null; // Обнуляем данные узла для помощи сборщику мусора
        size--; // Уменьшаем размер
        modCount++; // Увеличиваем счетчик модификаций
        return element; // Возвращаем данные удаленного узла
    }

    // Внутренний метод: отвязывает первый узел от списка
    private E unlinkFirst(Node<E> f) {
        final E element = f.item; // Сохраняем данные узла
        final Node<E> next = f.next; // Следующий узел

        f.item = null; // Обнуляем данные
        f.next = null; // Обнуляем ссылку на следующий узел
        first = next; // Первым становится следующий узел

        if (next == null) {
            // Если список стал пустым
            last = null; // Обнуляем last
        } else {
            next.prev = null; // Новый первый узел не имеет предыдущего
        }
        size--; // Уменьшаем размер
        modCount++; // Увеличиваем счетчик модификаций
        return element; // Возвращаем данные удаленного узла
    }

    // Внутренний метод: отвязывает последний узел от списка
    private E unlinkLast(Node<E> l) {
        final E element = l.item; // Сохраняем данные узла
        final Node<E> prev = l.prev; // Предыдущий узел

        l.item = null; // Обнуляем данные
        l.prev = null; // Обнуляем ссылку на предыдущий узел
        last = prev; // Последним становится предыдущий узел

        if (prev == null) {
            // Если список стал пустым
            first = null; // Обнуляем first
        } else {
            prev.next = null; // Новый последний узел не имеет следующего
        }
        size--; // Уменьшаем размер
        modCount++; // Увеличиваем счетчик модификаций
        return element; // Возвращаем данные удаленного узла
    }

    // Внутренний метод: возвращает узел по указанному индексу (оптимизированный поиск)
    private Node<E> node(int index) {
        if (index < (size >> 1)) {
            // Если индекс в первой половине списка, ищем с начала
            Node<E> x = first; // Начинаем с первого узла
            for (int i = 0; i < index; i++) {
                x = x.next; // Переходим к следующему узлу
            }
            return x; // Возвращаем найденный узел
        } else {
            // Если индекс во второй половине списка, ищем с конца
            Node<E> x = last; // Начинаем с последнего узла
            for (int i = size - 1; i > index; i--) {
                x = x.prev; // Переходим к предыдущему узлу
            }
            return x; // Возвращаем найденный узел
        }
    }

    // Проверяет, что индекс соответствует существующему элементу
    private void checkElementIndex(int index) {
        if (!isElementIndex(index)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    // Проверяет, что индекс допустим для операций вставки
    private void checkPositionIndex(int index) {
        if (!isPositionIndex(index)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    // Проверяет, что индекс в диапазоне [0, size-1]
    private boolean isElementIndex(int index) {
        return index >= 0 && index < size;
    }

    // Проверяет, что индекс в диапазоне [0, size] (включительно для вставки)
    private boolean isPositionIndex(int index) {
        return index >= 0 && index <= size;
    }

    // Внутренний класс итератора списка
    private class ListItr implements ListIterator<E> {
        private Node<E> lastReturned; // Последний возвращенный итератором узел
        private Node<E> next; // Следующий узел для возврата
        private int nextIndex; // Индекс следующего узла
        private int expectedModCount = modCount; // Ожидаемое значение счетчика модификаций

        // Конструктор итератора для указанной позиции
        ListItr(int index) {
            next = (index == size) ? null : node(index); // Устанавливаем следующий узел
            nextIndex = index; // Устанавливаем индекс
        }

        // Проверяет, есть ли следующий элемент
        @Override
        public boolean hasNext() {
            return nextIndex < size; // Сравниваем с размером списка
        }

        // Возвращает следующий элемент
        @Override
        public E next() {
            checkForComodification(); // Проверяем на одновременную модификацию
            if (!hasNext()) {
                throw new NoSuchElementException(); // Нет следующего элемента
            }

            lastReturned = next; // Запоминаем возвращаемый узел
            next = next.next; // Переходим к следующему узлу
            nextIndex++; // Увеличиваем индекс
            return lastReturned.item; // Возвращаем данные узла
        }

        // Проверяет, есть ли предыдущий элемент
        @Override
        public boolean hasPrevious() {
            return nextIndex > 0; // Индекс больше 0
        }

        // Возвращает предыдущий элемент
        @Override
        public E previous() {
            checkForComodification(); // Проверяем на одновременную модификацию
            if (!hasPrevious()) {
                throw new NoSuchElementException(); // Нет предыдущего элемента
            }

            // Определяем узел для возврата
            next = (next == null) ? last : next.prev;
            lastReturned = next; // Запоминаем возвращаемый узел
            nextIndex--; // Уменьшаем индекс
            return lastReturned.item; // Возвращаем данные узла
        }

        // Возвращает индекс следующего элемента
        @Override
        public int nextIndex() {
            return nextIndex;
        }

        // Возвращает индекс предыдущего элемента
        @Override
        public int previousIndex() {
            return nextIndex - 1;
        }

        // Удаляет последний возвращенный элемент
        @Override
        public void remove() {
            checkForComodification(); // Проверяем на одновременную модификацию
            if (lastReturned == null) {
                throw new IllegalStateException(); // Не был вызван next() или previous()
            }

            Node<E> lastNext = lastReturned.next; // Сохраняем следующий узел
            unlink(lastReturned); // Удаляем узел

            // Корректируем next, если он указывал на удаленный узел
            if (next == lastReturned) {
                next = lastNext;
            } else {
                nextIndex--; // Уменьшаем индекс
            }
            lastReturned = null; // Сбрасываем lastReturned
            expectedModCount++; // Увеличиваем ожидаемый счетчик модификаций
        }

        // Заменяет последний возвращенный элемент
        @Override
        public void set(E e) {
            if (lastReturned == null) {
                throw new IllegalStateException(); // Не был вызван next() или previous()
            }
            checkForComodification(); // Проверяем на одновременную модификацию
            lastReturned.item = e; // Заменяем данные узла
        }

        // Добавляет элемент перед следующим возвращаемым элементом
        @Override
        public void add(E e) {
            checkForComodification(); // Проверяем на одновременную модификацию
            lastReturned = null; // Сбрасываем lastReturned
            if (next == null) {
                // Если next null, добавляем в конец
                linkLast(e);
            } else {
                // Иначе добавляем перед next
                linkBefore(e, next);
            }
            nextIndex++; // Увеличиваем индекс
            expectedModCount++; // Увеличиваем ожидаемый счетчик модификаций
        }

        // Проверяет, не была ли коллекция изменена извне
        final void checkForComodification() {
            if (modCount != expectedModCount) {
                throw new java.util.ConcurrentModificationException();
            }
        }
    }
}