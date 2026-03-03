package org.xdclass.mockdemo.welfare.service;

import org.xdclass.mockdemo.welfare.dto.GrabRequest;
import org.xdclass.mockdemo.welfare.dto.Result;
import org.xdclass.mockdemo.welfare.dto.WelfarePackageDTO;

import java.util.List;

public interface WelfareService {
    Result<String> grabWelfare(GrabRequest req);
    Result<String> cancelOrder(String orderId, Long userId);
    List<WelfarePackageDTO> getWelfarePackageList();
}
