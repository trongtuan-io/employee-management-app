package com.example.employee_management_app;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Reports for the HR manager; uses the same cards and colours as HR Hub. */
public class HrReportsActivity extends AppCompatActivity {
    private static final int INK=Color.rgb(30,41,59), MUTED=Color.rgb(100,116,139);
    private static final int PURPLE=Color.rgb(79,70,229), TEAL=Color.rgb(13,148,136);
    private static final int RED=Color.rgb(220,38,38), AMBER=Color.rgb(217,119,6);
    private LinearLayout results;
    private Spinner years, months;
    private Call<JsonObject> activeCall;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(!HrUi.managerHr(this)){finish();return;}
        LinearLayout root=HrUi.page(this,"Báo cáo nhân sự HR");
        LinearLayout intro=HrUi.card(root);
        intro.setBackground(HrUi.shape(this,Color.rgb(238,242,255),0,16));
        HrUi.title(intro,"Tình hình nhân sự toàn công ty");
        HrUi.label(intro,"Theo dõi tuyển mới, nghỉ việc, thử việc và đi muộn theo phòng.");

        LinearLayout filters=HrUi.card(root);
        HrUi.title(filters,"Khoảng thời gian");
        LinearLayout filterRow=new LinearLayout(this);
        filterRow.setGravity(Gravity.CENTER_VERTICAL);filters.addView(filterRow);
        List<Integer> yearValues=new ArrayList<>();
        for(int y=Calendar.getInstance().get(Calendar.YEAR);y>=2000;y--)yearValues.add(y);
        years=new Spinner(this);
        years.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,yearValues));
        years.setContentDescription("Chọn năm báo cáo");
        filterRow.addView(years,new LinearLayout.LayoutParams(0,HrUi.dp(this,48),1));
        List<String> monthValues=new ArrayList<>();
        for(int m=1;m<=12;m++)monthValues.add("Tháng "+m);
        months=new Spinner(this);
        months.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,monthValues));
        months.setSelection(Calendar.getInstance().get(Calendar.MONTH));
        months.setContentDescription("Chọn tháng đi muộn");
        filterRow.addView(months,new LinearLayout.LayoutParams(0,HrUi.dp(this,48),1));
        HrUi.button(filters,"Xem báo cáo",this::load);
        HrUi.label(filters,"Biến động theo năm · đi muộn theo tháng · thử việc trong 30 ngày tới");
        results=new LinearLayout(this);results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results);load();
    }

    private void load(){
        if(activeCall!=null)activeCall.cancel();
        results.removeAllViews();HrUi.label(HrUi.card(results),"Đang tải số liệu nhân sự…");
        int year=(Integer)years.getSelectedItem(),month=months.getSelectedItemPosition()+1;
        activeCall=ApiClient.getClient(this).create(EmployeeApi.class).getHrReports(year,month);
        activeCall.enqueue(new Callback<JsonObject>(){
            @Override public void onResponse(Call<JsonObject> call,Response<JsonObject> response){
                if(isFinishing()||isDestroyed()||call!=activeCall)return;
                results.removeAllViews();
                if(!response.isSuccessful()||response.body()==null||!response.body().has("data")){
                    error(ApiError.message(response,"Không tải được báo cáo"));return;
                }
                render(year,month,response.body().getAsJsonObject("data"));
            }
            @Override public void onFailure(Call<JsonObject> call,Throwable failure){
                if(isFinishing()||isDestroyed()||call.isCanceled()||call!=activeCall)return;
                results.removeAllViews();error("Không kết nối được API báo cáo. Kiểm tra Laragon rồi thử lại.");
            }
        });
    }
    private void error(String message){
        LinearLayout card=HrUi.card(results);HrUi.title(card,"Chưa tải được số liệu");
        HrUi.label(card,message);HrUi.secondary(card,"Thử lại",this::load);
    }

    private void render(int year,int month,JsonObject data){
        JsonArray movement=data.getAsJsonArray("movement");
        JsonArray probation=data.getAsJsonArray("probation_ending");
        JsonArray departments=data.getAsJsonArray("late_by_department");
        int hired=0,left=0,late=0,attendance=0;
        for(int i=0;i<movement.size();i++){
            JsonObject x=movement.get(i).getAsJsonObject();hired+=x.get("hired").getAsInt();left+=x.get("left").getAsInt();
        }
        for(int i=0;i<departments.size();i++){
            JsonObject x=departments.get(i).getAsJsonObject();late+=x.get("late_count").getAsInt();attendance+=x.get("attendance_count").getAsInt();
        }
        LinearLayout top=new LinearLayout(this);results.addView(top);
        metric(top,"Tuyển mới "+year,hired,TEAL);metric(top,"Nghỉ việc "+year,left,RED);
        LinearLayout bottom=new LinearLayout(this);results.addView(bottom);
        metric(bottom,"Sắp hết thử việc",probation.size(),PURPLE);metric(bottom,"Lượt đi muộn T"+month,late,AMBER);

        LinearLayout chartCard=HrUi.card(results);
        HrUi.title(chartCard,"Biến động nhân sự · "+year);
        HrUi.label(chartCard,"Số nhân viên vào và nghỉ việc theo tháng");
        if (hired + left == 0) {
            TextView empty = new TextView(this);
            empty.setText("Chưa có biến động nhân sự trong năm đã chọn.");
            empty.setTextSize(14);
            empty.setTextColor(MUTED);
            empty.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, HrUi.dp(this, 96));
            chartCard.addView(empty, emptyParams);
        } else {
            LinearLayout legend=new LinearLayout(this);legend.setGravity(Gravity.CENTER_VERTICAL);chartCard.addView(legend);
            legend(legend,"Tuyển mới",TEAL);legend(legend,"Nghỉ việc",RED);
            BarChart chart=new BarChart(this);
            chartCard.addView(chart,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,HrUi.dp(this,260)));
            drawMovement(chart,movement);
        }

        LinearLayout probationCard=HrUi.card(results);
        HrUi.title(probationCard,"Sắp hết thử việc");
        HrUi.label(probationCard,"Trong 30 ngày tới · chạm để xem hồ sơ");
        if(probation.size()==0)HrUi.label(probationCard,"Chưa có nhân viên sắp hết thử việc.");
        for(int i=0;i<probation.size();i++)probationRow(probationCard,probation.get(i).getAsJsonObject());

        LinearLayout lateCard=HrUi.card(results);
        HrUi.title(lateCard,"Tỉ lệ đi muộn theo phòng");
        HrUi.label(lateCard,"Tháng "+month+"/"+year+" · lượt đi muộn / lượt chấm công");
        if(attendance>0)HrUi.status(lateCard,"Toàn công ty: "+percent(100f*late/attendance),false);
        if(departments.size()==0)HrUi.label(lateCard,"Chưa có dữ liệu chấm công trong tháng này.");
        for(int i=0;i<departments.size();i++)lateRow(lateCard,departments.get(i).getAsJsonObject());
    }

    private void metric(LinearLayout row,String label,int value,int color){
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(HrUi.dp(this,14),HrUi.dp(this,12),HrUi.dp(this,10),HrUi.dp(this,10));
        card.setBackground(HrUi.shape(this,Color.WHITE,Color.rgb(225,231,240),14));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,HrUi.dp(this,91),1);
        p.setMargins(HrUi.dp(this,3),HrUi.dp(this,3),HrUi.dp(this,3),HrUi.dp(this,4));row.addView(card,p);
        TextView number=new TextView(this);number.setText(String.valueOf(value));number.setTextSize(26);
        number.setTypeface(null,Typeface.BOLD);number.setTextColor(color);card.addView(number);
        TextView title=new TextView(this);title.setText(label);title.setTextSize(12);title.setTextColor(MUTED);card.addView(title);
    }
    private void legend(LinearLayout row,String label,int color){
        View dot=new View(this);dot.setBackground(HrUi.shape(this,color,0,4));
        LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(HrUi.dp(this,10),HrUi.dp(this,10));
        d.setMargins(0,0,HrUi.dp(this,5),0);row.addView(dot,d);
        TextView text=new TextView(this);text.setText(label);text.setTextSize(12);text.setTextColor(MUTED);
        LinearLayout.LayoutParams t=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        t.setMargins(0,0,HrUi.dp(this,18),0);row.addView(text,t);
    }
    private void drawMovement(BarChart chart,JsonArray values){
        List<BarEntry> joins=new ArrayList<>(),exits=new ArrayList<>();
        for(int i=0;i<12;i++){
            JsonObject x=i<values.size()?values.get(i).getAsJsonObject():null;
            joins.add(new BarEntry(i,x==null?0:x.get("hired").getAsInt()));
            exits.add(new BarEntry(i,x==null?0:x.get("left").getAsInt()));
        }
        BarDataSet j=new BarDataSet(joins,"Tuyển mới"),e=new BarDataSet(exits,"Nghỉ việc");
        j.setColor(TEAL);e.setColor(RED);j.setDrawValues(false);e.setDrawValues(false);
        BarData bars=new BarData(j,e);bars.setBarWidth(.35f);chart.setData(bars);chart.groupBars(0f,.2f,.05f);
        chart.getDescription().setEnabled(false);chart.getLegend().setEnabled(false);
        chart.setDrawGridBackground(false);chart.setDrawBorders(false);chart.setScaleEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setAxisMinimum(0);chart.getAxisLeft().setGranularity(1);
        chart.getAxisLeft().setTextColor(MUTED);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setAxisMinimum(0);chart.getXAxis().setAxisMaximum(12);
        chart.getXAxis().setGranularity(1);chart.getXAxis().setLabelCount(12,false);
        chart.getXAxis().setTextColor(MUTED);chart.getXAxis().setDrawGridLines(false);
        chart.getXAxis().setValueFormatter(new ValueFormatter(){
            @Override public String getFormattedValue(float value){int m=Math.round(value+.5f);return m>=1&&m<=12?"T"+m:"";}
        });
        chart.setExtraOffsets(0,8,8,4);chart.animateY(300);chart.invalidate();
    }
    private void probationRow(LinearLayout parent,JsonObject item){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0,HrUi.dp(this,11),0,HrUi.dp(this,11));parent.addView(row);
        LinearLayout names=new LinearLayout(this);names.setOrientation(LinearLayout.VERTICAL);
        row.addView(names,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
        TextView name=new TextView(this);name.setText(item.get("full_name").getAsString());
        name.setTextColor(INK);name.setTextSize(14);name.setTypeface(null,Typeface.BOLD);names.addView(name);
        String dept=item.get("department_name").isJsonNull()?"Chưa có phòng":item.get("department_name").getAsString();
        String date=item.get("probation_end_date").getAsString();
        TextView info=new TextView(this);info.setText(dept+" · Hết hạn "+formatDate(date));
        info.setTextColor(MUTED);info.setTextSize(12);names.addView(info);
        TextView due=new TextView(this);due.setText(daysLeft(date));due.setTextColor(PURPLE);
        due.setTextSize(12);due.setTypeface(null,Typeface.BOLD);row.addView(due);
        row.setClickable(true);row.setFocusable(true);
        row.setOnClickListener(v->{Intent intent=new Intent(this,HrDetailsActivity.class);
            intent.putExtra("EMPLOYEE_ID",item.get("id").getAsInt());startActivity(intent);});
        View divider=new View(this);divider.setBackgroundColor(Color.rgb(237,240,245));
        parent.addView(divider,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,HrUi.dp(this,1)));
    }
    private void lateRow(LinearLayout parent,JsonObject item){
        int late=item.get("late_count").getAsInt(),total=item.get("attendance_count").getAsInt();
        float rate=item.get("late_percent").getAsFloat();
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams h=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        h.setMargins(0,HrUi.dp(this,12),0,HrUi.dp(this,4));parent.addView(header,h);
        TextView name=new TextView(this);name.setText(item.get("department_name").getAsString());
        name.setTextColor(INK);name.setTextSize(14);name.setTypeface(null,Typeface.BOLD);
        header.addView(name,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
        TextView percent=new TextView(this);percent.setText(percent(rate));percent.setTextSize(14);
        percent.setTypeface(null,Typeface.BOLD);percent.setTextColor(rate>=20?AMBER:TEAL);header.addView(percent);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);bar.setProgress(Math.round(rate*10));
        bar.setProgressTintList(ColorStateList.valueOf(rate>=20?AMBER:TEAL));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.rgb(237,240,245)));
        parent.addView(bar,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,HrUi.dp(this,8)));
        TextView detail=new TextView(this);detail.setText(late+" / "+total+" lượt chấm công đi muộn");
        detail.setTextSize(11);detail.setTextColor(MUTED);parent.addView(detail);
    }
    private String percent(float value){return String.format(Locale.getDefault(),"%.1f%%",value);}
    private String formatDate(String iso){
        try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(iso);
            return new SimpleDateFormat("dd/MM/yyyy",Locale.getDefault()).format(d);
        }catch(Exception ignored){return iso;}
    }
    private String daysLeft(String iso){
        try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(iso);
            long days=(d.getTime()-System.currentTimeMillis())/86400000L+1;
            return days<=0?"Hôm nay":"Còn "+days+" ngày";
        }catch(Exception ignored){return "";}
    }
    @Override protected void onDestroy(){if(activeCall!=null)activeCall.cancel();super.onDestroy();}
}
