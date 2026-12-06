# Captello Mobile Automation

Appium end-to-end automation for the Meeting Management Platform (MMP) workflows in the Captello mobile app. The suite drives native app screens and embedded WebView screens, and uses the Meeting Platform API to prepare test data and inspect configuration.

## Technology

- Java 21 and Gradle
- Appium Java Client 9 with UiAutomator2 for Android and XCUITest for iOS
- TestNG, REST Assured, and Allure
- Android and iOS device configuration, retry handling, screenshots, video, and failure evidence

## Coverage

The TestNG suite covers Captello sign-in, lead capture, scheduling a meeting, finding meetings by attendee email, checking in an attendee, scheduling from the instance calendar, editing meeting details, and viewing meetings by status. API probe tests check the supporting Meeting Platform endpoints without launching a device.

Tests generate unique lead and meeting data. They use APIs to read instance settings, meeting types, approvals, and available time slots; meeting creation and editing are performed through the app.

## Requirements

- Java 21
- Android: Android SDK, `adb`, an emulator or device, Node.js, Appium 2, and the UiAutomator2 driver
- iOS: macOS, Xcode, an iOS simulator or device, Node.js, Appium 2, and the XCUITest driver
- A Captello test account and access to an MMP instance for end-to-end tests

Install Appium and the platform driver you need:

```sh
npm install --global appium
appium driver install uiautomator2
# On macOS for iOS:
appium driver install xcuitest
```

## Setup

1. Clone the repository and copy `.env.example` to `.env`.
2. Add test credentials and device settings to `.env`. The `.env` file is ignored by Git.
3. Provide a Captello app build in `apps/`, or configure the tests to launch an app already installed on the device.
4. Start an emulator/device and verify Android devices with `adb devices`.

Example Android configuration:

```dotenv
PLATFORM=android
APPIUM_URL=http://127.0.0.1:4723
APPIUM_AUTOSTART=auto
ANDROID_DEVICE_NAME=emulator-5554
ANDROID_APP_PATH=apps/captello.apk
APP_USERNAME=
APP_PASSWORD=
MMP_USERNAME=
MMP_PASSWORD=
MMP_WEB_TOKEN=
```

Use your organization's approved test credentials. Never commit real credentials, app signing keys, or production tokens. For CI, configure secrets in the CI provider's credential store.

## Run tests

On Windows:

```powershell
.\gradlew.bat test
```

On macOS or Linux:

```sh
./gradlew test
```

Appium starts automatically when `APPIUM_AUTOSTART=auto`. To use a separately managed Appium server, set `APPIUM_AUTOSTART=false`.

Useful commands:

```sh
# Run one test class
./gradlew test --tests mobile.tests.ScheduleMeetingTest

# Run API probes only (no mobile device required)
./gradlew test -PsuiteXml=src/test/api_probe.xml

# Run the sample parallel-device suite (adjust devices and ports first)
./gradlew test -PsuiteXml=src/test/parallel_devices.xml

# Disable retries and video recording for a run
./gradlew test -DretryCount=0 -DrecordVideo=false

# Generate an Allure report from the collected results
./gradlew allureReport
```

Gradle properties can override `.env` values, for example `-Dplatform=ios`, `-DdeviceName=emulator-5556`, or `-DappiumAutostart=false`. TestNG XML parameters can set platform and device-specific capabilities for a suite.

## Configuration

See `.env.example` for the complete list of supported settings, including platform, Appium server, device identifiers, app path/package, retries, video recording, Captello credentials, and MMP API credentials. Set only the credentials needed by the selected tests.

## Reports and evidence

After a test run, Gradle creates a local dashboard at `Test-Outputs/Dashboard/index.html`. Allure result files, JUnit XML, screenshots, videos, logs, and bug evidence are generated locally under `Test-Outputs/`, `build/`, and `screenshots/`; these outputs are excluded from Git.

## Project structure

```text
src/main/java/api/             Meeting Platform API client, endpoints, and response models
src/main/java/mobile/drivers/  Appium server and Android/iOS driver setup
src/main/java/mobile/actions/  Reusable app, gesture, element, and context actions
src/main/java/mobile/pages/    Native and WebView page objects
src/main/java/listeners/       Retry and failure-evidence listeners
src/main/java/utilities/       Configuration, logging, screenshots, video, and reports
src/test/java/mobile/tests/    TestNG test cases and shared fixtures
src/test/run_tests.xml         Main end-to-end suite
src/test/api_probe.xml         API-only probe suite
gradle/dashboard.gradle        HTML test-dashboard generation
Jenkinsfile                    Jenkins pipeline example
```

## CI

The repository includes a Bitbucket Pipeline for compilation and Android tests on a self-hosted runner, plus a Jenkins pipeline example. Configure test credentials as secured CI variables/credentials and provide a runner with the required SDK, Appium setup, and device. Do not add secrets to pipeline files.

## Security

- Keep `.env`, local IDE/SDK configuration, app binaries, and generated test artifacts out of commits.
- Use `.env.example` only for blank fields and safe defaults.
- If a credential is accidentally committed, revoke or rotate it; deleting the file in a later commit does not remove it from Git history.


