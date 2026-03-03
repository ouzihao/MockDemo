package org.xdclass.mockdemo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.xdclass.mockdemo.services.UserProfileService;

import java.util.Map;


@Component
public class UserProfileController {
    @Autowired
    private UserProfileService profileService;

    // 模拟路由映射：/analyze/{userId}/{tag}
    public String handleAnalyze(String userId, String tag) {
        if (userId == null || tag == null) return "Invalid Params";

        profileService.incrementTagScore(userId, tag);
        return "Analysis Success";
    }

    // 模拟路由映射：/getProfile/{userId}
    public String handleGetProfile(String userId) {
        Map<Object, Object> profile = profileService.getUserProfile(userId);
        return profile.toString();
    }
}
