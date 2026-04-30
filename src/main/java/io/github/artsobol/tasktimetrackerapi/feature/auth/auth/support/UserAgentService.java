package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class UserAgentService {

    private static final Pattern BROWSER_PATTERN = Pattern.compile("(?:Firefox|Chrome|Safari|Edge|MSIE|Trident)(?:\\/([\\d.]+))?");
    private static final Pattern DEVICE_PATTERN = Pattern.compile("(?:Windows|Macintosh|Linux|iPhone|iPad|Android)");

    public DeviceInfo parse(String userAgentString) {
        if (userAgentString == null || userAgentString.isEmpty()) {
            return new DeviceInfo("Unknown", "Unknown", "Unknown");
        }

        String browser = extractBrowser(userAgentString);
        String browserVersion = extractBrowserVersion(userAgentString);
        String device = extractDevice(userAgentString);

        return new DeviceInfo(browser, browserVersion, device);
    }

    private String extractBrowser(String userAgent) {
        if (userAgent.contains("Firefox")) {
            return "Firefox";
        } else if (userAgent.contains("Chrome")) {
            return "Chrome";
        } else if (userAgent.contains("Safari")) {
            return "Safari";
        } else if (userAgent.contains("Edge")) {
            return "Edge";
        } else if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            return "Internet Explorer";
        } else {
            return "Unknown";
        }
    }

    private String extractBrowserVersion(String userAgent) {
        Matcher matcher = BROWSER_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return matcher.group(1) != null ? matcher.group(1) : "Unknown";
        }
        return "Unknown";
    }

    private String extractDevice(String userAgent) {
        if (userAgent.contains("iPhone")) {
            return "iPhone";
        } else if (userAgent.contains("iPad")) {
            return "iPad";
        } else if (userAgent.contains("Android")) {
            return "Android";
        } else if (userAgent.contains("Windows")) {
            return "Windows";
        } else if (userAgent.contains("Macintosh")) {
            return "Macintosh";
        } else if (userAgent.contains("Linux") && !userAgent.contains("Android")) {
            return "Linux";
        } else {
            return "Unknown";
        }
    }
}