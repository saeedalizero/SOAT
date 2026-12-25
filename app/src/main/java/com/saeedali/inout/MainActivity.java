package com.saeedali.inout;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(246, 248, 245);
    private static final int INK = Color.rgb(31, 43, 38);
    private static final int MUTED = Color.rgb(112, 125, 117);
    private static final int GREEN = Color.rgb(48, 105, 83);
    private static final int PALE = Color.rgb(229, 239, 231);
    private SharedPreferences prefs;
    private Calendar selected = Calendar.getInstance();
    private int officeDaysPerWeek = 5;
    private LinearLayout page;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        prefs = getSharedPreferences("inout_attendance", MODE_PRIVATE);
        officeDaysPerWeek = prefs.getInt("office_days", 5);
        render();
    }

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private String key(Calendar c) { return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1, c.get(Calendar.DAY_OF_MONTH)); }
    private String status(Calendar c) { return prefs.getString(key(c), ""); }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void pad(View v, int l, int t, int r, int b) { v.setPadding(dp(l),dp(t),dp(r),dp(b)); }
    private void gap(LinearLayout parent, int h) { View v = new View(this); parent.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    private LinearLayout card() {
        LinearLayout c = vertical(); c.setBackground(shape(Color.WHITE,24)); pad(c,18,17,18,17);
        c.setElevation(dp(1)); return c;
    }
    private void add(LinearLayout parent, View child, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(bottom); parent.addView(child,p);
    }
    private Button button(String label, int bg, int fg) {
        Button b = new Button(this); b.setText(label); b.setTextSize(12); b.setAllCaps(false); b.setTextColor(fg);
        b.setBackground(shape(bg,18)); b.setMinHeight(dp(42)); b.setMinimumHeight(dp(42));
        b.setPadding(dp(10),0,dp(10),0); return b;
    }

    private void render() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        page = vertical(); pad(page,20,18,20,26); scroll.addView(page);
        setContentView(scroll);

        Calendar now = Calendar.getInstance();
        String today = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.getTime());
        TextView eyebrow = text("TODAY",12,GREEN,true); add(page,eyebrow,5);
        add(page,text(today,15,MUTED,false),18);
        TextView brand = text("InOut",32,INK,true); add(page,brand,18);

        LinearLayout progress = card();
        TextView progressLabel=text("OFFICE ATTENDANCE",11,MUTED,true); add(progress,progressLabel,8);
        int officeCount=countStatus("OFFICE",now.get(Calendar.YEAR),now.get(Calendar.MONTH));
        int target=scheduledDays(now.get(Calendar.YEAR),now.get(Calendar.MONTH));
        TextView big=text(officeCount+"",38,INK,true); add(progress,big,0);
        TextView sub=text("of "+target+" office days",15,MUTED,false); add(progress,sub,10);
        View track=new View(this); track.setBackground(shape(PALE,10));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(7)); tp.bottomMargin=dp(10); progress.addView(track,tp);
        TextView remaining=text(Math.max(0,target-officeCount)+" to go, "+remainingWorkdays(now)+" workdays left.",13,MUTED,false);
        add(progress,remaining,0); add(page,progress,14);

        LinearLayout metrics=horizontal();
        addMetric(metrics,countStatus("HOME",now.get(Calendar.YEAR),now.get(Calendar.MONTH))+"","Home days");
        addMetric(metrics,countStatus("LEAVE",now.get(Calendar.YEAR),now.get(Calendar.MONTH))+"","Leave days");
        addMetric(metrics,countStatus("HOLIDAY",now.get(Calendar.YEAR),now.get(Calendar.MONTH))+"","Holidays");
        add(page,metrics,14);

        LinearLayout hours=card();
        int officeHours=officeCount*6;
        add(hours,text("OFFICE HOURS",11,MUTED,true),7);
        add(hours,text(officeHours+"h",28,INK,true),0);
        add(page,hours,22);

        LinearLayout monthCard=card();
        Calendar month=(Calendar)selected.clone(); month.set(Calendar.DAY_OF_MONTH,1);
        LinearLayout monthHead=horizontal();
        TextView monthTitle=text(new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(month.getTime()),19,INK,true);
        monthHead.addView(monthTitle,new LinearLayout.LayoutParams(0,-2,1));
        Button prev=button("‹",PALE,GREEN), next=button("›",PALE,GREEN);
        LinearLayout.LayoutParams arrow=new LinearLayout.LayoutParams(dp(42),dp(40)); arrow.leftMargin=dp(5);
        monthHead.addView(prev,arrow); monthHead.addView(next,arrow);
        prev.setOnClickListener(v->{selected.add(Calendar.MONTH,-1);render();});
        next.setOnClickListener(v->{selected.add(Calendar.MONTH,1);render();});
        add(monthCard,monthHead,16);

        LinearLayout weekdays=horizontal();
        String[] names={"M","T","W","T","F","S","S"};
        for(String n:names){TextView w=text(n,12,MUTED,true); w.setGravity(Gravity.CENTER); weekdays.addView(w,new LinearLayout.LayoutParams(0,dp(30),1));}
        add(monthCard,weekdays,5);

        Calendar first=(Calendar)month.clone();
        int offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7;
        int max=month.getActualMaximum(Calendar.DAY_OF_MONTH);
        LinearLayout week=null;
        for(int cell=0;cell<offset+max;cell++){
            if(cell%7==0){week=horizontal(); add(monthCard,week,3);}
            final int day=cell-offset+1;
            TextView date;
            if(day<1 || day>max){date=text("",12,MUTED,false);}
            else {
                Calendar d=(Calendar)month.clone(); d.set(Calendar.DAY_OF_MONTH,day);
                String s=status(d);
                String label=String.valueOf(day)+(s.isEmpty()?"": " ·");
                date=text(label,13,s.equals("OFFICE")?Color.WHITE:INK,true);
                date.setGravity(Gravity.CENTER); date.setBackground(shape(s.equals("OFFICE")?GREEN:(day==now.get(Calendar.DAY_OF_MONTH)&&month.get(Calendar.MONTH)==now.get(Calendar.MONTH)&&month.get(Calendar.YEAR)==now.get(Calendar.YEAR)?PALE:Color.TRANSPARENT),16));
                date.setOnClickListener(v->{selected.set(Calendar.DAY_OF_MONTH,day); chooseStatus((Calendar)selected.clone());});
            }
            week.addView(date,new LinearLayout.LayoutParams(0,dp(42),1));
        }
        add(page,monthCard,14);

        LinearLayout setting=card();
        TextView settingTitle=text("Office days a week",16,INK,true); add(setting,settingTitle,4);
        TextView settingValue=text(officeDaysPerWeek+" days · Tap to change",13,MUTED,false); add(setting,settingValue,0);
        setting.setOnClickListener(v->chooseOfficeDays()); add(page,setting,14);

        LinearLayout save=horizontal(); save.setGravity(Gravity.CENTER);
        TextView saved=text("✓  Saved on this device",13,GREEN,true); save.addView(saved);
        add(page,save,18);

        LinearLayout nav=horizontal(); nav.setGravity(Gravity.CENTER);
        String[] tabs={"Today","Calendar","Summary","Settings"};
        for(int i=0;i<tabs.length;i++){
            final int index=i; Button b=button(tabs[i],i==0?PALE:Color.WHITE,i==0?GREEN:MUTED);
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(44),1); bp.leftMargin=dp(3); bp.rightMargin=dp(3); nav.addView(b,bp);
            b.setOnClickListener(v->{if(index==1){selected=Calendar.getInstance();render();}else if(index==2)showSummary();else if(index==3)chooseOfficeDays();else{selected=Calendar.getInstance();render();}});
        }
        add(page,nav,0);
    }

    private void addMetric(LinearLayout row,String value,String label){
        LinearLayout c=vertical(); c.setBackground(shape(Color.WHITE,20)); pad(c,12,14,8,14);
        add(c,text(value,25,INK,true),3); add(c,text(label,12,MUTED,false),0);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1); p.leftMargin=dp(3);p.rightMargin=dp(3);row.addView(c,p);
    }
    private int countStatus(String wanted,int year,int month){
        Calendar c=Calendar.getInstance(); c.set(year,month,1); int total=0,max=c.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int d=1;d<=max;d++){c.set(Calendar.DAY_OF_MONTH,d);if(wanted.equals(status(c)))total++;}
        return total;
    }
    private int scheduledDays(int year,int month){
        Calendar c=Calendar.getInstance(); c.set(year,month,1); int n=0,max=c.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int d=1;d<=max;d++){c.set(Calendar.DAY_OF_MONTH,d);int wd=(c.get(Calendar.DAY_OF_WEEK)+5)%7;if(wd<officeDaysPerWeek)n++;}
        return n;
    }
    private int remainingWorkdays(Calendar now){
        Calendar c=(Calendar)now.clone(); int n=0;
        int todayWeekday=(c.get(Calendar.DAY_OF_WEEK)+5)%7;
        if(todayWeekday<officeDaysPerWeek)n++;
        while(c.get(Calendar.DAY_OF_MONTH)<c.getActualMaximum(Calendar.DAY_OF_MONTH)){
            c.add(Calendar.DAY_OF_MONTH,1);int wd=(c.get(Calendar.DAY_OF_WEEK)+5)%7;if(wd<officeDaysPerWeek)n++;
        } return n;
    }
    private void chooseStatus(Calendar date){
        String[] options={"Office","Home","Leave","Holiday","Clear"};
        new AlertDialog.Builder(this).setTitle(new SimpleDateFormat("EEE, MMM d",Locale.getDefault()).format(date.getTime()))
            .setItems(options,(dialog,which)->{
                String[] values={"OFFICE","HOME","LEAVE","HOLIDAY",""};
                if(values[which].isEmpty())prefs.edit().remove(key(date)).apply();else prefs.edit().putString(key(date),values[which]).apply();
                Toast.makeText(this,"Saved.",Toast.LENGTH_SHORT).show();render();
            }).show();
    }
    private void chooseOfficeDays(){
        String[] options={"5 days (Mon–Fri)","6 days (Mon–Sat)","7 days"};
        new AlertDialog.Builder(this).setTitle("Office days a week").setSingleChoiceItems(options,officeDaysPerWeek-5,(d,w)->{
            officeDaysPerWeek=w+5;prefs.edit().putInt("office_days",officeDaysPerWeek).apply();d.dismiss();Toast.makeText(this,"Saved.",Toast.LENGTH_SHORT).show();render();
        }).setNegativeButton("Cancel",null).show();
    }
    private void showSummary(){
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),m=now.get(Calendar.MONTH);
        String summary="Office: "+countStatus("OFFICE",y,m)+" days\nHome: "+countStatus("HOME",y,m)+" days\nLeave: "+countStatus("LEAVE",y,m)+" days\nHolidays: "+countStatus("HOLIDAY",y,m)+"\nOffice hours: "+(countStatus("OFFICE",y,m)*6)+"h";
        new AlertDialog.Builder(this).setTitle("Monthly summary").setMessage(summary).setPositiveButton("Done",null).show();
    }
}
