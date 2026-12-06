package mobile.drivers;

public class DriverManagerFactory {

    public static DriverManager getManager(DeviceConfig config) {
        switch (config.getPlatform()) {
            case ANDROID:
                return new AndroidDriverManager(config);
            case IOS:
                return new IOSDriverManager(config);
            default:
                throw new IllegalArgumentException("Unsupported platform: " + config.getPlatform());
        }
    }
}
