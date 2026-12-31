// Run by a Multibranch Pipeline job. See "Jenkins CI" in README.md.
pipeline {
    agent any

    triggers {
        // Daily smoke + regression run on master. Pull requests are triggered by the multibranch job.
        cron(env.BRANCH_NAME == 'master' ? 'H 2 * * *' : '')
    }

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir() // remove reports left by the previous build
                checkout scm
            }
        }

        stage('Test') {
            when {
                anyOf {
                    branch 'master'                 // daily run and builds of master
                    branch 'develop'                // builds of develop
                    changeRequest target: 'master'  // pull requests into master
                    changeRequest target: 'develop' // pull requests into develop
                }
            }
            steps {
                script {
                    // The daily run adds regression; every other build runs smoke only.
                    def daily = currentBuild.getBuildCauses('hudson.triggers.TimerTrigger$TimerTriggerCause')
                    def groups = daily ? 'smoke,regression' : 'smoke'
                    def command = "mvn -B clean test -Dheadless=true \"-Dgroups=${groups}\""
                    if (isUnix()) {
                        sh command
                    } else {
                        bat command
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'Reports/**, allure-report/**, target/surefire-reports/**',
                             allowEmptyArchive: true
        }
    }
}
