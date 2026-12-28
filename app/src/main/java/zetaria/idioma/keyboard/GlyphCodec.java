package zetaria.idioma.keyboard;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** El orden de los glifos es exactamente el de Zetario 2.0. */
public final class GlyphCodec {
    public static final int BASE = 0xE000;
    public static final String[] ALPHABET = {
        "a","b","c","ch","d","e","f","g","h","i","j","k","l","ll","m","n","ñ",
        "o","p","q","r","s","t","u","v","w","x","y","z"
    };
    private static final Pattern WORD = Pattern.compile("[A-Za-zÑñ]+");
    private GlyphCodec() {}

    public static String glyph(int index) {
        if (index < 0 || index >= ALPHABET.length) throw new IllegalArgumentException("Índice");
        return String.valueOf((char)(BASE + index));
    }
    public static int index(String letter) {
        for (int i=0; i<ALPHABET.length; i++)
            if (ALPHABET[i].equals(letter.toLowerCase(Locale.ROOT))) return i;
        return -1;
    }
    public static boolean isNative(char c) {
        return c >= BASE && c < BASE + ALPHABET.length;
    }

    /** Convierte romanización; las palabras que empiezan en mayúscula reciben q muda. */
    public static String toNative(String text) {
        Matcher matcher = WORD.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String word = matcher.group();
            String lower = word.toLowerCase(Locale.ROOT);
            StringBuilder out = new StringBuilder();
            if (Character.isUpperCase(word.charAt(0))) out.append(glyph(index("q")));
            for (int i=0; i<lower.length();) {
                String pair = i+1<lower.length() ? lower.substring(i,i+2) : "";
                if (pair.equals("ch") || pair.equals("ll")) {
                    out.append(glyph(index(pair))); i+=2;
                } else {
                    int idx=index(lower.substring(i,i+1));
                    if (idx>=0) out.append(glyph(idx)); else out.append(lower.charAt(i));
                    i++;
                }
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(out.toString()));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /** q nativa al comienzo de palabra indica que el siguiente glifo inicia un nombre. */
    public static String toRoman(String text) {
        StringBuilder out = new StringBuilder();
        boolean name = false;
        boolean atStart = true;
        for (int i=0;i<text.length();i++) {
            char c=text.charAt(i);
            if (isNative(c)) {
                String letter=ALPHABET[c-BASE];
                if (atStart && letter.equals("q") && i+1<text.length() && isNative(text.charAt(i+1))) {
                    name=true; atStart=false; continue;
                }
                if (name) {
                    letter=letter.substring(0,1).toUpperCase(Locale.ROOT)+letter.substring(1);
                    name=false;
                }
                out.append(letter); atStart=false;
            } else {
                out.append(c);
                atStart=!Character.isLetterOrDigit(c);
                name=false;
            }
        }
        return out.toString();
    }
}
