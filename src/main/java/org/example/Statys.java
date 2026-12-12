package org.example;

import java.util.Arrays;

public enum Statys {
    VSKRUTA, PODAVLENA, YNICHTOGENA;

    public static Statys getStatys(String str) {
        for (Statys statys : Arrays.asList(VSKRUTA, PODAVLENA, YNICHTOGENA)) {
            if (str.equals(statys.toString())) return statys;
        }
        return VSKRUTA;
    }
}
