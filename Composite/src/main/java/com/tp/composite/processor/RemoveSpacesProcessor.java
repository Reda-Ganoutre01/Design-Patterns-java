package com.tp.composite.processor;

import com.tp.composite.Processor;

/** Leaf : supprime tous les espaces de la chaîne. */
public class RemoveSpacesProcessor implements Processor {
    @Override
    public String process(String input) {
        return input.replaceAll("\\s+", "");
    }
}
