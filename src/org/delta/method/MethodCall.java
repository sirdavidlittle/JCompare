package org.delta.method;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.lang.reflect.Type;

public record MethodCall(MethodID method, Type returnType, Type[] genericTypes, Object... args)
{
    public String formatArgs()
    {
         return Arrays.stream(args)
            .map(String::valueOf)
            .collect(Collectors.joining(", "))
            + " ";
    }

    public String toString()
    {
        return method.toString(genericTypes) + " -> " + returnType.getTypeName();
    }
}
