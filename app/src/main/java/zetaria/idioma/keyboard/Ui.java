package zetaria.idioma.keyboard;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

final class Ui {
    static final int BG=0xff171122, PANEL=0xff2a203d, KEY=0xff38294d,
        GOLD=0xffefcc87, PURPLE=0xffc8a4f4, TEXT=0xfff8f0ff, MUTED=0xffc4b6d5;
    static final String PREFS="zetario_keyboard";
    static final String[] FONT_NAMES={"Digital","Monumental","Manuscrito"};
    static int dp(Context ctx,float n){return Math.round(n*ctx.getResources().getDisplayMetrics().density);}
    static GradientDrawable rounded(Context ctx,int fill,int radius){
        GradientDrawable bg=new GradientDrawable();bg.setColor(fill);bg.setCornerRadius(dp(ctx,radius));return bg;
    }
    static int fontIndex(Context ctx){
        int i=ctx.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getInt("font",0);
        return Math.max(0, Math.min(FONT_NAMES.length-1,i));
    }
    static Typeface font(Context ctx) {
        return Typeface.createFromAsset(ctx.getAssets(),"Zetario-"+FONT_NAMES[fontIndex(ctx)]+".ttf");
    }
}
