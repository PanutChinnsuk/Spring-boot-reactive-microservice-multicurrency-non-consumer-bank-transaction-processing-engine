package com.panut.centralbanking.appcore.servicemaps.map;

import com.panut.centralbanking.appcore.servicemaps.FullPath;
import com.panut.centralbanking.appcore.servicemaps.ServiceIds;

public class FxRateService {
    private static final String ID = ServiceIds.FXRATESERVICE;


    public static final String GET_LATEST_METHOD = "/get-latest";
    public static final String GET_LATEST_FULL_PATH = FullPath.loadBalancedOf(
            ID, GET_LATEST_METHOD);

    public static final String MULTI_GET_LATEST_METHOD = "/multiget-latest";
    public static final String MULTI_GET_LATEST_FULL_PATH = FullPath.loadBalancedOf(
            ID, MULTI_GET_LATEST_METHOD);

    public static final String MULTI_GET_LATEST_EXPLICTED_METHOD = "/multiget-latest-explicted";
    public static final String MULTI_GET_LATEST_EXPLICTED_FULL_PATH = FullPath.loadBalancedOf(
            ID, MULTI_GET_LATEST_EXPLICTED_METHOD);

    public static final String GET_BY_ID_METHOD = "/get-by-id";
    public static final String GET_BY_ID_FULL_PATH = FullPath.loadBalancedOf(
            ID, GET_BY_ID_METHOD);


}
