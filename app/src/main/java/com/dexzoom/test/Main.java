package com.dexzoom.test;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.graphics.*;
import android.hardware.display.DisplayManager;
import android.view.Display;
import android.widget.*;
import android.accessibilityservice.AccessibilityService;
public class Main extends Activity {
 TextView status; Spinner selector; ImageView image; Display[] displays; Bitmap bitmap; boolean busy;
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setBackgroundColor(Color.BLACK);l.setPadding(16,16,16,16);setContentView(l);
 status=new TextView(this);status.setTextColor(Color.WHITE);status.setTextSize(24);l.addView(status);
 displays=getSystemService(DisplayManager.class).getDisplays();String[] names=new String[displays.length];int selected=0;for(int i=0;i<displays.length;i++){names[i]=displays[i].getName()+" / ID "+displays[i].getDisplayId();if(displays[i].getDisplayId()==getDisplay().getDisplayId())selected=i;}
 selector=new Spinner(this);selector.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names){public android.view.View getView(int p,android.view.View v,android.view.ViewGroup parent){TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(Color.WHITE);t.setTextSize(24);return t;}});l.addView(selector);selector.setSelection(selected);
 button(l,"Разрешить специальные возможности",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button(l,"Один снимок ×2",()->shot());button(l,"Сброс",()->{clear();status.setText("Снимок удалён");});
 image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);l.addView(image,new LinearLayout.LayoutParams(-1,0,1));status.setText("Выберите внешний дисплей. Только один снимок, без видеозахвата.");}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextSize(26);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff303030));b.setAllCaps(false);l.addView(b);b.setOnClickListener(v->r.run());}
 void clear(){image.setImageDrawable(null);if(bitmap!=null){bitmap.recycle();bitmap=null;}}
 void shot(){if(busy)return;if(Zoom.instance==null){status.setText("Включите службу DeX Zoom");return;}int id=displays[selector.getSelectedItemPosition()].getDisplayId();busy=true;status.setText("Снимок дисплея "+id);try{Zoom.instance.takeScreenshot(id,getMainExecutor(),new AccessibilityService.TakeScreenshotCallback(){
 public void onFailure(int code){busy=false;status.setText("Дисплей "+id+": ошибка "+code);}
 public void onSuccess(AccessibilityService.ScreenshotResult result){busy=false;android.hardware.HardwareBuffer buffer=result.getHardwareBuffer();Bitmap source=null;try{if(isDestroyed())return;source=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace()).copy(Bitmap.Config.ARGB_8888,false);int w=source.getWidth(),h=source.getHeight();clear();bitmap=Bitmap.createBitmap(source,w/4,h/4,Math.max(1,w/2),Math.max(1,h/2));image.setImageBitmap(bitmap);status.setText("Дисплей "+id+": снимок "+w+" × "+h+"; центр ×2");}catch(Exception e){status.setText(e.toString());}finally{if(source!=null&&source!=bitmap)source.recycle();buffer.close();}}
 });}catch(Exception e){busy=false;status.setText(e.toString());}}
 protected void onDestroy(){clear();super.onDestroy();}
}