package com.dexzoom.test;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
public class Zoom extends AccessibilityService {
 static Zoom instance;
 protected void onServiceConnected(){instance=this;}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){}
 public void onDestroy(){instance=null;super.onDestroy();}
}