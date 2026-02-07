package com.cristiangomez.tema4maven;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        //Variables
        Scanner sc = new Scanner(System.in);
        final String TOKEN = "PEGA_AQUI_TU_TOKEN"; // El TOKEN no es necesario para interactuar con modelos locales
        String debate;
        int rondasDebate; //Variable para las el número de rondas del debate

        // Listas para almacenar el historial de mensajes de cada IA
        List<ChatMessage> historyA = new ArrayList<>();
        List<ChatMessage> historyB = new ArrayList<>();


        // Configuración del modelo A (A favor)
        var modelA = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1")
                .apiKey(TOKEN)
                .modelName("gemma:2b")
                .build();

        // Configuración del modelo B (B en contra)
        var modelB = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1")
                .apiKey(TOKEN)
                .modelName("llama3.1:8b")
                .timeout(java.time.Duration.ofMinutes(5)) // Configuro un timeout más largo para evitar interrupciones durante el debate
                .build();

        //Entrada de usuario
        System.out.print("Introduce el tema de debate para las IAs: ");
        debate = sc.nextLine();

        while (true) {
            try {
                System.out.print("Indica el número de rondas para el debate: ");
                rondasDebate = sc.nextInt();

                //Valido el número de rondas
                if (rondasDebate <= 0 || rondasDebate > 10) {
                    System.out.println("Error. El número de rondas debe ser entre 1 y 10.");
                    continue;
                }
                break;
            }catch (InputMismatchException e) {
                System.out.println("Error. Introduce un número entero");
            }finally {
                sc.nextLine();
            }
        }

        //Personalidad para la IA (A)
        String promptA = "Eres un experto A FAVOR del siguiente tema de debate. " +
                "Responde al siguiente debate en menos de 30 palabras: " +
                debate;

        //Personalidad para la IA (B)
        String promptB = "Eres un experto EN CONTRA del siguiente tema de debate. " +
                "Responde al siguiente debate en menos de 30 palabras: " +
                debate;

        // Agrego los mensajes iniciales al historial de cada IA
        historyA.add(new UserMessage(promptA));
        historyB.add(new UserMessage(promptB));

        //Muestro información del debate
        System.out.println("TEMA INICIAL: " + debate);
        System.out.println("--------------------------------");

        // BUCLE DEL DEBATE
        for (int i = 1; i <= rondasDebate; i++) {

            // Muestro el número de ronda y flujo del debate
            System.out.println("RONDA " + i);

            //TURNO A (A FAVOR)
            System.out.println("(A) pensando...");

            AiMessage respuestaA = modelA.chat(historyA).aiMessage();
            historyA.add(respuestaA);

            System.out.println("A FAVOR: " + respuestaA.text() + "\n");

            // TURNO B (EN CONTRA)
            System.out.println("(B) pensando...");

            // Obtener la última respuesta de A y añadirla al historial de B
            respuestaA = (AiMessage) historyA.get(historyA.size() - 1);
            historyB.add(new UserMessage("El otro debatiente dice: " + respuestaA.text()));

            AiMessage respuestaB = modelB.chat(historyB).aiMessage();
            historyB.add(respuestaB);

            System.out.println("EN CONTRA: " + respuestaB.text() + "\n");

            // Agrego la respuesta de B al historial de A para la siguiente ronda
            historyA.add(new UserMessage("El otro debatiente dice: " + respuestaB.text()));

        }
        sc.close(); // Cierro el Scanner al finalizar el debate
    }
}