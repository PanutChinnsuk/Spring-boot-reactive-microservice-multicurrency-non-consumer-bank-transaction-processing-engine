package com.panut.centralbanking.appcore.servicemaps.map;

import com.panut.centralbanking.appcore.servicemaps.FullPath;
import com.panut.centralbanking.appcore.servicemaps.ServiceIds;

public class SecurityGatewayService {
    private static final String ID = ServiceIds.SECURITYGATEWAYSERVICE;


    public static final String CREATE_ACCESS_METHOD = "/create-access";
    public static final String CREATE_ACCESS_FULL_PATH = FullPath.loadBalancedOf(
            ID, CREATE_ACCESS_METHOD);


}
