package com.businessanalysis.controller;

import com.businessanalysis.service.ScreenshotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/screenshot")
public class ScreenshotController {

    @Autowired
    private ScreenshotService screenshotService;

    @GetMapping
    public Map<String, Object> getScreenshot(
            @RequestParam String url, 
            @RequestParam(required = false) String selector) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> filePaths = screenshotService.captureScreenshot(url, selector);
            response.put("status", "success");
            response.put("url", url);
            response.put("count", filePaths.size());
            
            if (filePaths.size() == 1) {
                response.put("filePath", filePaths.get(0));
            } else {
                response.put("filePaths", filePaths);
            }
            
            if (selector != null && !selector.trim().isEmpty()) {
                response.put("type", "element");
                response.put("selector", selector);
            } else {
                response.put("type", "fullpage");
            }
        } catch (IOException e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
        }
        return response;
    }
}