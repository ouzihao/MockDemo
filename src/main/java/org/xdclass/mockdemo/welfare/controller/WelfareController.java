package org.xdclass.mockdemo.welfare.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.xdclass.mockdemo.welfare.dto.GrabRequest;
import org.xdclass.mockdemo.welfare.dto.Result;
import org.xdclass.mockdemo.welfare.dto.WelfarePackageDTO;
import org.xdclass.mockdemo.welfare.service.WelfareService;

import java.util.List;

@RestController
@RequestMapping("/api/welfare")
public class WelfareController {

    @Autowired
    private WelfareService welfareService;

    @PostMapping("/grab")
    public Result<String> grabWelfare(@RequestBody GrabRequest req) {
        return welfareService.grabWelfare(req);
    }

    @PostMapping("/cancel")
    public Result<String> cancelOrder(@RequestParam String orderId, @RequestParam Long userId) {
        return welfareService.cancelOrder(orderId, userId);
    }

    @GetMapping("/list")
    public Result<List<WelfarePackageDTO>> getWelfarePackageList() {
        List<WelfarePackageDTO> list = welfareService.getWelfarePackageList();
        return Result.success(list);
    }
}
