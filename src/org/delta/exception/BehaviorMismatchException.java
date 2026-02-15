package org.delta.exception;

import org.delta.method.MethodCall;

public class BehaviorMismatchException extends DeltaException
{
    private enum MismatchReason
    {
        INCONSISTENT_EXCEPTION,
        INCONSISTENT_RETURN,
        INCONSISTENT_EXTERNAL_BEHAVIOR
    }

    private record BehaviorMismatchReport(Object expected, Object test,
                                          MethodCall method,
                                          String expectedPrint, String testPrint,
                                          MismatchReason reason,
                                          Object expectedValue, Object testValue)
    {
        public String exceptionReport()
        {
            boolean expectedThrown = expectedValue != null;
            boolean testThrown = testValue != null;
            if ((testThrown && expectedThrown) && (expectedValue.getClass() != testValue.getClass()))
            {
                return "\texpected <" + simpleNameOf(expectedValue) + "> to be thrown, but <" + simpleNameOf(testValue) + "> was thrown instead.\n";
            }
            else if (!testThrown && expectedThrown)
            {
                return "\texpected <" + simpleNameOf(expectedValue) + "> to be thrown, but no exception was raised.\n";
            }
            else if (testThrown && !expectedThrown)
            {
                return "\tunexpected exception <" + simpleNameOf(testValue) + "> was thrown.\n";
            }
            return "";
        }

        public String returnReport()
        {
            return "\n Inconsistent return values!" + returnComparison();
        }

        public String getReason()
        {
            return switch (reason)
            {
                case INCONSISTENT_EXCEPTION -> exceptionReport();
                case INCONSISTENT_RETURN ->  returnReport();
                case INCONSISTENT_EXTERNAL_BEHAVIOR -> "\nObjects are no longer equal!\n";
            };
        }

        public String header()
        {
            return "\n\nclass <" + nameOf(test) + "> failed to match behavior of class <" + nameOf(expected) + ">\n\t"
                    + "In method\t\t" + method
                    + "\n\tArgument(s)\t\t" + method.formatArgs() + "\n\t\t";
        }

        public String selfComparison()
        {
            return "\n\nExpected <" + nameOf(expected) + ">\n\t"
                    + expectedPrint
                    + "\nActual <" + nameOf(test) + ">\n\t"
                    + testPrint
                    + "\n";
        }

        private static String nameOf(Object obj)
        {
            return obj == null ? "null" : obj.getClass().getName();
        }

        private static String simpleNameOf(Object obj)
        {
            return obj == null ? "null" : obj.getClass().getSimpleName();
        }

        public String returnComparison()
        {
            String name = method.method().name();
            String returnType = method.returnType().getTypeName();
            return "\n\nExpected <" + returnType + "> returned from " + name + "\n\t"
                    + expectedValue
                    + "\nActual <" + returnType + "> returned from " + name + "\n\t"
                    + testValue
                    + "\n";
        }
    }

    public BehaviorMismatchException(String message, String expectedPrint, String testPrint, Object expected, Object test, MethodCall method)
    {
        this(message, new BehaviorMismatchReport(expected, test, method, expectedPrint, testPrint, MismatchReason.INCONSISTENT_EXTERNAL_BEHAVIOR, null, null));
    }

    public BehaviorMismatchException(String expectedPrint, String testPrint, MethodCall method, Object expected, Object test, Object testReturn, Object expectedReturn)
    {
        this("", new BehaviorMismatchReport(expected, test, method, expectedPrint,testPrint, MismatchReason.INCONSISTENT_RETURN, expectedReturn, testReturn));
    }

    public BehaviorMismatchException(String expectedPrint, String testPrint, Object expected, Object test, MethodCall method, Throwable expectedException, Throwable testException)
    {
        this("", new BehaviorMismatchReport(expected, test, method, expectedPrint, testPrint, MismatchReason.INCONSISTENT_EXCEPTION, expectedException, testException));
    }

    private BehaviorMismatchException(String message, BehaviorMismatchReport report)
    {
        super(
                report.header()
                + report.getReason()
                + message
                + report.selfComparison()
        );
    }
}
