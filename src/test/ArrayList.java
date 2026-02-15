import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A mutable collection of items.
 *
 * Elements may be added, removed and modified at any index.
 * The collection will grow and shrink as elements are added/removed.
 * the backing array _elements is always equal to or greater than _size
 *      How memory allocation works:
 *          _element begins with a minimum capacity of 8 spaces (8 references)
 *          if _element is full, it increases by 33% rounded up
 *          if more than 50% of spaces are empty, it is downsized to fit only the elements contained
 *          _elements is never downsized below 8 spaces
 *
 *      Memory Consumption (N = number of elements)
 *          Worst:   O(2N)
 *          Best:    O(8)
 *          Average: O(7N / 6)
 *
 * ArrayList implements the behavior of a list as specified in the UML.
 * It should behave identically to java.util.ArrayList for all public methods.
 *
 * @param <E> the type of items
 *
 * @author dlittle24@georgefox.edu
 */
public class ArrayList<E> implements Iterable<E>
{
    private final static double ALLOCATION_GROWTH_RATIO = 1.333;
    // arraylist grows by 1/3 to fit new spaces

    private final static double ALLOCATION_MAX_UNUSED_SPACE_RATIO = .5;
    // if more than 50% of list is empty, then downsize

    private final static int ALLOCATION_MIN_SIZE = 8;
    // list will never be smaller than 8 spaces


    private int _size = 0;
    // how many elements are in the list

    private E[] _elements = null;
    // the backing array


    /**
     * Creates an empty list with ALLOCATION_MIN_SIZE spaces in backing array
     */
    public ArrayList()
    {
        adjustBackingArray(ALLOCATION_MIN_SIZE);
    }

    /**
     * Creates an empty list with at least initialCapacity spaces in backing array.
     *
     * If the initial capacity is less than the allocation minimum capacity, the array size will be ALLOCATION_MIN_SIZE.
     * @param initialCapacity the initial capacity of the backing array
     *
     * @throws IllegalArgumentException if the initial capacity is less than zero.
     */
    public ArrayList(int initialCapacity) throws IllegalArgumentException
    {
        /** BUGFIX #2: test_ArrayList_initialCapacityLessThanZero()
         * Constructor now checks for negative capacity and throws an exception.
         * @throws IllegalArgumentException for negative capacity
         */

        if (initialCapacity < 0)
        {
            throw new IllegalArgumentException("Array List capacity must be non-negative!");
        }
        adjustBackingArray(Math.max(ALLOCATION_MIN_SIZE, initialCapacity));
    }


    /**
     * Retrieves the element at the specified.
     *
     * @param index the index to get the item from.
     * @return item at the index.
     * @throws IndexOutOfBoundsException if the index is not valid
     */
    public E get(int index) throws IndexOutOfBoundsException
    {
        if (isValidIndexInclusive(index))
        {
            return _elements[index];
        }
        else
        {
            throw new IndexOutOfBoundsException("could not get index " + index);
        }
    }

