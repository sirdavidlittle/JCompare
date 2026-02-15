import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A mutable collection of items in which items may be added, removed, modified and queried.
 * Relies internally on the Doubly-Linked List structure for organizing data.
 *
 * Externally, LinkedList offers roughly the same behaviour as any list.
 * However, It differs externally in implementation and time complexity.
 * @see java.util.List
 *
 * The storage if items in LinkedList is very simple:
 * It consists of only a _head and a _tail item.
 * Each item is an instance of a <strong>LinkedListNode</strong>,
 * each of which retain a reference to the node immediately before and after it.
 * @see LinkedListNode

 * Therefore, for a list of size 3:
 * {@code
 *    _head.getNext().getNext() == _tail;
 *    _tail.getPrevious().getPrevious() == _head;
 * }
 *
 * LinkedList implements the behavour of Iterable, and thus supports iteration via <strong>enhanced for loops</strong>,
 * but the list cannot be modified while iteration is occurring, since it is not Thread-safe.
 * @see java.lang.Iterable
 * @see LinkedListIterator

 * Retrieving items indexes generally takes O(n) time,
 * This is because <strong>LinkedList does not random access like ArrayList</strong>. Items must be retrieved incrementally.
 * Appending new items only takes O(1) memory and time.
 *
 * @param <E> the type of elements contained within the list.
 */
public class LinkedList<E> implements Iterable<E>
{
    private long _stateID = 0;
    private int _size = 0;
    private LinkedListNode _head = null;
    private LinkedListNode _tail = null;

    /**
     * Retrieves a node at the specified index.
     *
     * @implNote The following optimizations allow for faster index lookup:
     * <ul>
     *   <li>If the index is the head or the tail, the node is retrieved in O(1).</li>
     *   <li>If the index is in the second half of the list, iteration starts from the tail and works backwards in O(n/2).</li>
     *   <li>If the index is in the first half of the list, iteration starts from the head and works forwards in O(n/2).</li>
     * </ul>
     *
     * @apiNote It is assumed that the index is <strong>already valid</strong>; all exceptions are unchecked.
     *
     * @param index the index of the node to retrieve
     * @return the node at the specified index
     */
    private LinkedListNode fetchNode(int index)
    {
        LinkedListNode node;
        final int midpoint = index / 2;

        if (index > midpoint)
        {
            node = _tail;
            while (index++ < _size - 1)
            {
                node = node.getPrevious();
            }
        }
        else
        {
            node = _head;
            while (index-- > 0)
            {
                node = node.getNext();
            }
        }

        return node;
    }

    /**
     * Throws if the specified index is not valid in an <strong>exclusive</strong> range
     *
     * The exclusive range is [0, _size]. This contains all elements in the list,
     * and one space after the last element.
     * @see LinkedList#add(int, Object)
     *
     * @param index the index to check
     * @throws IndexOutOfBoundsException if index is exclusively invalid
     */
    private void validateIndexExclusive(int index) throws IndexOutOfBoundsException
    {
        if (index < 0 || index > _size)
        {
            throw new IndexOutOfBoundsException("index " + index + " out of exclusive bounds for length " + _size);
        }
    }

    /**
     * Throws if the specified index is not valid in an <strong>inclusive</strong> range
     *
     * The inclusive range is [0, _size). This contains only all elements in the list.
     *
     * @param index the index to check
     * @throws IndexOutOfBoundsException if index is inclusively invalid
     */
    private void validateIndexInclusive(int index) throws IndexOutOfBoundsException
    {
        if (index < 0 || index >= _size)
        {
            throw new IndexOutOfBoundsException("index " + index + " out of bounds for length " + _size);
        }
    }

    /**
     * Updates the List's version after a modification occurs
     *
     * This method is used to prevent concurrency issues for iterators:
     * If the list's data or structure is modified, the unique _stateID is changed.
     *
     * @param deltaSize the change in the list's size after the previous operation
     * Example usages
     * <ul>
     *  <li>1: list had one element added</li>
     *  <li>-4: list had four elements removed</li>
     *  <li>0: list did not change size</li>
     *  <li>-_size: list had every element removed</li>
     * </ul>
     */
    private void stateUpdate(int deltaSize)
    {
        _size += deltaSize;
        _stateID++;
    }

