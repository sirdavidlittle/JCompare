package org.delta;

import org.delta.exception.*;
import org.delta.method.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public abstract class BehaviorComparator<A, B>
{
    private final ReflectorCache _testCache = new ReflectorCache();
    private final ReflectorCache _expectedCache = new ReflectorCache();
    private MethodCall _lastMethodCall;
    private A _expected = null;
    private B _test = null;

    public B test()
    {
        return _test;
    }

    public A expected()
    {
        return _expected;
    }

    public void setInstances(A expected, B test)
    {
        this._expected = expected;
        this._test = test;
        _expectedCache.setTarget(expected);
        _testCache.setTarget(test);
    }

    protected void mismatch(String message) throws BehaviorMismatchException
    {
      throw new BehaviorMismatchException(message, expectedToString(), testToString(), _expected, _test, _lastMethodCall);
    }

    public String expectedToString()
    {
        return _expected.toString();
    }

    protected String testToString()
    {
        return _test.toString();
    }

    public MethodID getMethodID(String name, Class<?>... paramTypes) throws MethodMismatchException
    {
        MethodID reference = new MethodID(name, paramTypes);
        Class<?> testType = _testCache.cacheMethod(reference).getReturnType();
        Class<?> expectedType = _expectedCache.cacheMethod(reference).getReturnType();

        if (!testType.equals(expectedType))
        {
            throw new MethodMismatchException(reference, expectedType, testType);
        }
        return reference;
    }

    public MethodID getMethodIDFromClass(Class<?> clazz, String name, Class<?>... paramTypes) throws MethodMismatchException
    {
        MethodID reference = new MethodID(name, paramTypes);
        Class<?> testType = _testCache.cacheMethodFromClass(clazz, reference).getReturnType();
        Class<?> expectedType = _expectedCache.cacheMethodFromClass(clazz, reference).getReturnType();

        if (!testType.equals(expectedType))
        {
            throw new MethodMismatchException(reference, expectedType, testType);
        }

        return reference;
    }

    protected Method getTestMethod(MethodID ref) throws MethodMismatchException
    {
        return _testCache.cacheMethod(ref);
    }

    protected Method getExpectedMethod(MethodID ref) throws MethodMismatchException
    {
        return _expectedCache.cacheMethod(ref);
    }

    protected MethodCall getLastCallback()
    {
        return _lastMethodCall;
    }

    public Object run(MethodID ref, Object... args) throws DeltaException,
                                                           IllegalAccessException
    {
        Throwable testExec = null, expectedExec = null;
        Object testReturn = null, expectedReturn = null;
        Method testMethod = null;

        try
        {
            testMethod = getTestMethod(ref);
            testReturn = testMethod.invoke(_test, args);
        }
        catch (InvocationTargetException ex)
        {
            testExec = ex.getTargetException();
        }

        try
        {
            expectedReturn = getExpectedMethod(ref).invoke(_expected, args);
        }
        catch (InvocationTargetException ex)
        {
            expectedExec = ex.getTargetException();
        }

        _lastMethodCall = new MethodCall(ref, testMethod.getGenericReturnType(), testMethod.getGenericParameterTypes(), args);

        if (!exceptionsCompatible(expectedExec, testExec))
        {
            System.out.println("incompatible exceptions!");
            throw new BehaviorMismatchException(expectedToString(), testToString(), _expected, _test, _lastMethodCall, expectedExec, testExec);
        }
        else if (testReturn == null && expectedReturn != null || testReturn != null && !testReturn.equals(expectedReturn))
        {
            throw new BehaviorMismatchException(expectedToString(), testToString(), _lastMethodCall, _expected, _test, expectedReturn, testReturn);
        }

        assertEqual();

        return testReturn;
    }

    private static boolean exceptionsCompatible(Throwable test, Throwable expected)
    {
        return  (test == null && expected == null) ||
                (test != null && expected != null &&
                    (
                            test.getClass().isAssignableFrom(test.getClass()) ||
                            expected.getClass().isAssignableFrom(test.getClass())
                    )
                );
    }

    public abstract void assertEqual() throws BehaviorMismatchException;
}
