pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    parameters {
        string(name: 'PREPROD_HOST', defaultValue: '10.11.15.146', description: 'IP or hostname of the Pre-Production Ubuntu VM')
        string(name: 'PROD_HOST', defaultValue: '10.11.15.147', description: 'IP or hostname of the Production Ubuntu VM')
        string(name: 'SSH_USER', defaultValue: 'ubuntu', description: 'SSH username on Pre-Production and Production VMs')
        string(name: 'PREPROD_PORT', defaultValue: '8081', description: 'Exposed HTTP port on Pre-Production')
        string(name: 'PROD_PORT', defaultValue: '8081', description: 'Exposed HTTP port on Production')
        string(name: 'LOCUST_USERS', defaultValue: '20', description: 'Number of concurrent Locust users')
        string(name: 'LOCUST_SPAWN_RATE', defaultValue: '5', description: 'Locust user spawn rate per second')
        string(name: 'LOCUST_RUN_TIME', defaultValue: '30s', description: 'Duration of the Locust load test')
        string(name: 'LOAD_TEST_MAX_FAILURE_RATIO', defaultValue: '0.01', description: 'The load test fails if a larger share of requests fails (0.01 = 1 %)')
        string(name: 'LOAD_TEST_MAX_P95_MS', defaultValue: '1500', description: 'The load test fails if the 95th percentile response time is above this value, in milliseconds')
    }

    environment {
        IMAGE_NAME        = 'covoiturage-app'
        IMAGE_TAG         = "build-${env.BUILD_NUMBER}"
        SSH_CREDENTIAL_ID = 'remote-labz-ssh'
        PREPROD_DB_CREDENTIAL_ID = 'preprod-db-password'
        PROD_DB_CREDENTIAL_ID    = 'prod-db-password'
        LOAD_TEST_CREDENTIAL_ID  = 'load-test-password'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Unit Tests (Maven)') {
            steps {
                sh 'mvn -B clean test package'
            }
            post {
                always {
                    junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh """
                    docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest .
                """
            }
        }

        stage('Deploy to Pre-Production') {
            steps {
                withCredentials([
                    sshUserPrivateKey(credentialsId: "${SSH_CREDENTIAL_ID}", keyFileVariable: 'SSH_KEY_FILE', usernameVariable: 'CRED_USER'),
                    string(credentialsId: "${PREPROD_DB_CREDENTIAL_ID}", variable: 'DB_PASSWORD')
                ]) {
                    sh """
                        chmod +x deploy/deploy-remote.sh
                        TARGET_HOST="${params.PREPROD_HOST}" \\
                        TARGET_USER="\${CRED_USER:-${params.SSH_USER}}" \\
                        SSH_KEY="\${SSH_KEY_FILE}" \\
                        ENV_NAME="preprod" \\
                        IMAGE_NAME="${IMAGE_NAME}" \\
                        IMAGE_TAG="${IMAGE_TAG}" \\
                        APP_PORT="${params.PREPROD_PORT}" \\
                        DB_NAME="covoiturage_preprod" \\
                        DB_USER="covoiturage_user" \\
                        DEPLOY_DIR="/home/\${CRED_USER:-${params.SSH_USER}}/covoiturage-preprod" \\
                        ./deploy/deploy-remote.sh
                    """
                }
            }
        }

        stage('Functional Tests (Playwright)') {
            steps {
                sh """
                    mkdir -p reports/functional
                    chmod a+rwx reports/functional
                    docker build -t covoiturage-e2e:latest tests/functional
                    docker run --rm --network host \\
                        -e APP_BASE_URL="http://${params.PREPROD_HOST}:${params.PREPROD_PORT}/application" \\
                        -v "\${PWD}/reports/functional:/reports" \\
                        covoiturage-e2e:latest \\
                        --junitxml=/reports/junit-e2e.xml
                """
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'reports/functional/junit-e2e.xml'
                }
            }
        }

        stage('Deploy to Production') {
            steps {
                withCredentials([
                    sshUserPrivateKey(credentialsId: "${SSH_CREDENTIAL_ID}", keyFileVariable: 'SSH_KEY_FILE', usernameVariable: 'CRED_USER'),
                    string(credentialsId: "${PROD_DB_CREDENTIAL_ID}", variable: 'DB_PASSWORD')
                ]) {
                    sh """
                        chmod +x deploy/deploy-remote.sh
                        TARGET_HOST="${params.PROD_HOST}" \\
                        TARGET_USER="\${CRED_USER:-${params.SSH_USER}}" \\
                        SSH_KEY="\${SSH_KEY_FILE}" \\
                        ENV_NAME="prod" \\
                        IMAGE_NAME="${IMAGE_NAME}" \\
                        IMAGE_TAG="${IMAGE_TAG}" \\
                        APP_PORT="${params.PROD_PORT}" \\
                        DB_NAME="covoiturage_prod" \\
                        DB_USER="covoiturage_user" \\
                        DEPLOY_DIR="/home/\${CRED_USER:-${params.SSH_USER}}/covoiturage-prod" \\
                        ./deploy/deploy-remote.sh
                    """
                }
            }
        }

        stage('Load Tests (Locust)') {
            steps {
                withCredentials([string(credentialsId: "${LOAD_TEST_CREDENTIAL_ID}", variable: 'LOAD_TEST_PASSWORD')]) {
                    sh """
                        mkdir -p reports/load
                        chmod a+rwx reports/load
                        docker run --rm --network host \\
                            -e LOAD_TEST_PASSWORD \\
                            -e LOAD_TEST_MAX_FAILURE_RATIO="${params.LOAD_TEST_MAX_FAILURE_RATIO}" \\
                            -e LOAD_TEST_MAX_P95_MS="${params.LOAD_TEST_MAX_P95_MS}" \\
                            -v "\${PWD}/tests/load:/mnt/locust:ro" \\
                            -v "\${PWD}/reports/load:/reports" \\
                            locustio/locust:2.32.4 \\
                            -f /mnt/locust/locustfile.py \\
                            --headless \\
                            --host "http://${params.PROD_HOST}:${params.PROD_PORT}" \\
                            -u "${params.LOCUST_USERS}" \\
                            -r "${params.LOCUST_SPAWN_RATE}" \\
                            --run-time "${params.LOCUST_RUN_TIME}" \\
                            --csv=/reports/locust \\
                            --html=/reports/locust-report.html
                    """
                }
            }
            post {
                always {
                    catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
                        withCredentials([sshUserPrivateKey(credentialsId: "${SSH_CREDENTIAL_ID}", keyFileVariable: 'SSH_KEY_FILE', usernameVariable: 'CRED_USER')]) {
                            sh """
                                chmod +x tests/load/cleanup-prod-data.sh
                                TARGET_HOST="${params.PROD_HOST}" \\
                                TARGET_USER="\${CRED_USER:-${params.SSH_USER}}" \\
                                SSH_KEY="\${SSH_KEY_FILE}" \\
                                DEPLOY_DIR="/home/\${CRED_USER:-${params.SSH_USER}}/covoiturage-prod" \\
                                ./tests/load/cleanup-prod-data.sh
                            """
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/*.war, reports/**/*', allowEmptyArchive: true
        }
        cleanup {
            sh "docker image prune -f --filter 'until=24h' || true"
        }
    }
}
