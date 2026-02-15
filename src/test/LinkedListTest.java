import org.delta.*;
import org.delta.exception.*;
import org.delta.method.MethodID;
import org.delta.util.IteratorComparator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ConcurrentModificationException;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

public class LinkedListTest extends BehaviorTest
{
    private static LinkedListComparator<Integer> test;
    private static MethodID add_index, add, clear, get, indexOf, isEmpty, remove, set, size;

    @BeforeAll
    public static void setup() throws MethodMismatchException
    {
        System.out.println("|====  Linked List  ====|");
        test = new LinkedListComparator<>();
        resetComp();
        add_index = test.getMethodID("add", int.class, Object.class);
        add = test.getMethodID("add", Object.class);
        clear = test.getMethodID("clear");
        get = test.getMethodID("get", int.class);
        indexOf = test.getMethodID("indexOf", Object.class);
        isEmpty = test.getMethodID("isEmpty");
        remove = test.getMethodID("remove", int.class);
        size = test.getMethodID("size");
        set = test.getMethodID("set", int.class, Object.class);

    }

    public static void resetComp()
    {
        test.setInstances(new java.util.LinkedList<>(), new LinkedList<>());
    }

    @BeforeEach
    public void beforeEachTest()
    {
        resetComp();
    }

    private void fillLists(int stop) throws Exception
    {
        for (int i = 0; i < stop; i++) {
            test.run(add, i);
        }
    }

    @Test
    public void concurrent_modification_iterator_test()
    {
        assertSame(() -> fillLists(100));

        assertThrows(
            ConcurrentModificationException.class,
            () -> {
                LinkedList<Integer> list = test.test();
                int i = 0;
                for (int val : list) {
                    runEveryModifier(list, i);
                    i++;
                }
            }
        );
    }

    private void runEveryModifier(LinkedList<Integer> list, int i)
    {
        list.set(i, i);
        list.add(i, i);
        list.remove(i);
        list.add(i);
        list.clear();
    }

    @Test
    public void concurrent_modification_reverse_iteration_test()
        {
        assertSame(() -> fillLists(100));

        assertThrows(
            ConcurrentModificationException.class,
            () -> {
                LinkedList<Integer> list = test.test();
                int i = list.size();
                Iterator<Integer> iterator = list.reverseIterator();
                while (iterator.hasNext())
                {
                    i--;
                    runEveryModifier(list, i);
                }
            }
        );
    }

    @Test
    public void test_set()
    {
        assertSame(() -> {
            fillLists(20);
            for (int i = 19; i >= 0; i--) {
                test.run(set, i, i);
            }
        });
    }

    @Test
    public void test_add_remove_badIndexes()
    {
        assertSame(() -> {
            fillLists(30);

            test.run(add_index, 100, 0);
            test.run(add_index, -12, 0);
            test.run(add_index, 31, 0);
            test.run(remove, 40);
            test.run(remove, -1);
            test.run(remove, 30);
        });
    }

    @Test
    public void test_isEmpty()
    {
        assertSame(() -> {
            test.run(isEmpty);

            fillLists(10);

            test.run(isEmpty);

            test.run(clear);

            test.run(isEmpty);

            test.run(add, 1);
            test.run(remove, 0);

            test.run(isEmpty);
        });
    }

    @Test
    public void test_inserting_badIndexes()
    {
        assertSame(() -> {
            fillLists(20);
            for (int i = -10; i < 0; i++) {
                test.run(add_index, i, 0);
            }

            for (int i = 20; i < 30; i++) {
                test.run(add_index, i, 0);
            }
        });
    }

    @Test
    public void test_adding()
    {
        // Begin Test
        assertSame(() -> {
            for (int i = 0; i < 20; i++)
                test.run(add, i);
        });
    }

    @Test
    public void test_inserting()
    {
        assertSame(() -> {
            test.run(add_index, 0, 1);

            for (int i = 0; i < 20; i++) {
                test.run(add_index, i, 100);
            }

            int listSize = (int) test.run(size);

            for (int i = 0; i < 5; i++) {
                test.run(add_index, listSize + i, 111);
            }
        });
    }

