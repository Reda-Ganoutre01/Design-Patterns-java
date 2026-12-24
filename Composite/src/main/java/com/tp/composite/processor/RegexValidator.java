package com.tp.composite.processor;

import com.tp.composite.Processor;
import java.util.regex.Pattern;

/** Leaf : valide la chaîne avec une expression régulière (casse ignorée). */
public class RegexValidator implements Processor {
    private final Pattern pattern;

    public RegexValidator(String regex) {
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    }

    @Override
    public String process(String input) {
        if (!pattern.matcher(input).matches()) {
            throw new IllegalArgumentException("Format invalide : " + input);
        }
        return input;
    }
}
