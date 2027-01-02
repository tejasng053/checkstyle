/*
NoWhitespaceBeforeCaseDefaultColon


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.nowhitespacebeforecasedefaultcolon;

public class InputNoWhitespaceBeforeCaseDefaultColonSupplementaryCharacters {

    enum Letter { 𝒜, 𝒞𝒟, B }

    int strings(String text) {
        switch (text) {
            case "😀":
                return 1;
            case "😎" : // violation '':' is preceded with whitespace'
                return 2;
            case "😀😎":
                return 3;
            case "😎😀"  : // violation '':' is preceded with whitespace'
                return 4;
            case "é":
                return 5;
            case "è" : // violation '':' is preceded with whitespace'
                return 6;
            default:
                return 7;
        }
    }

    int identifiers(Letter letter) {
        switch (letter) {
            case 𝒜:
                return 1;
            case 𝒞𝒟  : // violation '':' is preceded with whitespace'
                return 2;
            default:
                return 3;
        }
    }
}
