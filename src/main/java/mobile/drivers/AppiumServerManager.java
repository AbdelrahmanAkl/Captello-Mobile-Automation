package mobile.drivers;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import utilities.ConfigUtils;
import utilities.logsUtils;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class AppiumServerManager {

    private static AppiumDriverLocalService service;

    private AppiumServerManager() {
    }

    public static synchronized void startIfNeeded() {
        String mode = ConfigUtils.getAppiumAutostart().toLowerCase();
        if ("false".equals(mode)) {
            return;
        }
        if (service != null) {
            if (service.isRunning()) {
                return;
            }
            logsUtils.warn("The Appium server started for this run has stopped - starting a new one");
            service = null;
        }

        URI uri = URI.create(ConfigUtils.getAppiumUrl());
        String host = uri.getHost();
        int port = uri.getPort() == -1 ? 4723 : uri.getPort();
        boolean local = "127.0.0.1".equals(host) || "localhost".equalsIgnoreCase(host) || "0.0.0.0".equals(host);

        if ("auto".equals(mode)) {
            if (!local) {
                logsUtils.info("Remote Appium server " + uri + " - not starting a local one");
                return;
            }
            if (isReady(uri)) {
                logsUtils.info("Appium already running on " + host + ":" + port);
                return;
            }
            if (isListening(host, port)) {
                logsUtils.warn("Port " + port + " is taken by an Appium server that isn't answering - waiting for it to go");
                waitForPortToFree(host, port, Duration.ofSeconds(15));
            }
        }

        File logFile = new File("Test-Outputs/Logs/appium-server.log");
        logFile.getParentFile().mkdirs();

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withIPAddress(host)
                .usingPort(port)
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "uiautomator2:chromedriver_autodownload")
                .withArgument(GeneralServerFlag.LOG_LEVEL, "info")
                .withLogFile(logFile)
                .withTimeout(Duration.ofSeconds(60));
        String basePath = uri.getPath();
        if (basePath != null && !basePath.isBlank() && !"/".equals(basePath)) {
            builder.withArgument(GeneralServerFlag.BASEPATH, basePath);
        }

        service = AppiumDriverLocalService.buildService(builder);
        logsUtils.info("Starting Appium server on " + host + ":" + port + " (log: " + logFile.getPath() + ")");
        try {
            service.start();
        } catch (RuntimeException e) {
            service.stop();
            service = null;
            throw e;
        }
    }

    public static synchronized void stop() {
        if (service != null) {
            logsUtils.info("Stopping Appium server");
            service.stop();
            service = null;
        }
    }

    private static boolean isReady(URI appiumUrl) {
        String base = appiumUrl.toString().replaceAll("/+$", "");
        try {
            HttpResponse<Void> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()
                    .send(HttpRequest.newBuilder(URI.create(base + "/status")).timeout(Duration.ofSeconds(3)).GET().build(),
                            HttpResponse.BodyHandlers.discarding());
            return response.statusCode() == 200;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void waitForPortToFree(String host, int port, Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (isListening(host, port) && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static boolean isListening(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 500);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
