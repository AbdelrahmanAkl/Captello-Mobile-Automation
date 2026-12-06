pipeline {
    agent { label 'android' }

    parameters {
        string(name: 'TEST_CLASS', defaultValue: '', description: 'e.g. mobile.tests.ScheduleMeetingTest (empty = full suite)')
        string(name: 'RETRY_COUNT', defaultValue: '1', description: 'Retries per failed test')
        booleanParam(name: 'FAIL_FAST', defaultValue: false, description: 'Stop at the first failure')
    }

    triggers { cron('H 2 * * 1-5') }

    options {
        timeout(time: 90, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
        disableConcurrentBuilds()
    }

    environment {
        APP_USERNAME  = credentials('APP_USERNAME')
        APP_PASSWORD  = credentials('APP_PASSWORD')
        MMP_USERNAME  = credentials('MMP_USERNAME')
        MMP_PASSWORD  = credentials('MMP_PASSWORD')
        MMP_WEB_TOKEN = credentials('MMP_WEB_TOKEN')
        ANDROID_DEVICE_NAME  = 'emulator-5554'
        ANDROID_APP_PACKAGE  = 'com.leadliaison.captello'
        ANDROID_APP_ACTIVITY = '.MainActivity'
    }

    stages {
        stage('Check device') {
            steps {
                bat 'adb devices'
                bat 'adb -s %ANDROID_DEVICE_NAME% shell getprop sys.boot_completed | findstr 1'
            }
        }
        stage('Run tests') {
            steps {
                bat 'if exist Test-Outputs\\target\\allure-results rmdir /s /q Test-Outputs\\target\\allure-results'
                script {
                    def args = "-DretryCount=${params.RETRY_COUNT}"
                    if (params.TEST_CLASS?.trim()) { args += " --tests ${params.TEST_CLASS.trim()}" }
                    if (params.FAIL_FAST) { args += ' --fail-fast' }
                    bat ".\\gradlew.bat test ${args} --no-daemon --console=plain"
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'build/test-results/test/*.xml', allowEmptyResults: true
            allure results: [[path: 'Test-Outputs/target/allure-results']]
            publishHTML(target: [
                reportName           : 'Test Dashboard',
                reportDir            : 'Test-Outputs/Dashboard',
                reportFiles          : 'index.html',
                keepAll              : true,
                alwaysLinkToLastBuild: true,
                allowMissing         : true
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
