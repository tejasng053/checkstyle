/*
WhitespaceAfter
tokens = ANNOTATIONS


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespaceafter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

public class InputWhitespaceAfterMultipleAnnotations {

    void varargs1(String @A @B... args) {}
    // violation above ''B' is not followed by whitespace'

    void varargs2(String @A @B ... args) {}

    void varargs3(String @A @C("c")... args) {}
    // violation above '')' is not followed by whitespace'

    void varargs4(String @A@B... args) {}
    // 2 violations above:
    //   ''A' is not followed by whitespace'
    //   ''B' is not followed by whitespace'

    void varargs5(String @A@B ... args) {}
    // violation above ''A' is not followed by whitespace'

    void varargs6(String @A @InputWhitespaceAfterMultipleAnnotations.B... args) {}
    // violation above ''B' is not followed by whitespace'

    void varargs7(String @A /* comment */ @B... args) {}
    // violation above ''B' is not followed by whitespace'

    String @A @B[] array1;
    // violation above ''B' is not followed by whitespace'

    String @A @B @C("c")[] array2;
    // violation above '')' is not followed by whitespace'

    String @A @B @C("c") [] array3;

    String @A
        @B [] array4;

    @Target(ElementType.TYPE_USE)
    @interface A {}

    @Target(ElementType.TYPE_USE)
    @interface B {}

    @Target(ElementType.TYPE_USE)
    @interface C {
        String value();
    }
}
