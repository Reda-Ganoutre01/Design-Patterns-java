package com.tp.composite.processor;

import com.tp.composite.Processor;

/** Leaf : refuse une chaîne null, vide ou composée d'espaces. */
public class NotEmptyValidator implements Processor {
    @Override
    public String process(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("La chaîne ne doit pas être vide");
        }
        return input;
    }
}
