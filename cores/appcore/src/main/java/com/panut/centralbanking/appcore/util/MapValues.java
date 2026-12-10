package com.panut.centralbanking.appcore.util;

import java.util.List;
import java.util.Map;

public class MapValues {


    public static boolean hasValue(final Map<?, ?> any) {
        if (any == null)
            return false;

        return !any.isEmpty();
    }
}