    /**
     * Searches for the index of an element in the list.
     *
     * @param element the element to search for.
     * @return index of element or -1
     *      -1    -> if E is not contained in the list.
     *      index -> if E exists in the list.
     */
    public int indexOf(E element)
    {
        /** BUGFIX #1: test_ArrayList_indexOf_existingElement()
         * Previously used primitive operator "==" for testing equals, This only is true if the memory location of the object is true!!
         * Now using the proper equality method.
         * @see Object#equals(Object)
         */

        /** BUGFIX #3: test_ArrayList_indexOf_null()
         * invoking equals on element when it is null will throw a NullPointerException
         * Now supports searching for null elements.
         */
        for (int i = 0; i < _size; i++)
        {
            E currentElement = _elements[i];
            if (
                    element != null && element.equals(currentElement) ||
                            element == null && currentElement == null
            )
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * Determines if the list is empty, which means it's size is zero.
     *
     * @return If the list is empty.
     */
    public boolean isEmpty()
    {
        return _size == 0;
    }

    /**
     * Empties the array of all elements, setting the size to 0.
     *
     * The backing array is shrunk down to ALLOCATION_MIN_SIZE if it is not already that size.
     * While It is possible for the array to contain past elements after being cleared,
     * they are not accessible since size is zero.
     *
     */
    public void clear()
    {
        if (_elements.length > ALLOCATION_MIN_SIZE)
        {
            _elements = allocateMemory(ALLOCATION_MIN_SIZE);
        }

        _size = 0;
    }

    /**
     * Removes the element at the specified index.
     *
     * If the list's size decreases below ALLOCATION_MAX_UNUSED_SPACE_RATIO,
     * the backing array is downsized.
     * Decrements the size.
     *
     * @param index the index to remove.
     * @return item that was removed.
     * @throws IndexOutOfBoundsException if the index is not valid.
     */
    public E remove(int index) throws IndexOutOfBoundsException
    {
        E oldElement = null;
        if (isValidIndexInclusive(index))
        {
            oldElement = _elements[index];


            for (int i = index + 1; i < _size; i++)
            {
                _elements[i - 1] = _elements[i];
            }

            _size--;

            if ((double) _size / _elements.length <= ALLOCATION_MAX_UNUSED_SPACE_RATIO)
            {
                adjustBackingArray(_size);
            }
        }
        else
        {
            throw new IndexOutOfBoundsException("could not remove index " + index);
        }

        return oldElement;
    }
    /**
     * Inserts an item at index and shifts all items after it to the right.
     *
     * Increments the size.
     * If the backing array is full, it is reallocated to be 33% larger.
     * Index can be equal to size(), this simply adds E to the end of the list.
     * add(i, E) -> get(i) == E
     *
     * @param index to add the items
     * @param element the item to be added
     * @throws IndexOutOfBoundsException if the index is not a valid <u>exclusive</u> index.
     * @see .isValidIndexExclusive(int)
     */
    public void add(int index, E element) throws IndexOutOfBoundsException
    {
        if (!isValidIndexExclusive(index))
        {
            throw new IndexOutOfBoundsException("could not add item at index " + index);
        }

        if (isBackingArrayFull())
        {
            adjustBackingArray(calcNextGrowthSize());
        }

        for (int i = _size; i > index; i--)
        {
            _elements[i] = _elements[i - 1];
        }

        _elements[index] = element;
        _size++;
    }

    /**
     * Inserts an item at the end of the list.
     *
     * Increments the size.
     * If the backing array is full, it is reallocated to be 33% larger.
     * add(E) -> get(size() - 1) == E
     *
     * @param element the element to be added to end of list.
     * @return true
     */
    public boolean add(E element)
    {
        // if array is full, allocate a new one and add a block on the end
        if (isBackingArrayFull())
        {
            adjustBackingArray(calcNextGrowthSize());
        }
        _elements[_size] = element;
        _size++;

        return true;
    }

    /**
     * generates an Iterator for use in enhanced for loops.
     *
     * Important: if the list is modified concurrently during iteration, it will affect the Iterator's behavior.
     * The iterator's length may grow or shrink as the list grows and shrinks
     *
     * @see java.util.concurrent.CopyOnWriteArrayList for a concurrently stable arraylist
     * @return an Iterator that iterates over all elements in the array.
     */
    @Override
    public Iterator<E> iterator()
    {
        // _elements is captured in the iterator via clojure.
        return new ArrayListIterator();

    }

    /**
     * Sets the value at the specified index to element.
     *
     * @param index the index to set.
     * @param element the object to replace the index with in list.
     * @return item that was previously there.
     * @throws IndexOutOfBoundsException if the index is not valid.
     */
    public E set(int index, E element) throws IndexOutOfBoundsException
    {
        E oldElement;
        if (isValidIndexInclusive(index))
        {
            oldElement = _elements[index];
            _elements[index] = element;
        }
        else
        {
            throw new IndexOutOfBoundsException("could not set index " + index);
        }

        return oldElement;
    }

    /**
     * Gets the size of the list.
     *
     * Note: this is not the backing array size, but how many elements were added into the list.
     * @return number of elements in array
     */
    public int size()
    {
        return _size;
    }

    /* |-- End Public Methods --| */

    /**
     * Allocates array for storing size elements.
     *
     * How this is how it would work in C memory-wise:
     * {@snippet lang="c":
     *    return (E**) malloc(sizeof(void*) * size);
     * }
     *
     * @param size the size of the new array
     * @return the new array with size spaces
     */
    @SuppressWarnings("unchecked")
    private E[] allocateMemory(int size)
    {
        return (E[]) new Object[size];
    }

    /**
     * Adjusts the size of the backing array.
     *
     * Reallocates a new array, and copies all items from _elements into it
     * the new array could be smaller or larger than _elements, but it will never be smaller than ALLOCATION_MIN_SIZE
     *
     * @param newSize the new size for the backing array
     */
    private void adjustBackingArray(int newSize)
    {
        E[] newElements = allocateMemory(Math.max(ALLOCATION_MIN_SIZE, newSize));

        if (_elements != null)
        {
            int maxIndex = Math.min(newElements.length, _elements.length);
            System.arraycopy(_elements, 0, newElements, 0, maxIndex);
        }

        _elements = newElements;
    }

    /**
     * Determines if the backing array is full.
     *
     * If it is, methods that append must grow the backing array.
     * @see .add(int, E)
     * @see .add(E)
     *
     * @return if the backing array is full.
     */
    private boolean isBackingArrayFull()
    {
        return _size == _elements.length;
    }



    /**
     * Calculates the next size the backing array should grow to.
     *
     * The current size is increased by 33% then rounded up.
     *
     * @return the number of spaces backing array should have
     */
    private int calcNextGrowthSize()
    {
        return (int) Math.ceil(_elements.length * ALLOCATION_GROWTH_RATIO);
    }

    /**
     * Determines if an index in the list is valid.
     *
     * Each inclusive index corresponds to a valid element in the list.
     * An index is valid if it is positive and less than the size of the list.
     *
     * @param index the index to test
     * @return if it is valid
     */
    private boolean isValidIndexInclusive(int index)
    {
        return index >= 0 && index < _size;
    }


    /**
     * Determines if an index in the list is valid for appending a new element to.
     *
     * An index is valid if it is positive and less than or equal to the size of the list.
     *
     * @param index the index to test.
     * @return if it is valid for appending.
     */
    private boolean isValidIndexExclusive(int index)
    {
        return index >= 0 && index <= _size;
    }

    /**
     * An Iterator for array lists, for use in enhanced for loops.
     * Maintains access to the parent arraylist's internal state.
     */
    public class ArrayListIterator implements Iterator<E>
    {
        // current index of the iterator
        private int _index = 0;

        /**
         * Determine if there are more elements to generate.
         *
         * @return whether there are more elements to generate.
         */
        @Override
        public boolean hasNext()
        {
            return _index < _size;
        }

        /**
         * Generate the next element in the list.
         *
         * throws a NoSuchElementException if called after the last element has been generated.
         * This signals the end of the iterator.
         *
         * @return the next element (if it exists)
         */
        @Override
        public E next()
        {
            if (!hasNext())
            {
                throw new NoSuchElementException("reached end");
            }
            return _elements[_index++];
        }
    }
}
