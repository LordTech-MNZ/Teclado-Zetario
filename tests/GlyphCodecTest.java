package zetaria.idioma.keyboard;

public final class GlyphCodecTest {
    private static void eq(String actual,String expected) {
        if(!actual.equals(expected))throw new AssertionError("Esperado: "+expected+" recibido: "+actual);
    }
    public static void main(String[] args) {
        eq(String.valueOf(GlyphCodec.ALPHABET.length),"29");
        for(int i=0;i<29;i++) {
            eq(GlyphCodec.glyph(i),String.valueOf((char)(0xE000+i)));
            eq(String.valueOf(GlyphCodec.index(GlyphCodec.ALPHABET[i])),String.valueOf(i));
            eq(GlyphCodec.toNative(GlyphCodec.ALPHABET[i]),GlyphCodec.glyph(i));
            eq(GlyphCodec.toRoman(GlyphCodec.glyph(i)),GlyphCodec.ALPHABET[i]);
        }
        eq(GlyphCodec.toNative("ch ll ñ"),"\uE003 \uE00D \uE010");
        eq(GlyphCodec.toNative("Zetaria").substring(0,1),GlyphCodec.glyph(19));
        for(String word:new String[]{"Zetaria","Taro","mi tu kar","kase", "ch ll ñ", "Zetaria ru, kiri loriz.", "123 ¿?!"})
            eq(GlyphCodec.toRoman(GlyphCodec.toNative(word)),word);
        String mixed=GlyphCodec.glyph(0)+" "+GlyphCodec.glyph(13)+" hola";
        eq(GlyphCodec.toRoman(mixed),"a ll hola");
        eq(GlyphCodec.toNative(GlyphCodec.toNative("Zetaria")),GlyphCodec.toNative("Zetaria"));
        System.out.println("OK: 29 glifos, dígrafos, nombres, romanización y signos.");
    }
}
