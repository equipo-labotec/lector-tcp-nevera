pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                // Usar el checkout desde SCM configurado en Jenkins
                checkout scm

                // Imprimir la rama que se ha traído
                script {
                    def currentBranch = sh(script: 'git rev-parse --abbrev-ref HEAD', returnStdout: true).trim()
                    echo "Se ha traído la rama: ${currentBranch}"
                }
            }
        }

        stage('Prepare Environment') {
            steps {
                withCredentials([file(credentialsId: 'env-soyus-test', variable: 'SECRET_ENV_FILE')]) {
                    echo 'Copiando el archivo .env al workspace...'
                    sh 'ls -l $SECRET_ENV_FILE'  // Verifica que el archivo existe
                    // Cambiar permisos de lectura para el archivo .env
                    sh 'chmod +r $SECRET_ENV_FILE'
                    // Copiar el archivo .env al workspace
                    sh 'cp $SECRET_ENV_FILE $WORKSPACE/.env'
                    // Asegura que el archivo .env tenga permisos de lectura y escritura
                    sh 'chmod +rw $WORKSPACE/.env'
                }
            }
        }

        stage('Build') {
            steps {
                echo 'Dando permisos de ejecución a gradlew...'
                // Dar permisos de ejecución para gradlew
                sh 'chmod +x gradlew'
                echo 'Construyendo el proyecto con Gradle...'
                // Construir el proyecto con Gradle
                sh './gradlew build'
            }
        }

        stage('Deploy') {
            steps {
                script {
                    echo 'Desplegando el archivo JAR...'

                    // Buscar el archivo JAR generado en la carpeta build/libs
                     def jarFile = sh(script: 'find build/libs -name "tcp-Server*.jar" | head -n 1', returnStdout: true).trim()

                    if (jarFile) {
                        echo "Archivo JAR encontrado: ${jarFile}"

                        // Definir la ruta de destino en el servidor
                        def serverPath = "/home/root/spring-boot-apps/tcp-server/"

                        // Asegurarse de que la carpeta tenga los permisos correctos antes de copiar el archivo JAR
                        echo 'Dando permisos máximos a la carpeta de destino...'
                        sh "chmod -R 777 ${serverPath}"  // Dar permisos completos al directorio de destino

                        // Copiar el archivo JAR directamente a la ubicación en el servidor
                        echo 'Copiando el archivo JAR al servidor...'
                        sh "cp ${jarFile} ${serverPath}"

                        // Asegurarse de que el archivo JAR tenga permisos adecuados después de la copia
                        echo 'Dando permisos completos al archivo JAR copiado...'
                        sh "chmod 777 ${serverPath}/${jarFile.tokenize('/').last()}"  // Usando tokenización para obtener el nombre del archivo

                        // Reiniciar el servicio del servidor después de copiar el archivo JAR
                        echo 'Reiniciando el servicio en el servidor...'
                        sh "sudo systemctl restart tcp-server.service || (echo \"Restart failed!\"; sudo systemctl status tcp-server.service; sudo journalctl -xe)"
                    } else {
                        error "No se encontró el archivo JAR para desplegar."
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'El pipeline se ejecutó correctamente.'
        }
        failure {
            echo 'Hubo un error en la ejecución del pipeline.'
            script {
                // Capturar y mostrar el mensaje de error
                def errorMessage = currentBuild.currentResult == 'FAILURE' ? "Error en el pipeline: ${currentBuild.getBuildCauses('hudson.model.Cause$UserIdCause')[0]?.shortDescription}" : "Error desconocido."
                echo errorMessage

                // Obtener logs del servicio tcp-server
                echo 'Obteniendo logs del servicio tcp server...'
                sh "sudo journalctl -u tcp-server.service --no-pager > tcp-server.txt"

                // Obtener logs de Jenkins
                echo 'Obteniendo logs de Jenkins...'
                sh 'cat $WORKSPACE/logs/*.log > jenkins-logs.txt || echo "No se encontraron logs en el workspace."'

                // Archivar los logs para su revisión
                archiveArtifacts artifacts: '*.txt', allowEmptyArchive: true
            }
        }
    }
}