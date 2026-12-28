package zetaria.idioma.keyboard;

import android.content.Context;
import android.graphics.Typeface;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** IME local: solo escribe en la conexión de entrada activa. No registra ni envía texto. */
public class ZetarioIME extends InputMethodService {
    private LinearLayout root;
    private Typeface glyphFont;
    private boolean nativeMode=true, shift=false, symbols=false, password=false;

    @Override public boolean onEvaluateFullscreenMode(){ return false; }

    @Override public View onCreateInputView(){
        root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(5),dp(4),dp(5),dp(4));
        root.setBackgroundColor(Ui.BG);
        loadPreferences();
        render();
        return root;
    }

    @Override public void onStartInputView(EditorInfo info, boolean restarting){
        super.onStartInputView(info,restarting);
        int type=info.inputType;
        int variation=type & InputType.TYPE_MASK_VARIATION;
        int cls=type & InputType.TYPE_MASK_CLASS;
        password=(cls==InputType.TYPE_CLASS_TEXT && (variation==InputType.TYPE_TEXT_VARIATION_PASSWORD
            || variation==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            || variation==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
            || (cls==InputType.TYPE_CLASS_NUMBER && variation==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        loadPreferences();
        if(password)nativeMode=false;
        symbols=cls==InputType.TYPE_CLASS_NUMBER || cls==InputType.TYPE_CLASS_PHONE;
        shift=false;
        render();
    }

    private void loadPreferences(){
        nativeMode=getSharedPreferences(Ui.PREFS, MODE_PRIVATE).getBoolean("nativeMode",true);
        glyphFont=Ui.font(this);
    }
    private int dp(float n){return Ui.dp(this,n);}
    private void commit(String s){
        InputConnection c=getCurrentInputConnection();
        if(c!=null)c.commitText(s,1);
    }
    private void delete(){
        InputConnection c=getCurrentInputConnection();
        if(c==null)return;
        CharSequence selected=c.getSelectedText(0);
        if(selected!=null&&selected.length()>0)c.commitText("",1);
        else if(Build.VERSION.SDK_INT>=24){
            if(!c.deleteSurroundingTextInCodePoints(1,0))c.deleteSurroundingText(1,0);
        }else c.deleteSurroundingText(1,0);
    }
    private void enter(){
        EditorInfo info=getCurrentInputEditorInfo();
        InputConnection c=getCurrentInputConnection();
        if(c==null)return;
        int action=info==null?EditorInfo.IME_ACTION_NONE:info.imeOptions&EditorInfo.IME_MASK_ACTION;
        if(info!=null && (info.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0
            && action!=EditorInfo.IME_ACTION_NONE && action!=EditorInfo.IME_ACTION_UNSPECIFIED){
            if(c.performEditorAction(action))return;
        }
        if(!c.commitText("\n",1))sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
    }
    private void toggleMode(){
        if(password){nativeMode=false;render();return;}
        nativeMode=!nativeMode;shift=false;
        getSharedPreferences(Ui.PREFS, MODE_PRIVATE).edit().putBoolean("nativeMode",nativeMode).apply();
        render();
    }
    private void typeGlyph(int idx){
        String letter=GlyphCodec.ALPHABET[idx];
        if(nativeMode)commit(GlyphCodec.glyph(idx));
        else if(shift)commit(letter.substring(0,1).toUpperCase(Locale.ROOT)+letter.substring(1));
        else commit(letter);
        if(shift){shift=false;render();}
    }
    private TextView text(String value,int size,int color){
        TextView t=new TextView(this);
        t.setText(value);t.setTextColor(color);t.setTextSize(size);
        t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);return t;
    }
    private LinearLayout row(){
        LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);return r;
    }
    private LinearLayout.LayoutParams weight(float value,int height){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(height),value);
        p.setMargins(dp(2),dp(2),dp(2),dp(2));return p;
    }
    private void control(LinearLayout row,String label,int color,float w,Runnable action){
        TextView k=text(label,13,Ui.TEXT);
        k.setBackground(Ui.rounded(this,color,9));
        k.setClickable(true);k.setFocusable(true);
        k.setContentDescription(label);
        k.setOnClickListener(v->action.run());row.addView(k,weight(w,42));
    }
    private void render(){
        if(root==null)return;
        root.removeAllViews();
        boolean landscape=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int keyHeight=landscape?39:50;
        LinearLayout top=row();
        TextView status=text(password?"LAT • campo protegido":(nativeMode?"ZET • glifos":"LAT • romanización"),13,Ui.GOLD);
        status.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        top.addView(status,new LinearLayout.LayoutParams(0,dp(32),1));
        TextView toggle=text(nativeMode?"Cambiar a LAT":"Cambiar a ZET",12,Ui.PURPLE);
        toggle.setPadding(dp(8),0,dp(8),0);
        toggle.setOnClickListener(v->toggleMode());
        top.addView(toggle,new LinearLayout.LayoutParams(-2,dp(32)));
        root.addView(top);
        if(symbols){
            String[] chars={"1","2","3","4","5","6","7","8","9","0",".",",","?","!","¿","¡",":",";","-","_","(",")","/","@","#","'","\"","&","+","="};
            for(int start=0;start<chars.length;start+=6){
                LinearLayout r=row();
                for(int i=start;i<Math.min(start+6,chars.length);i++){
                    String ch=chars[i];control(r,ch,Ui.KEY,1,()->commit(ch));
                }root.addView(r);
            }
        }else{
            for(int start=0;start<GlyphCodec.ALPHABET.length;start+=6){
                LinearLayout r=row();
                for(int i=start;i<Math.min(start+6,GlyphCodec.ALPHABET.length);i++){
                    final int idx=i;String letter=GlyphCodec.ALPHABET[i];
                    LinearLayout key=new LinearLayout(this);
                    key.setOrientation(LinearLayout.VERTICAL);key.setGravity(Gravity.CENTER);
                    key.setBackground(Ui.rounded(this,Ui.KEY,8));key.setClickable(true);key.setFocusable(true);
                    TextView gl=text(GlyphCodec.glyph(i),landscape?21:27,Ui.GOLD);
                    gl.setTypeface(glyphFont);key.addView(gl,new LinearLayout.LayoutParams(-1,0,1));
                    TextView latin=text(shift&&!nativeMode?letter.toUpperCase(Locale.ROOT):letter,11,Ui.MUTED);
                    key.addView(latin,new LinearLayout.LayoutParams(-1,dp(landscape?12:15)));
                    key.setContentDescription("Letra "+letter);
                    key.setOnClickListener(v->typeGlyph(idx));
                    r.addView(key,weight(1,keyHeight));
                }
                root.addView(r);
            }
        }
        LinearLayout controls=row();
        control(controls,symbols?"ABC":"123",Ui.PANEL,0.9f,()->{symbols=!symbols;render();});
        control(controls,nativeMode?"Nombre":(shift?"MAYÚS":"Mayús"),Ui.PANEL,1.25f,()->{
            if(nativeMode)commit(GlyphCodec.glyph(GlyphCodec.index("q")));
            else {shift=!shift;render();}
        });
        control(controls,"Espacio",Ui.KEY,2.05f,()->commit(" "));
        control(controls,"⌫",Ui.PANEL,0.8f,this::delete);
        control(controls,"↵",0xff684c8e,0.8f,this::enter);
        control(controls,"🌐",Ui.PANEL,0.8f,()->{
            InputMethodManager im=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if(im!=null)im.showInputMethodPicker();
        });
        root.addView(controls);
    }
}
