package zetaria.idioma.keyboard;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final int SAVE_IMAGE=42;
    private static final String SAMPLE="Zetaria min da tere sar";
    private TextView enabledStatus, roman, preview;
    private EditText editor;
    private String pendingNative;
    private Typeface currentFont;
    private LinearLayout body;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        currentFont=Ui.font(this);
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.BG);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18),dp(18),dp(18),dp(24));
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35){
            scroll.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
                return insets;
            });
        }
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=text(GlyphCodec.glyph(0),40,Ui.GOLD);
        mark.setTypeface(currentFont);mark.setGravity(Gravity.CENTER);
        mark.setBackground(Ui.rounded(this,Ui.PANEL,16));
        header.addView(mark,new LinearLayout.LayoutParams(dp(58),dp(58)));
        LinearLayout titles=new LinearLayout(this);titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.leftMargin=dp(12);
        titles.addView(text("Teclado Zetario",25,Ui.TEXT));
        titles.addView(text("29 signos · Escritura sin conexión",13,Ui.MUTED));
        header.addView(titles,tp);body.addView(header);
        LinearLayout setup=panel();
        setup.addView(text("Configurar teclado",19,Ui.TEXT));
        enabledStatus=text("",14,Ui.GOLD);setup.addView(enabledStatus);
        TextView enable=button("1. Activar en ajustes",true,()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        setup.addView(enable,fullButton());
        setup.addView(button("2. Elegir Teclado Zetario",false,()->{
            InputMethodManager manager=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if(manager!=null)manager.showInputMethodPicker();
        }),fullButton());
        setup.addView(text("LAT escribe letras latinas. ZET escribe tus glifos Unicode privados. Las otras apps necesitan la fuente Zetario para mostrarlos.",13,Ui.MUTED));
        addPanel(setup);

        LinearLayout style=panel();
        style.addView(text("Estilo de los glifos",18,Ui.TEXT));
        Spinner spinner=new Spinner(this);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,Ui.FONT_NAMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);spinner.setSelection(Ui.fontIndex(this));
        style.addView(spinner,new LinearLayout.LayoutParams(-1,dp(52)));
        style.addView(text("Se aplica al cuaderno y al teclado cuando se vuelve a abrir.",13,Ui.MUTED));
        addPanel(style);

        LinearLayout notebook=panel();
        notebook.addView(text("Cuaderno de escritura",19,Ui.TEXT));
        notebook.addView(text("Pulsa el campo y usa el teclado. Puedes escribir en LAT o ZET; la vista previa convierte a glifos.",14,Ui.MUTED));
        editor=new EditText(this);
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editor.setSingleLine(false);editor.setMinLines(3);editor.setMaxLines(6);
        editor.setTextColor(Ui.TEXT);editor.setTextSize(25);editor.setTypeface(currentFont);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setPadding(dp(12),dp(12),dp(12),dp(12));
        editor.setBackground(Ui.rounded(this,Ui.BG,10));
        String original=state==null?SAMPLE:state.getString("text",SAMPLE);
        editor.setText(original);editor.setSelection(editor.length());
        LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(10);
        notebook.addView(editor,ep);
        notebook.addView(text("Romanización",13,Ui.MUTED));
        roman=text("",17,Ui.TEXT);notebook.addView(roman);
        notebook.addView(text("Vista previa nativa",13,Ui.MUTED));
        preview=text("",31,Ui.GOLD);preview.setTypeface(currentFont);
        preview.setPadding(dp(12),dp(12),dp(12),dp(12));
        preview.setBackground(Ui.rounded(this,Ui.BG,10));
        notebook.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        notebook.addView(button("Copiar glifos (ZET)",true,()->copy(nativeText(),"Glifos copiados")),fullButton());
        notebook.addView(button("Copiar romanización (LAT)",false,()->copy(GlyphCodec.toRoman(editor.getText().toString()),"Romanización copiada")),fullButton());
        notebook.addView(button("Guardar escritura como PNG",false,this::chooseImage),fullButton());
        notebook.addView(button("Limpiar cuaderno",false,()->editor.setText("")),fullButton());
        notebook.addView(text("Para WhatsApp y otras apps sin fuente zetaria, guarda y comparte la imagen PNG.",13,Ui.MUTED));
        addPanel(notebook);
        TextView foot=text("Privacidad: no requiere Internet, no registra pulsaciones y no guarda el contenido del cuaderno como historial.",12,Ui.MUTED);
        body.addView(foot);

        editor.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){refreshPreview();}
            public void afterTextChanged(Editable e){}
        });
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View v,int position,long id){
                getSharedPreferences(Ui.PREFS,MODE_PRIVATE).edit().putInt("font",position).apply();
                currentFont=Ui.font(MainActivity.this);
                editor.setTypeface(currentFont);preview.setTypeface(currentFont);mark.setTypeface(currentFont);
            }
            public void onNothingSelected(AdapterView<?> p){}
        });
        pendingNative=state==null?null:state.getString("pendingNative");
        refreshPreview();
        body.setFocusableInTouchMode(true);body.requestFocus();
    }

    @Override protected void onResume(){super.onResume();refreshStatus();}
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        if(editor!=null)out.putString("text",editor.getText().toString());
        out.putString("pendingNative",pendingNative);
    }
    private void refreshStatus(){
        if(enabledStatus==null)return;
        InputMethodManager manager=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
        boolean enabled=false;
        if(manager!=null)for(InputMethodInfo info:manager.getEnabledInputMethodList())
            if(getPackageName().equals(info.getPackageName())){enabled=true;break;}
        enabledStatus.setText(enabled?"✓ Teclado habilitado; puedes seleccionarlo.":"Teclado pendiente de habilitar.");
    }
    private int dp(float n){return Ui.dp(this,n);}
    private TextView text(String value,int size,int color){
        TextView t=new TextView(this);t.setText(value);t.setTextColor(color);
        t.setTextSize(size);t.setPadding(0,dp(4),0,dp(4));return t;
    }
    private LinearLayout panel(){
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(15),dp(13),dp(15),dp(13));
        p.setBackground(Ui.rounded(this,Ui.PANEL,16));return p;
    }
    private void addPanel(LinearLayout panel){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(14);body.addView(panel,p);
    }
    private LinearLayout.LayoutParams fullButton(){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.topMargin=dp(8);return p;
    }
    private TextView button(String label,boolean primary,Runnable action){
        TextView b=text(label,15,primary?Ui.BG:Ui.TEXT);
        b.setGravity(Gravity.CENTER);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setBackground(Ui.rounded(this,primary?Ui.PURPLE:Ui.KEY,10));
        b.setClickable(true);b.setFocusable(true);b.setOnClickListener(v->action.run());return b;
    }
    private String nativeText(){return GlyphCodec.toNative(editor.getText().toString());}
    private void refreshPreview(){
        if(editor==null||roman==null||preview==null)return;
        roman.setText(GlyphCodec.toRoman(editor.getText().toString()));
        preview.setText(nativeText());
    }
    private void copy(String s,String msg){
        ClipboardManager clipboard=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        if(clipboard!=null)clipboard.setPrimaryClip(ClipData.newPlainText("Zetario",s));
        Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
    }
    private void chooseImage(){
        pendingNative=nativeText();
        if(pendingNative.trim().isEmpty()){
            Toast.makeText(this,"Escribe algo primero.",Toast.LENGTH_SHORT).show();return;
        }
        if(pendingNative.length()>1000){
            Toast.makeText(this,"Guarda como imagen un máximo de 1000 caracteres.",Toast.LENGTH_LONG).show();return;
        }
        Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_TITLE,"Escritura_Zetaria.png");
        startActivityForResult(intent,SAVE_IMAGE);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=SAVE_IMAGE||result!=RESULT_OK||data==null||data.getData()==null)return;
        String value=pendingNative==null?nativeText():pendingNative;Bitmap bitmap=null;
        try{
            TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG);
            paint.setTypeface(currentFont);paint.setTextSize(62);paint.setColor(Ui.GOLD);
            int width=1080,padding=60;
            StaticLayout layout=StaticLayout.Builder.obtain(value,0,value.length(),paint,width-2*padding)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(16,1.0f).build();
            int height=layout.getHeight()+2*padding;
            if(height>4600)throw new IllegalArgumentException("Texto demasiado largo");
            bitmap=Bitmap.createBitmap(width,Math.max(height,220),Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bitmap);c.drawColor(Ui.BG);c.translate(padding,padding);layout.draw(c);
            try(OutputStream out=getContentResolver().openOutputStream(data.getData())){
                if(out==null||!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw new IllegalStateException("No se pudo guardar");
            }
            Toast.makeText(this,"Imagen PNG guardada.",Toast.LENGTH_LONG).show();
        }catch(Exception e){Toast.makeText(this,"No se pudo guardar la imagen. Prueba con un texto más corto.",Toast.LENGTH_LONG).show();}
        finally{if(bitmap!=null)bitmap.recycle();pendingNative=null;}
    }
}
