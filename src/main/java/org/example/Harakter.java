package org.example;

import java.util.Arrays;

public enum Harakter {
    BLINDAG, PEHOTA, MINOMET, ARTA, TZBPLA;

    public static Harakter getHaracter(String str) {
        for (Harakter harakter : Arrays.asList(BLINDAG, PEHOTA, MINOMET, ARTA, TZBPLA)) {
            if (str.equals(harakter.toString())) return harakter;
        }
        return BLINDAG;
    }
}
