package com.businessanalysis.service;

// 使用 Playwright 進行截圖
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.springframework.stereotype.Service;

// 存儲截圖到本地文件系統
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// 處理異常
import java.io.IOException;

// 日誌記錄
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 服務類別，負責截圖功能
@Service
public class ScreenshotService {
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotService.class);

    // 方法：對指定 URL 進行截圖，並保存到本地文件系統
    // 返回檔案路徑列表（如果有多個匹配元素，會截取多張圖片）
    public List<String> captureScreenshot(String url, String cssSelector) throws IOException {
        List<String> filePaths = new ArrayList<>();
        
        // 使用 Playwright 進行截圖
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1920, 1080)
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"));
            Page page = context.newPage();
            
            // 設定較長的超時時間和導航選項
            page.setDefaultTimeout(60000); // 60秒超時
            logger.info("Navigating to URL: {}", url);
            page.navigate(url, new Page.NavigateOptions().setTimeout(60000));

            // 使用較寬鬆的等待策略
            try {
                page.waitForLoadState(LoadState.DOMCONTENTLOADED, new Page.WaitForLoadStateOptions().setTimeout(10000));
                logger.info("Page DOM content loaded");
            } catch (Exception e) {
                logger.warn("DOM content load timeout, continuing anyway...");
            }

            // 隱藏常見的 header 元素（避免干擾截圖）
            try {
                page.evaluate("() => {" +
                    "const selectors = ['header', '.header', '#header', 'nav', '.navbar', '.nav-bar', '.top-bar'];" +
                    "selectors.forEach(sel => {" +
                    "  const elements = document.querySelectorAll(sel);" +
                    "  elements.forEach(el => el.style.display = 'none');" +
                    "});" +
                    "}");
                logger.info("Hidden header elements");
            } catch (Exception e) {
                logger.warn("Failed to hide headers: {}", e.getMessage());
            }

            // 確保目錄存在
            Files.createDirectories(Paths.get("screenshots"));

            // 如果指定 cssSelector，截取特定元素；否則截取整個頁面
            if (cssSelector != null && !cssSelector.trim().isEmpty()) {
                // 智能處理選擇器：如果不是以 . # [ 開頭，自動加上 .
                String selector = cssSelector;
                if (!selector.startsWith(".") && !selector.startsWith("#") && !selector.startsWith("[")) {
                    selector = "." + selector;
                }
                
                logger.info("Looking for elements with selector: {}", selector);
                
                // 先檢查元素是否存在
                try {
                    Locator elements = page.locator(selector);
                    int count = elements.count();
                    
                    if (count > 0) {
                        logger.info("Found {} matching element(s)", count);
                        
                        // 對每個匹配的元素進行截圖
                        for (int i = 0; i < count; i++) {
                            try {
                                Locator element = elements.nth(i);
                                element.waitFor(new Locator.WaitForOptions().setTimeout(10000));
                                
                                // 生成唯一的文件名（如果有多個元素，加上索引）
                                String fileName;
                                if (count > 1) {
                                    fileName = "screenshot_" + UUID.randomUUID() + "_" + (i + 1) + "_of_" + count + ".png";
                                } else {
                                    fileName = "screenshot_" + UUID.randomUUID() + ".png";
                                }
                                String filePath = "screenshots/" + fileName;
                                
                                element.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get(filePath)).setTimeout(30000));
                                filePaths.add(filePath);
                                logger.info("Screenshot {}/{} of element '{}' saved to: {}", i + 1, count, selector, filePath);
                            } catch (Exception e) {
                                logger.warn("Failed to screenshot element {} of {}: {}", i + 1, count, e.getMessage());
                            }
                        }
                    } else {
                        // 如果找不到元素，改為截取整頁
                        logger.warn("Element '{}' not found, capturing full page instead", selector);
                        String fileName = "screenshot_" + UUID.randomUUID() + ".png";
                        String filePath = "screenshots/" + fileName;
                        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(filePath)).setFullPage(true).setTimeout(30000));
                        filePaths.add(filePath);
                        logger.info("Full page screenshot saved to: {}", filePath);
                    }
                } catch (Exception e) {
                    // 元素找不到或超時，改為截取整頁
                    logger.warn("Failed to locate element '{}': {}. Capturing full page instead.", selector, e.getMessage());
                    String fileName = "screenshot_" + UUID.randomUUID() + ".png";
                    String filePath = "screenshots/" + fileName;
                    page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(filePath)).setFullPage(true).setTimeout(30000));
                    filePaths.add(filePath);
                    logger.info("Full page screenshot saved to: {}", filePath);
                }
            } else {
                // 沒有指定 selector，截取整個頁面
                String fileName = "screenshot_" + UUID.randomUUID() + ".png";
                String filePath = "screenshots/" + fileName;
                page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(filePath)).setFullPage(true).setTimeout(30000));
                filePaths.add(filePath);
                logger.info("Full page screenshot saved to: {}", filePath);
            }

            return filePaths;
        } catch (Exception e) {
            logger.error("Error capturing screenshot for URL: " + url, e);
            throw new IOException("Failed to capture screenshot: " + e.getMessage(), e);
        }
    }
}
