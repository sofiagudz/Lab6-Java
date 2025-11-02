import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Лабораторна робота: Робота з колекціями
 * Тема: Реалізація Set на основі двозв’язного списку для об'єктів Gemstone.
 *
 * Виконала студентка групи ІП-31 Гудз Софія
 * Порядковий номер у списку групи: 7
 */
public class GemstoneSetLab {
    public static void main(String[] args) {
        try {
            // Створюємо порожню колекцію
            GemstoneSet<Gemstone> necklaceSet = new GemstoneSet<>();
            necklaceSet.add(new Diamond("Diamond", 1.5, 9500, 95));
            necklaceSet.add(new Emerald("Emerald", 2.2, 4200, 80));
            necklaceSet.add(new Amethyst("Amethyst", 3.0, 1800, 60));
            necklaceSet.add(new Diamond("Diamond", 1.5, 9500, 95)); // не додається (дублікат)

            System.out.println("Necklace Set (custom collection):");
            for (Gemstone g : necklaceSet) {
                System.out.println(g);
            }

            // Створюємо нову колекцію з одного об’єкта
            Gemstone single = new Emerald("Emerald", 2.5, 4500, 85);
            GemstoneSet<Gemstone> singleSet = new GemstoneSet<>(single);

            // Створюємо нову колекцію на основі існуючої
            GemstoneSet<Gemstone> copiedSet = new GemstoneSet<>(necklaceSet);

            System.out.println("\nCopied Set:");
            for (Gemstone g : copiedSet) {
                System.out.println(g);
            }

            // Перевірка розміру та наявності елемента
            System.out.println("\nTotal elements: " + necklaceSet.size());
            System.out.println("Contains Emerald? " +
                    necklaceSet.contains(new Emerald("Emerald", 2.2, 4200, 80)));

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

/**
 * Узагальнений клас колекції, що реалізує інтерфейс Set.
 * Внутрішня структура - двозв’язний список.
 *
 * @param <T> тип елементів колекції
 */
class GemstoneSet<T> implements Set<T> {

    /**
     * Внутрішній клас вузла списку.
     */
    private class Node {
        T data;
        Node next;
        Node prev;

        Node(T data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Конструктор 1: створює порожню колекцію */
    public GemstoneSet() {
        head = null;
        tail = null;
        size = 0;
    }

    /** Конструктор 2: створює колекцію з одним елементом */
    public GemstoneSet(T element) {
        this();
        add(element);
    }

    /** Конструктор 3: створює колекцію на основі стандартної колекції */
    public GemstoneSet(Collection<? extends T> collection) {
        this();
        addAll(collection);
    }

    /** Додає елемент (якщо його ще немає в колекції) */
    @Override
    public boolean add(T element) {
        if (contains(element)) return false;

        Node newNode = new Node(element);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
        return true;
    }

    /** Перевіряє, чи колекція містить заданий елемент */
    @Override
    public boolean contains(Object o) {
        for (T item : this) {
            if (item.equals(o)) return true;
        }
        return false;
    }

    /** Повертає кількість елементів у колекції */
    @Override
    public int size() {
        return size;
    }

    /** Перевіряє, чи порожня колекція */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** Видаляє всі елементи з колекції */
    @Override
    public void clear() {
        head = tail = null;
        size = 0;
    }

    /** Повертає ітератор для обходу колекції */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) throw new NoSuchElementException();
                T data = current.data;
                current = current.next;
                return data;
            }
        };
    }

    /** Додає всі елементи з іншої колекції */
    @Override
    public boolean addAll(Collection<? extends T> c) {
        boolean modified = false;
        for (T item : c) {
            modified |= add(item);
        }
        return modified;
    }

    /** Видаляє заданий елемент */
    @Override
    public boolean remove(Object o) {
        Node current = head;
        while (current != null) {
            if (current.data.equals(o)) {
                if (current.prev != null) current.prev.next = current.next;
                else head = current.next;
                if (current.next != null) current.next.prev = current.prev;
                else tail = current.prev;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Методи, які можна реалізувати базово або спростити для завдання

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object o : c) {
            modified |= remove(o);
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node current = head;
        while (current != null) {
            Node next = current.next;
            if (!c.contains(current.data)) {
                remove(current.data);
                modified = true;
            }
            current = next;
        }
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        int i = 0;
        for (T item : this) {
            arr[i++] = item;
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        int i = 0;
        for (T item : this) {
            a[i++] = (E) item;
        }
        return a;
    }
}

/* Узагальнений клас Gemstone і нащадки з попередньої лабораторної */

abstract class Gemstone {
    private String name;
    private double weight;
    private double price;
    private double transparency;

    public Gemstone(String name, double weight, double price, double transparency) {
        this.name = name;
        this.weight = weight;
        this.price = price;
        this.transparency = transparency;
    }

    public String getName() {
        return name;
    }

    public double getWeight() {
        return weight;
    }

    public double getPrice() {
        return price;
    }

    public double getTransparency() {
        return transparency;
    }

    public double getValue() {
        return price / weight;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Gemstone)) return false;
        Gemstone other = (Gemstone) obj;
        return name.equals(other.name)
                && Double.compare(weight, other.weight) == 0
                && Double.compare(price, other.price) == 0
                && Double.compare(transparency, other.transparency) == 0;
    }

    @Override
    public String toString() {
        return String.format("%s | Weight: %.2fct | Price: $%.2f | Transparency: %.0f%%",
                name, weight, price, transparency);
    }
}

class Diamond extends Gemstone {
    public Diamond(String name, double weight, double price, double transparency) {
        super(name, weight, price, transparency);
    }
}

class Emerald extends Gemstone {
    public Emerald(String name, double weight, double price, double transparency) {
        super(name, weight, price, transparency);
    }
}

class Amethyst extends Gemstone {
    public Amethyst(String name, double weight, double price, double transparency) {
        super(name, weight, price, transparency);
    }
}
