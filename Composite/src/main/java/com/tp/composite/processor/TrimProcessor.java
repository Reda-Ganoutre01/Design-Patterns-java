package com.tp.composite.processor;

import com.tp.composite.Processor;

/** Leaf : supprime les espaces au début et à la fin. */
public class TrimProcessor implements Processor {
    @Override
    public String process(String input) {
        return input.strip();
    }
}
