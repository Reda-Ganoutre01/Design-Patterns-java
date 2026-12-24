package com.tp.composite.pipeline;

import com.tp.composite.Processor;
import com.tp.composite.processor.*;
import java.util.ArrayList;
import java.util.List;

/** Builder à API fluide : chaque méthode ajoute une étape et retourne this. */
public class EmailPipelineBuilder {
    private final List<Processor> steps = new ArrayList<>();

    public EmailPipelineBuilder notEmpty() {
        return add(new NotEmptyValidator());
    }

    public EmailPipelineBuilder trim() {
        return add(new TrimProcessor());
    }

    public EmailPipelineBuilder toLowercase() {
        return add(new LowercaseProcessor());
    }

    public EmailPipelineBuilder removeSpaces() {
        return add(new RemoveSpacesProcessor());
    }

    public EmailPipelineBuilder regex(String regex) {
        return add(new RegexValidator(regex));
    }

    public Processor build() {
        ProcessorPipeline pipeline = new ProcessorPipeline();
        steps.forEach(pipeline::add); // chaque build() crée un pipeline indépendant
        return pipeline;
    }

    private EmailPipelineBuilder add(Processor processor) {
        steps.add(processor);
        return this;
    }
}