    /**
     * Inserts a new element into the list at the specified index.
     *
     * All elements after the index are pushed forward, making an empty space for the new element.
     * If the element is inserted at the start, the new element becomes the head.
     * If the element is inserted at the end of the list or the list is "headless", it is added via add(E).
     * @see LinkedList#add(Object)
     *
     * @apiNote This method changes shared mutable state, it is not thread-safe!
     *
     * @param index the index to insert the element at
     * @param element the element to insert
     * @throws IndexOutOfBoundsException if the index is not <strong>exclusively</strong> valid
     * The exclusive range is [0,_size] which is every node and one index past the _tail
     */
    public void add(int index, E element) throws IndexOutOfBoundsException
    {
        validateIndexExclusive(index);

        if (index == _size)
        {
            add(element);
        }
        else
        {
            LinkedListNode current = fetchNode(index);
            LinkedListNode before = current.getPrevious();
            LinkedListNode replacement = new LinkedListNode(element, before, current);
            current.setPrevious(replacement);
            if (index == 0)
            {
               _head = replacement;
            }
            else
            {
                before.setNext(replacement);
            }
            stateUpdate(1);
        }
    }

    /**
     * Adds a new element to the end of the list.
     *
     * links a new node to the Lists's tail, increasing the size by one.
     * If the list is "headless" (it is empty),
     * the new node becomes the head and tail, setting the list size to 1.
     *
     * @apiNote This method changes shared mutable state, it is not thread-safe!
     *
     * @param element the item to add to the list
     * @return true
     */
    public boolean add(E element)
    {
        LinkedListNode node = new LinkedListNode(element, _tail, null);
        if (_head == null)
        {
            _head = node;
        }
        else
        {
            _tail.setNext(node);
        }
        _tail = node;
        stateUpdate(1);

        return true;
    }

    /**
     * Removes an element from the list and returns it.
     *
     * The node "N" at index is removed, and the node before N is linked to the node after N.
     * If the index is zero, N becomes the new list head.
     * If the index is _size, the node is added via add(E), this is to reduce redundant logic.
     * @see LinkedList#add(Object)
     *
     * @apiNote This method changes shared mutable state, it is not thread-safe!
     *
     * @param index the index to remove from
     * @return element stored at the index to be removed
     * @throws IndexOutOfBoundsException if the provided index is not <strong>exclusively</strong> valid:
     * Must be in range [0, _size]
     */
    public E remove(int index) throws IndexOutOfBoundsException
    {
        validateIndexInclusive(index);

        LinkedListNode current = fetchNode(index);
        LinkedListNode before = current.getPrevious();
        LinkedListNode after = current.getNext();

        if (index != 0)
        {
            before.setNext(after);
        }
        else
        {
            _head = after;
        }

        if (index != _size - 1) {
            after.setPrevious(before);
        }
        else
        {
            _tail = before;
        }

        E value = current.getValue();
        stateUpdate(-1);

        return value;
    }

    /**
     * Removes all items from the list, resetting the list to an empty collection.
     *
     * While the items themselves are not modified, the head and tail are lost,
     * which removes all references to the items.
     * The _size is set to zero.
     *
     * @implNote The Java Garbage Collection must figure out how to free up the elements,
     * this method only removes their references.
     *
     * @apiNote This method changes shared mutable state, it is not thread-safe!
     */
    public void clear()
    {
        _head = null;
        _tail = null;
        stateUpdate(-_size);
    }

