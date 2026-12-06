pipeline {
    agent { label 'android' }

    triggers {
        githubPush()
        cron('H 2 * * 1-5')
    }

    parameters {
        string(name: 'TEST_CLASS', defaultValue: '', description: 'Optional TestNG class, for example mobile.tests.ScheduleMeetingTest')
        string(name: 'RETRY_COUNT', defaultValue: '1', description: 'Number of retries per failed test (0-5)')
        booleanParam(name: 'FAIL_FAST', defaultValue: false, description: 'Stop the suite after the first failure')
    }

    options {
        timeout(time: 90, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        APP_USERNAME  = credentials('APP_USERNAME')
        APP_PASSWORD  = credentials('APP_PASSWORD')
        MMP_USERNAME  = credentials('MMP_USERNAME')
        MMP_PASSWORD  = credentials('MMP_PASSWORD')
        MMP_WEB_TOKEN = credentials('MMP_WEB_TOKEN')
        PLATFORM = 'android'
        APPIUM_AUTOSTART = 'auto'
        ANDROID_DEVICE_NAME = 'emulator-5554'
        ANDROID_APP_PACKAGE = 'com.leadliaison.captello'
        ANDROID_APP_ACTIVITY = '.MainActivity'
    }

    stages {
        stage('Checkout from GitHub') {
            steps {
                checkout scm
            }
        }

        stage('Validate build parameters') {
            steps {
                script {
                    if (!(params.RETRY_COUNT ==~ /^[0-5]$/)) {
                        error('RETRY_COUNT must be a single number from 0 to 5.')
                    }
                    if (params.TEST_CLASS?.trim() && !(params.TEST_CLASS.trim() ==~ /^[A-Za-z0-9_.$]+$/)) {
                        error('TEST_CLASS may contain only Java class name characters.')
                    }
                }
            }
        }

        stage('Check Android device') {
            steps {
                bat 'java -version'
                bat 'adb start-server'
                bat 'adb -s "%ANDROID_DEVICE_NAME%" wait-for-device'
                bat '''
                    @echo off
                    powershell -NoProfile -ExecutionPolicy Bypass -Command "$deadline=(Get-Date).AddMinutes(5); do { $boot=(adb -s $env:ANDROID_DEVICE_NAME shell getprop sys.boot_completed).Trim(); if ($boot -eq '1') { exit 0 }; Start-Sleep -Seconds 5 } while ((Get-Date) -lt $deadline); Write-Error 'Android device did not finish booting'; exit 1"
                '''
            }
        }

        stage('Compile') {
            steps {
                bat '.\\gradlew.bat compileTestJava --no-daemon --console=plain'
            }
        }

        stage('Run Android tests') {
            steps {
                bat 'if exist Test-Outputs\\target\\allure-results rmdir /s /q Test-Outputs\\target\\allure-results'
                script {
                    def args = "-DretryCount=${params.RETRY_COUNT}"
                    if (params.TEST_CLASS?.trim()) {
                        args += " --tests ${params.TEST_CLASS.trim()}"
                    }
                    if (params.FAIL_FAST) {
                        args += ' --fail-fast'
                    }
                    bat ".\\gradlew.bat clean test ${args} --no-daemon --console=plain"
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'build/test-results/test/*.xml', allowEmptyResults: true
            allure results: [[path: 'Test-Outputs/target/allure-results']]
            publishHTML(target: [
                reportName            : 'Test Dashboard',
                reportDir             : 'Test-Outputs/Dashboard',
                reportFiles           : 'index.html',
                keepAll               : true,
                alwaysLinkToLastBuild : true,
                allowMissing          : true
            ])
            archiveArtifacts artifacts: 'Test-Outputs/Bugs/**, screenshots/**, Test-Outputs/Logs/**',
                             allowEmptyArchive: true
            script {
                if (fileExists('Test-Outputs/Dashboard/summary.txt')) {
                    currentBuild.description = readFile('Test-Outputs/Dashboard/summary.txt').trim()
                }
                echo "Test dashboard: ${env.BUILD_URL}Test_20Dashboard/"
            }
        }
    }
}

