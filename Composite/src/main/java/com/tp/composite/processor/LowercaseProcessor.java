package com.tp.composite.processor;

import com.tp.composite.Processor;
import java.util.Locale;

/** Leaf : met la chaîne en minuscules. */
public class LowercaseProcessor implements Processor {
    @Override
    public String process(String input) {
        return input.toLowerCase(Locale.ROOT);
    }
}
