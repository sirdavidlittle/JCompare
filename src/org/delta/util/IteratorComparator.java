package org.delta.util;

import org.delta.BehaviorComparator;
import org.delta.exception.BehaviorMismatchException;

import java.util.Iterator;

public class IteratorComparator<T> extends BehaviorComparator<Iterator<T>, Iterator<T>>
{

    @Override
    public void assertEqual() throws BehaviorMismatchException
    {
        boolean testHasNext = test().hasNext();
        boolean expectedHasNext = expected().hasNext();
        if (testHasNext != expectedHasNext) {
            mismatch("Expected list to" + (testHasNext ? "" : "not") + " have more elements but it " + (expectedHasNext ? "did" : "didn't"));
        }
    }
}