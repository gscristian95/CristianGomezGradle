plugins {
    id("java")
    id("application")
}

group = "com.cristiangomez.tema4maven"
version = "0.0.1"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    //Establece versiones compatibles de todos los módulos de LangChain4j
    implementation(platform("dev.langchain4j:langchain4j-bom:1.10.0"))

    //Añade el módulo concreto que permite hablar con APIs tipo OpenAI y compatibles(Ollama)
    implementation("dev.langchain4j:langchain4j-open-ai")

    //Para visualizar logs y quitar el aviso de SLF4J(Logger básico para ver errores en consola)
    implementation("org.slf4j:slf4j-simple:2.0.9")

}

tasks.test {
    useJUnitPlatform()
}

// CONFIGURACIÓN DE LA APLICACIÓN
application {
    mainClass.set("com.cristiangomez.tema4maven.Main")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

//Tarea: ¿Esta Ollama vivo?
tasks.register<Exec>("ollamaVersion") {
    group = "ollama" //Esto agrupa la tarea en un carpeta visual en IntelliJ
    description = "Comprueba la versión de Ollama instalada"

    //Obtengo el nombre del sistema y lo paso a minús para evitar errores
    val os = System.getProperty("os.name").lowercase()

    if (os.contains("win")) {
        //Comando para Windows
        commandLine("cmd", "/c", "ollama", "--version")
    }else {
        //Comando Unix
        commandLine("ollama", "--version")
    }
}

//Tarea: ¿Hay modelos cargados?
tasks.register<Exec>("ollamaPs") {
    group = "ollama"
    description = "Muestra los modelos cargados"

    //Obtengo el nombre del sistema y lo paso a minús para evitar errores
    val os = System.getProperty("os.name").lowercase()

    if (os.contains("win")) {
        //Comando para Windows
        commandLine("cmd", "/c", "ollama", "ps")
    }else {
        //Comando Unix
        commandLine("ollama", "ps")
    }

    //Orden de ejecución
    mustRunAfter("ollamaVersion")
}

//Tarea: Dependencias entre tareas
tasks.register("llmInfo") {
    group = "ollama"
    description = "Ejecuta todos los comandos anteriores y finalmente imprime: \"Demo finalizada\""

    //Aqui le decimos que esta tarea "depende" de que se ejecuten las otras
    dependsOn("ollamaVersion" , "ollamaPs")

    //Acción final: Imprimir mensaje
    doLast {
        println("\nDemo finalizada")
    }
}

