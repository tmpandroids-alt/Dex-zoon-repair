package com.dexzoom.test;
import android.app.Activity; import android.os.Bundle; import android.content.Intent; import android.provider.Settings; import android.widget.*; import android.hardware.display.DisplayManager; import android.view.Display; import android.accessibilityservice.AccessibilityService.MagnificationController;
public class Main extends Activity {
 TextView status; Spinner displays; Display[] list;
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(24,24,24,24); setContentView(l); status=new TextView(this); l.addView(status); displays=new Spinner(this); list=getSystemService(DisplayManager.class).getDisplays(); String[] names=new String[list.length]; int selected=0; for(int i=0;i<list.length;i++){names[i]=list[i].getName()+" / ID "+list[i].getDisplayId();if(list[i].getDisplayId()==getDisplay().getDisplayId())selected=i;} displays.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names)); l.addView(displays); displays.setSelection(selected); button(l,"Разрешить специальные возможности",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); button(l,"Увеличить",()->zoom(0.5f)); button(l,"Уменьшить",()->zoom(-0.5f)); button(l,"Тест 2×",()->zoom(100)); button(l,"Сброс",()->zoom(-100)); status.setText("Выберите дисплей и включите службу.");}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
 MagnificationController controller(int id) throws Exception {
 if(id==Display.DEFAULT_DISPLAY) return Zoom.instance.getMagnificationController();
 try {
 java.lang.reflect.Method m=android.accessibilityservice.AccessibilityService.class.getMethod("getMagnificationController",int.class);
 return (MagnificationController)m.invoke(Zoom.instance,id);
 } catch (ReflectiveOperationException | SecurityException e) {
 throw new UnsupportedOperationException("External display "+id+": magnification API unavailable or blocked",e);
 }
 }
 void zoom(float delta){if(Zoom.instance==null){status.setText("Служба не включена");return;} try{int id=list[displays.getSelectedItemPosition()].getDisplayId(); MagnificationController c=controller(id); float old=c.getScale(); float next=delta==100?2:Math.max(1,Math.min(5,old+delta)); boolean ok=delta==-100?c.reset(true):c.setScale(next,true); status.setText("Display "+id+": "+old+" → "+next+"; accepted="+ok);}catch(Exception e){status.setText(e.toString());}}
}