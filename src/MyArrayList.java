import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

public class MyArrayList<E> extends AbstractList<E> {

    // Константы
    private static final int DEFAULT_CAPACITY = 10; // Начальная емкость по умолчанию
    private static final Object[] EMPTY_ELEMENTDATA = {}; // Пустой массив для пустых списков

    // Поля класса
    private Object[] elements; // Внутренний массив для хранения элементов
    private int size = 0; // Текущее количество элементов в списке

    // Конструктор 1: создает список с емкостью по умолчанию
    public MyArrayList() {
        this.elements = new Object[DEFAULT_CAPACITY];
    }

    // Конструктор 2: создает список с заданной начальной емкостью
    public MyArrayList(int initialCapacity) {
        if (initialCapacity > 0) {
            this.elements = new Object[initialCapacity];
        } else if (initialCapacity == 0) {
            this.elements = EMPTY_ELEMENTDATA; // Используем общий пустой массив
        } else {
            throw new IllegalArgumentException("Illegal Capacity: " + initialCapacity);
        }
    }

    // Конструктор 3: создает список, содержащий элементы указанной коллекции
    public MyArrayList(Collection<? extends E> c) {
        elements = c.toArray(); // Преобразуем коллекцию в массив
        size = elements.length; // Устанавливаем размер
        if (size != 0) {
            // Убеждаемся, что массив имеет правильный тип Object[]
            if (elements.getClass() != Object[].class)
                elements = Arrays.copyOf(elements, size, Object[].class);
        } else {
            elements = EMPTY_ELEMENTDATA; // Если коллекция пуста
        }
    }

    // Возвращает элемент по указанному индексу
    @Override
    public E get(int index) {
        checkIndex(index); // Проверяем корректность индекса
        return elementData(index); // Возвращаем элемент
    }

    // Вспомогательный метод для безопасного приведения типа элемента
    @SuppressWarnings("unchecked")
    private E elementData(int index) {
        return (E) elements[index]; // Приводим Object к E
    }

    // Возвращает текущее количество элементов в списке
    @Override
    public int size() {
        return size;
    }

    // Добавляет элемент в конец списка
    @Override
    public boolean add(E element) {
        ensureCapacity(size + 1); // Гарантируем достаточную емкость
        elements[size++] = element; // Добавляем элемент и увеличиваем размер
        modCount++; // Увеличиваем счетчик модификаций (наследуется от AbstractList)
        return true; // Всегда возвращает true
    }

    // Вставляет элемент в указанную позицию
    @Override
    public void add(int index, E element) {
        checkRangeForAdd(index); // Проверяем допустимость индекса для вставки
        ensureCapacity(size + 1); // Гарантируем достаточную емкость

        // Сдвигаем элементы вправо для освобождения места
        int numMoved = size - index;
        if (numMoved > 0) {
            System.arraycopy(elements, index, elements, index + 1, numMoved);
        }

        elements[index] = element; // Вставляем новый элемент
        size++; // Увеличиваем размер
        modCount++; // Увеличиваем счетчик модификаций
    }

    // Удаляет элемент по указанному индексу и возвращает его
    @Override
    public E remove(int index) {
        checkIndex(index); // Проверяем корректность индекса
        modCount++; // Увеличиваем счетчик модификаций

        E oldValue = elementData(index); // Сохраняем удаляемый элемент
        int numMoved = size - index - 1; // Количество элементов для сдвига

        // Сдвигаем элементы влево для заполнения пустоты
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }

        elements[--size] = null; // Обнуляем последний элемент и уменьшаем размер
        return oldValue; // Возвращаем удаленный элемент
    }

    // Удаляет первое вхождение указанного элемента
    @Override
    public boolean remove(Object o) {
        if (o == null) {
            // Поиск null элемента
            for (int i = 0; i < size; i++) {
                if (elements[i] == null) {
                    fastRemove(i); // Быстрое удаление
                    return true;
                }
            }
        } else {
            // Поиск не-null элемента с помощью equals()
            for (int i = 0; i < size; i++) {
                if (o.equals(elements[i])) {
                    fastRemove(i); // Быстрое удаление
                    return true;
                }
            }
        }
        return false; // Элемент не найден
    }

    // Быстрое удаление элемента по индексу (без проверок границ и возврата значения)
    private void fastRemove(int index) {
        modCount++; // Увеличиваем счетчик модификаций
        int numMoved = size - index - 1;

        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }

        elements[--size] = null; // Обнуляем последний элемент и уменьшаем размер
    }

    // Заменяет элемент в указанной позиции и возвращает старый элемент
    @Override
    public E set(int index, E element) {
        checkIndex(index); // Проверяем корректность индекса
        E oldValue = elementData(index); // Сохраняем старый элемент
        elements[index] = element; // Устанавливаем новый элемент
        return oldValue; // Возвращаем старый элемент
    }

    // Возвращает индекс первого вхождения указанного элемента
    @Override
    public int indexOf(Object o) {
        if (o == null) {
            // Поиск null элемента
            for (int i = 0; i < size; i++) {
                if (elements[i] == null) {
                    return i;
                }
            }
        } else {
            // Поиск не-null элемента с помощью equals()
            for (int i = 0; i < size; i++) {
                if (o.equals(elements[i])) {
                    return i;
                }
            }
        }
        return -1; // Элемент не найден
    }

    // Проверяет, содержит ли список указанный элемент
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0; // Используем indexOf()
    }

    // Удаляет все элементы из списка
    @Override
    public void clear() {
        modCount++; // Увеличиваем счетчик модификаций
        // Обнуляем все элементы для помощи сборщику мусора
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0; // Сбрасываем размер
    }

    // Возвращает массив, содержащий все элементы списка
    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elements, size); // Копируем только используемую часть
    }

    // Возвращает массив типа T, содержащий все элементы списка
    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            // Создаем новый массив, если переданный слишком мал
            return (T[]) Arrays.copyOf(elements, size, a.getClass());
        }
        // Копируем элементы в существующий массив
        System.arraycopy(elements, 0, a, 0, size);
        if (a.length > size) {
            a[size] = null; // Устанавливаем маркер конца
        }
        return a;
    }

    // Увеличивает емкость внутреннего массива
    private void grow(int minCapacity) {
        int oldCapacity = elements.length;
        int newCapacity = oldCapacity + (oldCapacity >> 1); // Увеличение на 50%
        if (newCapacity - minCapacity < 0) {
            newCapacity = minCapacity; // Гарантируем минимальную требуемую емкость
        }
        elements = Arrays.copyOf(elements, newCapacity); // Создаем новый массив
    }

    // Проверяет, что индекс находится в допустимых границах
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    // Проверяет, что индекс допустим для операций добавления
    private void checkRangeForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    // Уменьшает емкость внутреннего массива до текущего размера списка
    public void trimToSize() {
        modCount++; // Увеличиваем счетчик модификаций
        if (size < elements.length) {
            // Создаем новый массив точно по размеру или используем пустой
            elements = (size == 0) ? EMPTY_ELEMENTDATA : Arrays.copyOf(elements, size);
        }
    }

    // Гарантирует минимальную емкость списка
    public void ensureCapacity(int minCapacity) {
        if (minCapacity > 0) {
            ensureExplicitCapacity(minCapacity);
        }
    }

    // Внутренний метод для обеспечения требуемой емкости
    private void ensureExplicitCapacity(int minCapacity) {
        modCount++; // Увеличиваем счетчик модификаций
        if (minCapacity - elements.length > 0) {
            grow(minCapacity); // Увеличиваем массив при необходимости
        }
    }
}