    /**
     * Sets the value at the specified index to a new value.
     *
     * Unlike add(E) or add(int, E), set(int, E) only modifies an existing node.
     *
     * Since nodes are not removed/added, the List's state ID is not changed.
     * This method does not interfere with iterators.
     *
     * @param index the index of the node N to modify
     * @param element the new value that node N will have
     * @return The previous value of node N before it was modified
     * @throws IndexOutOfBoundsException if the provided index is not <strong>inclusively</strong> valid.
     *
     */
    public E set(int index, E element) throws IndexOutOfBoundsException
    {
        validateIndexInclusive(index);

        LinkedListNode node = fetchNode(index);
        E oldElement = node.getValue();
        node.setValue(element);

        return oldElement;
    }

    /**
     * Retrieves an element from the specified index.
     *
     * Starting from the head, the value of the node at the index is retrieved in O(n) time.
     *
     * @param index the index to retrieve.
     * @return the value of the node at the index.
     * @throws IndexOutOfBoundsException if the index is not <strong>inclusively</strong> valid.
     */
    public E get(int index) throws IndexOutOfBoundsException
    {
        validateIndexInclusive(index);

        E value = fetchNode(index).getValue();
        return value;
    }

    /**
     * Finds the location of an element in the list.
     *
     * Starting from _head, it iterates to the next node until it is null.
     *
     * @param element the element to search for.
     * @return the potential index of the element in list
     * If the element could not be found, -1 is returned.
     */
    public int indexOf(E element)
    {
        int index = -1;
        int nodeIndex = 0;

        LinkedListNode node = _head;

        while (node != null)
        {
            if (element.equals(node.getValue()))
            {
                index = nodeIndex;
                break;
            }
            nodeIndex++;
            node = node.getNext();
        }

        return index;
    }

    /**
     * Retrieves the current size of the list.
     *
     * Size is defined as the number of nodes within the list.
     * The size is updated sequentially as items are added/removed.
     *
     * @return the number of nodes in the list.
     */
    public int size()
    {
        return _size;
    }

    /**
     * if the list is empty, and thus has no nodes.

     * In order for a list to be empty, it must have no head or tail.
     * A list is empty:
     * <ul>
     *     <li>Right after instantiation, when no elements have been added.</li>
     *     <li>After invoking clear(), which removes all elements.</li>
     *     <li>After calling remove() until all elements are removed.</li>
     * </ul>
     *
     * @return if the list is empty.
     */
    public boolean isEmpty()
    {
        return _size == 0;
    }

    /**
     * Creates a <strong>first-to-last</strong> iterator for iterating over all elements in the list.
     *
     * A first-to-last iterator begins at the list's head, and iterates forward to the tail.
     * Instantiates a LinkedListIterator for iterating forwards over the items.
     * LinkedListIterator supports enhanced-for loop declaration:
     * {@code
     *  for (E element: myList)
     * }
     *
     * Since the list is not thread safe, any modification to it's contents will ruin the iterator.
     * Attempting to iterator while the list is modified will throw an Concurrent modification exception.
     *
     * @return a first-to-last iterator object for the current list.
     */
    @Override
    public Iterator<E> iterator()
    {
        return new LinkedListIterator(false);
    }

    /**
     * Creates a <strong>last-to-first</strong> iterator for iterating over all elements in the list.
     * @see LinkedList#iterator() for more information.

     * A last-to-first iterator begins at the list's tail, and iterates backward to the head.
     *
     * @return a last-to-first iterator object for the current list.
     */
    public Iterator<E> reverseIterator()
    {
        return new LinkedListIterator(true);
    }

    /**
     * In iterator for iterating over elements in a LinkedList.
     *
     * Supports both iteration directions, first-to-last (forwards) and last-to-first (backwards).
     * Since LinkedList is not thread-safe, the iterator is notified when it's list is modified.
     * It will throw a ConcurrentModificationException if the list is modified during iteration.
     */
    public class LinkedListIterator implements Iterator<E>
    {
        // the version ID of the list when the linked list was created
        private final long _snapshotID;
        // the direction of the iterator. (true->reverse, false->forwards)
        private final boolean _reverse;
        // Current node of the iteration.
        private LinkedListNode _node;

