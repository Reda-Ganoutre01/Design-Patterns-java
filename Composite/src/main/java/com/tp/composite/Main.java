package com.tp.composite;

import com.tp.composite.pipeline.EmailPipelineBuilder;

public class Main {
    public static void main(String[] args) {
        Processor pipeline = new EmailPipelineBuilder()
                .notEmpty()
                .trim()
                .toLowercase()
                .removeSpaces()
                .regex("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")
                .build();

        String result = pipeline.process(" TEST .email@ example.com ");
        System.out.println("Résultat : " + result);

        // Cas d'erreur
        String[] invalides = { null, "   ", "test.example.com" };
        for (String entree : invalides) {
            try {
                pipeline.process(entree);
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }
}
