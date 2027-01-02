package com.puppycrawl.tools.checkstyle.checks.indentation.indentation; //indent:0 exp:0

import java.util.HashMap;                                               //indent:0 exp:0

/**                                                                     //indent:0 exp:0
 * This test-input is intended to be checked using following            //indent:1 exp:1
 * configuration:                                                       //indent:1 exp:1
 *                                                                      //indent:1 exp:1
 * arrayInitIndent = 4                                                  //indent:1 exp:1
 * basicOffset = 4                                                      //indent:1 exp:1
 * braceAdjustment = 0                                                  //indent:1 exp:1
 * caseIndent = 4                                                       //indent:1 exp:1
 * forceStrictCondition = false                                         //indent:1 exp:1
 * lineWrappingIndentation = 4                                          //indent:1 exp:1
 * tabWidth = 4                                                         //indent:1 exp:1
 * throwsIndent = 4                                                     //indent:1 exp:1
 */                                                                     //indent:1 exp:1
public class InputIndentationDoubleBraceInitIncorrect {                 //indent:0 exp:0

    void test() {                                                       //indent:4 exp:4
        var map = new HashMap<>() {{                                    //indent:8 exp:8
          put("KEY1", "VALUE1");                                        //indent:10 exp:12,16,20 warn
              put("KEY2", "VALUE2");                                    //indent:14 exp:12,16,20 warn
          }};                                                           //indent:10 exp:8,12,16 warn
    }                                                                   //indent:4 exp:4

    static class NotAnonymous {{                                        //indent:4 exp:4
        toString();                                                     //indent:8 exp:12 warn
    }}                                                                  //indent:4 exp:8 warn
}                                                                       //indent:0 exp:0