    @Test
    public void test_iterator_foreach()
    {
        assertSame(() -> {
            fillLists(20);

            int i = 0;
            for (Integer testValue : test.test()) {
                Integer expectedValue = test.expected().get(i++);
                assertEquals(testValue, expectedValue);
            }

            i = 0;
            for (Integer expectedValue : test.expected()) {
                Integer testValue = test.test().get(i++);
                assertEquals(testValue, expectedValue);
            }
        });
    }

    @Test
    public void test_reverse_iterator()
    {
        assertSame(() -> fillLists(20));


        IteratorComparator<Integer> iterComp = new IteratorComparator<>();
        iterComp.setInstances(test.test().reverseIterator(), test.expected().descendingIterator());

        assertSame(() -> {
            MethodID next = iterComp.getMethodIDFromClass(Iterator.class, "next");
            MethodID hasNext = iterComp.getMethodIDFromClass(Iterator.class, "hasNext");

            iterComp.run(hasNext);

            for (int i = 0; i < 20; i++)
            {
                iterComp.run(next);
            }

            iterComp.run(hasNext);
        });
    }

    @Test
    public void test_iterator()
    {
        assertSame(() -> fillLists(20));

        IteratorComparator<Integer> iterComp = new IteratorComparator<>();
        iterComp.setInstances(test.test().iterator(), test.expected().iterator());

        assertSame(() -> {
            MethodID next = iterComp.getMethodIDFromClass(Iterator.class, "next");
            MethodID hasNext = iterComp.getMethodIDFromClass(Iterator.class, "hasNext");

            iterComp.run(hasNext);

            for (int i = 0; i < 20; i++) {
                iterComp.run(next);
            }

            iterComp.run(hasNext);
        });
    }

    @Test
    public void test_indexOf()
    {
        assertSame(() -> {
            test.run(indexOf, -1);

            fillLists(30);

            for (int i = 1; i < 30; i++) {
                test.run(indexOf, i);
            }
            test.run(indexOf, 100);
            test.run(indexOf, -1);
        });
    }

    @Test
    public void test_get()
    {
        assertSame(() -> {
            fillLists(20);

            for (int i = 0; i < 20; i++) {
                test.run(get, i);
            }
            test.run(get, 20);
            test.run(get, 21);
            test.run(get, -1);
            test.run(get, 100);
        });
    }

    @Test
    public void test_addingAndRemoving()
    {
        // Begin Test
        assertSame(() -> {
            fillLists(17);

            while ((int) test.run(size) > 2) {
                test.run(remove, 2);
            }
        });
    }

    public static class LinkedListComparator<T> extends BehaviorComparator<java.util.LinkedList<T>, LinkedList<T>>
    {
        @Override
        public void assertEqual() throws BehaviorMismatchException
        {

            if (expected().size() != test().size()) {

                mismatch("expected ArrayList to be size " + expected().size() + ", but it was instead " + test().size());
            }

            int i = 0;

            try
            {
                for (; i < test().size(); i++) {
                    if (expected().get(i) != test().get(i)) {
                        mismatch("elements not equal at index ");
                    }
                }
            }
            catch (IndexOutOfBoundsException ex)
            {
                mismatch("Wrong size: ArrayList has a size of " + test().size() + ", but only contains " + i + " elements");
            }
        }

        @Override
        public String testToString()
        {
            StringBuilder sb = new StringBuilder("[");
            final int listSize = test().size();
            try
            {
                for (int i = 0; i < listSize; i++) {
                    sb.append(test().get(i));
                    if (i < listSize - 1) {
                        sb.append(", ");
                    }
                }
            }
            catch (IndexOutOfBoundsException ex)
            {
                // failed while printing
            }
            sb.append("]");
            return sb.toString();
        }
    }
}
