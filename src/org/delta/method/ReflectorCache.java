package org.delta.method;

import org.delta.exception.MethodMismatchException;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class ReflectorCache
{
    private Object _target;
    private final Map<MethodID, Method> _cache = new HashMap<>();

    public void setTarget(Object target)
    {
        _target = target;
    }

    private Method reflectMethod(Class<?> clazz, MethodID reference) throws NoSuchMethodException
    {
        if (clazz == null)
        {
            clazz = _target.getClass();
        }
        return clazz.getMethod(reference.name(), reference.paramTypes());
    }

    private static MethodID getSimplestMethodIfExists(MethodID reference, Class<?> clazz) {
        MethodID methID = null;

        Method meth = Arrays.stream(clazz.getMethods())
                .filter(m -> m.getName().equals(reference.name()))
                .min(Comparator.comparingInt(Method::getParameterCount))
                .orElse(null);
        if (meth != null)
        {
            methID = new MethodID(meth.getName(), meth.getParameterTypes());
        }
        return methID;
    }

    public Method cacheMethodFromClass(Class<?> clazz, MethodID reference) throws MethodMismatchException
    {
        Method method = _cache.getOrDefault(reference, null);
        if (method == null)
        {
            try
            {
                method = reflectMethod(clazz, reference);
            }
            catch (NoSuchMethodException ex)
            {
                if (clazz == null)
                {
                    clazz = _target.getClass();
                }
                MethodID misnomer = getSimplestMethodIfExists(reference, clazz);
                throw new MethodMismatchException(reference, clazz, misnomer);
            }
            _cache.put(reference, method);
        }
        return method;
    }

    public Method cacheMethod(MethodID reference) throws MethodMismatchException
    {
        return cacheMethodFromClass(null, reference);
    }
}
