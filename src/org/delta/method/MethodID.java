package org.delta.method;

import java.lang.reflect.Type;
import java.util.Arrays;

public record MethodID(String name, Class<?>[] paramTypes)
{
    public String toString(Type[] suppliedTypes)
    {
        String params = Arrays.stream(suppliedTypes)
                .map(Type::getTypeName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        return name + "(" + params + ")";
    }

    public String toString()
    {
        return toString(paramTypes);
    }
}
