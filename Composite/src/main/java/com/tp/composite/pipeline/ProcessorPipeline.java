package com.tp.composite.pipeline;

import com.tp.composite.Processor;
import java.util.ArrayList;
import java.util.List;

/** Composite : c'est un Processor qui contient des Processor. */
public class ProcessorPipeline implements Processor {
    private final List<Processor> processors = new ArrayList<>();

    public void add(Processor processor) {
        processors.add(processor);
    }

    @Override
    public String process(String input) {
        String result = input;
        for (Processor processor : processors) {
            result = processor.process(result); // la sortie devient l'entrée suivante
        }
        return result;
    }
}
