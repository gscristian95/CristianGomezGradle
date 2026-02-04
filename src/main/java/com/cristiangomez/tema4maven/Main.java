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
        int rondasDebate = 0; //Variable para las el número de rondas del debate
        List<ChatMessage> history = new ArrayList<>();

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
                .build();

        //Entrada de usuario
        System.out.print("Introduce el tema de debate para las IAs: ");
        debate = sc.nextLine();

        while (true) {
            try {
                System.out.print("Indica el número de rondas para el debate: ");
                rondasDebate = sc.nextInt();
                break;
            }catch (InputMismatchException e) {
                System.out.println("Error. Introduce un número entero");
            }finally {
                sc.nextLine();
            }
        }



        //Muestro información del debate
        System.out.println("TEMA INICIAL: " + debate);
        System.out.println("--------------------------------");

        // BUCLE DEL DEBATE
        for (int i = 1; i <= rondasDebate; i++) {

            //TURNO A (A FAVOR)
            System.out.println("(A) pensando...");

            // Personalidad para la IA (A)
            String promptA = "Eres un experto A FAVOR del siguiente tema de debate. " +
                    "Responde al siguiente debate en menos de 30 palabras: " +
                    debate;

            history.add(new UserMessage(promptA));
            AiMessage respuesta = modelA.chat(history).aiMessage();
            history.add(respuesta);

            System.out.println("A FAVOR: " + respuesta.text() + "\n");

            // TURNO B (EN CONTRA)
            System.out.println("(B) pensando...");

            // Personalidad para la IA (B)
            String promptB = "Eres un experto EN CONTRA del siguiente tema de debate. " +
                    "Critica el siguiente debate en menos de 30 palabras: " +
                    debate;

            history.add(new UserMessage(promptB));
            respuesta = modelB.chat(history).aiMessage();
            history.add(respuesta);

            System.out.println("EN CONTRA: " + respuesta.text() + "\n");

        }
    }
}