package org.delta.exception;

import org.delta.method.MethodID;

public class MethodMismatchException extends DeltaException
{
    public MethodMismatchException(MethodID signature, Class<?> expectedReturn, Class<?> testReturn)
    {
        super(
                "\n\n\t Method " + signature + " has a conflicting return type!\n\t\texpected to return Class <"
                + expectedReturn.getSimpleName() + ">\n\t\tinstead it returns Class <" + testReturn.getSimpleName() + ">"
        );
    }

    public MethodMismatchException(MethodID signature, Class<?> clazz, MethodID potentialSignature)
    {
        super(
                "\n\tAttempted to get a method that does not exist! \n\t\tClass <" + clazz.getName() + "> does not have any method \"" +
                signature + "\"" +
                (potentialSignature != null ? "\n\t\tPerhaps did you mean \"" + potentialSignature + "\" instead?" : "")
        );
    }
}
