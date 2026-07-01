// ─────────────────────────────────────────────────────────────────
// Jenkinsfile — PTV Appium Framework CI/CD Pipeline
//
// Stages:
//   1. Checkout code from Git
//   2. Start Appium server
//   3. Run smoke tests first (fast feedback)
//   4. Run full regression suite
//   5. Publish HTML report and screenshots
//   6. Notify team on failure
// ─────────────────────────────────────────────────────────────────

pipeline {
    agent any

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['smoke-suite.xml', 'regression-suite.xml'],
            description: 'Which suite to run'
        )
        string(
            name: 'DEVICE_NAME',
            defaultValue: 'Pixel 6',
            description: 'Target Android device name'
        )
        string(
            name: 'PLATFORM_VERSION',
            defaultValue: '13',
            description: 'Android platform version'
        )
    }

    environment {
        APPIUM_PORT = '4723'
        REPORT_DIR  = 'test-output/ExtentReports'
    }

    stages {

        stage('Checkout') {
            steps {
                echo '── Checking out code ──'
                checkout scm
            }
        }

        stage('Start Appium Server') {
            steps {
                echo '── Starting Appium server on port 4723 ──'
                sh '''
                    # Kill any existing Appium instance
                    pkill -f "appium" || true
                    sleep 2

                    # Start Appium in background
                    appium --port ${APPIUM_PORT} > appium.log 2>&1 &

                    # Wait for server to be ready
                    sleep 8

                    # Verify server is running
                    curl -s http://localhost:${APPIUM_PORT}/status | grep -q "ready" && \
                        echo "Appium server ready" || \
                        (echo "Appium server failed to start" && cat appium.log && exit 1)
                '''
            }
        }

        stage('Run Tests') {
            steps {
                echo "── Running suite: ${params.TEST_SUITE} ──"
                sh """
                    mvn clean test \\
                        -Dsuite=${params.TEST_SUITE} \\
                        -Ddevice.name="${params.DEVICE_NAME}" \\
                        -Dplatform.version=${params.PLATFORM_VERSION} \\
                        -Dappium.server.url=http://127.0.0.1:${APPIUM_PORT}
                """
            }
            post {
                always {
                    // Publish TestNG XML results
                    testNG reportFilenamePattern: '**/surefire-reports/testng-results.xml'
                }
            }
        }

        stage('Publish Reports') {
            steps {
                echo '── Publishing test reports ──'
            }
            post {
                always {
                    // Publish ExtentReports HTML
                    publishHTML(target: [
                        allowMissing         : true,
                        alwaysLinkToLastBuild: true,
                        keepAll              : true,
                        reportDir            : "${REPORT_DIR}",
                        reportFiles          : 'PTV_Test_Report.html',
                        reportName           : 'PTV Automation Report'
                    ])

                    // Archive screenshots
                    archiveArtifacts(
                        artifacts  : 'screenshots/**/*.png',
                        allowEmptyArchive: true
                    )

                    // Archive Appium log
                    archiveArtifacts(
                        artifacts  : 'appium.log',
                        allowEmptyArchive: true
                    )
                }
            }
        }
    }

    post {
        success {
            echo "✅ All tests passed!"
            // Add Slack/email notification here if needed
        }
        failure {
            echo "❌ Tests failed — check report and screenshots"
            // Example Slack notification:
            // slackSend channel: '#ptv-automation', color: 'danger',
            //   message: "PTV Tests FAILED on ${env.JOB_NAME} #${env.BUILD_NUMBER}"
        }
        always {
            // Stop Appium server
            sh 'pkill -f "appium" || true'
            echo '── Appium server stopped ──'
        }
    }
}
