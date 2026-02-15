package org.delta;

import java.util.Random;

import org.delta.exception.DeltaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

public abstract class BehaviorTest
{
    private static final String[] encouragementMessages = {
            "You might need office hours for that one...",
            "Tis but a scratch!",
            "Do something!",
            "That's not supposed to happen",
            "Well that's a first!"
    };

    private final Random encouragementSeed = new Random();

    private static int _testCount = 0;
    private static boolean _encouragementEnable = true;

    public final void disableJokes()
    {
        _encouragementEnable = false;
    }

    @BeforeEach
    protected final void preTest()
    {
        System.out.println("===== Test #" + (++_testCount) + " =====");
    }

    protected final void assertSame(Executable exec)
    {
        try
        {
            exec.execute();
        }
        catch (DeltaException ex)
        {
          if  (_encouragementEnable)
                  System.err.println("\t\"" + encouragementMessages[encouragementSeed.nextInt(encouragementMessages.length)] + "\"\n");
          try
          {
              fail(ex);
          }
          catch (AssertionError error)
          {
              error.setStackTrace(new StackTraceElement[0]);
              throw error;
          }
        }
        catch (Throwable ex)
        {
            fail(ex);
        }
    }
}