        /**
         * Checks to make sure the list ID and iterator ID are the same.
         *
         * If they are different, it means the list was modified since the iterator was instantiated!
         * This is very not good!
         *
         * @throws ConcurrentModificationException if the list ID and iterator ID no longer match.
         */
        private void modificationCheck() throws ConcurrentModificationException
        {
            if (_snapshotID != _stateID)
            {
                throw new ConcurrentModificationException("List was modified during iteration");
            }
        }

        /**
         * Retrieves the next list element in the iteration.
         *
         * Note: "next" depends on the iterator's direction:
         * for forward iteration, the list moves from head to tail.
         * for backwards iteration, the list moves from tail to head.
         *
         * @return the value of the next node.
         * @throws  NoSuchElementException if next is called after reaching the last element.
         * @throws ConcurrentModificationException if the list was modified during iteration.
         */
        @Override
        public E next()
        {
            modificationCheck();
            if (_node == null)
            {
                throw new NoSuchElementException();
            }

            E value = _node.getValue();
            if (_reverse)
            {
                _node = _node.getPrevious();
            }
            else
            {
                _node = _node.getNext();
            }
            return value;
        }

        /**
         * Creates a linked list iterator with the iteration direction specified.
         *
         * the starting node is assigned, and the list's current version ID is captured.
         *
         * @param reverse if the list should iterate in reverse, otherwise it iterates forwards.
         */
        public LinkedListIterator(boolean reverse)
        {
            _snapshotID = _stateID;
            _reverse = reverse;
            _node = reverse ? _tail : _head;
        }

        /**
         * Checks if there are more items that have not yet been iterated over.
         *
         * @return If the list has more items.
         * @throws ConcurrentModificationException if the list was modified during iteration.
         */
        @Override
        public boolean hasNext()
        {
            modificationCheck();
            return _node != null;
        }
    }

    /**
     * Represents a doubly-linked node in a linked list.
     *
     * Nodes are simply values, that retain references to the Nodes before and after them.
     * Chaining nodes together is the fundamental structure of a linked list.
     *
     * Illustrated below is a chain of doubly-linked nodes:
     * <pre>
     *  Forwards
     *  head -> next -> next -> tail -> NULL
     *
     *  Backwards
     *  NULL <- head <- prev <- prev <- tail
     * </pre>
     * In a list of one node, that node is both the head and tail.
     */
    public class LinkedListNode
    {
        // the node's value
        private E _value;
        // references to the previous and next node
        private LinkedListNode _prev, _next;

        /**
         * Creates an isolated node with no value or references.
         */
        public LinkedListNode()
        {
            this(null, null, null);
        }

        /**
         * Creates an isolated node with a value, but no references.
         * @param value the node's value
         */
        public LinkedListNode(E value)
        {
            this(value, null, null);
        }

        /**
         * Creates a connected node with a value.
         * @param value the node's value
         * @param prev the previous node in the chain
         * @param next the next node in the chain
         */
        public LinkedListNode(E value, LinkedListNode prev, LinkedListNode next)
        {
            _value = value;
            _prev = prev;
            _next = next;
        }

        /**
         * Sets the previous node reference.
         * @param prev the new previous node.
         */
        public void setPrevious(LinkedListNode prev)
        {
            _prev = prev;
        }

        /**
         * Retrieves the previous node reference.
         * @return the previous node.
         */
        public LinkedListNode getPrevious()
        {
            return _prev;
        }

        /**
         * Sets the next node reference.
         * @param next the new next node.
         */
        public void setNext(LinkedListNode next)
        {
            _next = next;
        }

        /**
         * Retrieves the next node reference.
         * @return the next node.
         */
        public LinkedListNode getNext()
        {
            return _next;
        }

        /**
         * Retrieves the value of the node.
         * @return the value.
         */
        public E getValue()
        {
            return _value;
        }

        /**
         * Sets the value of the node.
         * @param value the new value.
         */
        public void setValue(E value)
        {
            _value = value;
        }
    }
}

