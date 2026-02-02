package com.cristiangomez.tema4maven;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class Main {
    public static void main(String[] args) {
        //Variables
        final String TOKEN = "PEGA_AQUI_TU_TOKEN"; // El TOKEN no es necesario para interactuar con modelos locales
        String debate = "La integración de la IA en el trabajo";
        int rondasDebate = 3; //Variable para las el número de rondas del debate

        // Configuración del modelo (el mismo para los dos)
        var model = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1")
                .apiKey(TOKEN)
                .modelName("gemma:2b")
                .build();

        //Muestro información del debate
        System.out.println("TEMA INICIAL: " + debate);
        System.out.println("--------------------------------");

        // BUCLE DEL DEBATE
        for (int i = 1; i <= rondasDebate; i++) {

            //TURNO A (A FAVOR)
            System.out.println("(A) pensando...");

            // Personalidad para la IA (A)
            String promptA = "Eres un experto A FAVOR de la IA. " +
                    "Responde al siguiente debate en menos de 30 palabras: " +
                    debate;

            //chat() permite enviarle "órdenes" y devuelve un String con la respuesta
            String respuestaA = model.chat(promptA);

            System.out.println("A FAVOR: " + respuestaA + "\n");
            debate = respuestaA; // El debate ahora es lo que ha dicho A


            // TURNO B (EN CONTRA)
            System.out.println("(B) pensando...");

            // Personalidad para la IA (B)
            String promptB = "Eres un experto EN CONTRA de la IA. " +
                    "Critica el siguiente debate en menos de 30 palabras: " +
                    debate;

            //chat() permite enviarle "órdenes" y devuelve un String con la respuesta
            String respuestaB = model.chat(promptB);

            System.out.println("EN CONTRA: " + respuestaB + "\n");
            debate = respuestaB; // El tema ahora es lo que ha dicho B
        }
    }
}