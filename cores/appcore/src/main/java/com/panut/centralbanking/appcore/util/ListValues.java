package com.panut.centralbanking.appcore.util;

import java.util.List;

public class ListValues {


    public static boolean hasValue(final List<?> any) {
        if (any == null)
            return false;

        if (any.isEmpty())
            return false;

        return true;
    }
}
