package com.example.employee_management_app;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;

/** One effective bank account per employee; employees submit, HR reviews. */
public class BankAccountsActivity extends AppCompatActivity {
    private EditText bankName, bankAccount;
    private TextView current, status;
    private Button submit;
    private LinearLayout queue;
    private boolean pending;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root=HrUi.page(this,"Tài khoản ngân hàng");
        LinearLayout intro=HrUi.card(root);
        HrUi.title(intro,"Thông tin nhận lương của tôi");
        HrUi.label(intro,"Mỗi nhân viên có một tài khoản đang có hiệu lực. Thay đổi chỉ được áp dụng sau khi HR duyệt.");

        LinearLayout card=HrUi.card(root);
        HrUi.title(card,"Tài khoản đang lưu");
        current=HrUi.label(card,"Đang tải…");
        status=HrUi.label(card,"");
        bankName=HrUi.input(card,"Tên ngân hàng (ví dụ: Vietcombank)");
        bankName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
        bankAccount=HrUi.input(card,"Số tài khoản (6–34 chữ số)");
        bankAccount.setInputType(InputType.TYPE_CLASS_NUMBER);
        bankAccount.setFilters(new InputFilter[]{new InputFilter.LengthFilter(34)});
        submit=HrUi.button(card,"Gửi HR duyệt",this::submit);
        HrUi.secondary(card,"Tải lại",this::load);

        if(HrUi.hr(this)){
            HrUi.section(root,"Yêu cầu chờ HR duyệt");
            queue=new LinearLayout(this);
            queue.setOrientation(LinearLayout.VERTICAL);
            root.addView(queue);
        }
    }

    @Override protected void onResume(){super.onResume();if(current!=null)load();}

    private void load(){
        HrUi.call(this,HrUi.api(this).bankMine(),data->{
            Map<String,Object> info=HrUi.map(data);
            String approvedName=HrUi.s(info.get("bank_name"));
            String approvedAccount=HrUi.s(info.get("bank_account"));
            current.setText(approvedAccount.isEmpty()?"Chưa có tài khoản được lưu":
                    (approvedName.isEmpty()?"Chưa có tên ngân hàng · ":approvedName+" · ")+approvedAccount);
            String state=HrUi.s(info.get("status"));
            pending="pending".equals(state);
            if(pending){
                status.setText("Đang chờ HR duyệt: "+HrUi.s(info.get("requested_bank_name"))
                        +" · "+HrUi.s(info.get("requested_bank_account")));
            }else if("rejected".equals(state)){
                status.setText("HR yêu cầu sửa lại: "+HrUi.s(info.get("review_note")));
            }else if("approved".equals(state)){
                status.setText("Thông tin ngân hàng đã được HR duyệt.");
            }else{
                status.setText(approvedAccount.isEmpty()?"Nhập thông tin và gửi HR duyệt.":
                        "Thông tin cũ chưa có tên ngân hàng; vui lòng gửi đủ hai mục để HR xác nhận.");
            }
            bankName.setText("rejected".equals(state)?HrUi.s(info.get("requested_bank_name")):approvedName);
            bankAccount.setText("rejected".equals(state)?HrUi.s(info.get("requested_bank_account")):approvedAccount);
            bankName.setEnabled(!pending);bankAccount.setEnabled(!pending);
            submit.setEnabled(!pending);
            submit.setVisibility(pending?View.GONE:View.VISIBLE);
        });
        if(queue!=null)loadQueue();
    }

    private void submit(){
        if(pending)return;
        String name=bankName.getText().toString().trim();
        String account=bankAccount.getText().toString().trim();
        if(name.isEmpty()||name.length()>100){bankName.setError("Nhập tên ngân hàng (tối đa 100 ký tự)");return;}
        if(!account.matches("[0-9]{6,34}")){bankAccount.setError("Số tài khoản gồm 6–34 chữ số");return;}
        new AlertDialog.Builder(this)
                .setTitle("Gửi thông tin ngân hàng?")
                .setMessage(name+" · "+account+"\nHR sẽ kiểm tra trước khi thông tin có hiệu lực.")
                .setNegativeButton("Hủy",null)
                .setPositiveButton("Gửi",(dialog,which)->{
                    Map<String,Object> body=new HashMap<>();
                    body.put("bank_name",name);body.put("bank_account",account);
                    HrUi.call(this,HrUi.api(this).submitBank(body),result->{
                        android.widget.Toast.makeText(this,"Đã gửi HR duyệt",android.widget.Toast.LENGTH_SHORT).show();
                        load();
                    });
                }).show();
    }

    private void loadQueue(){
        HrUi.call(this,HrUi.api(this).pendingBanks(),data->{
            queue.removeAllViews();
            java.util.List<Map<String,Object>> items=HrUi.rows(data);
            if(items.isEmpty()){HrUi.label(queue,"Không có yêu cầu chờ duyệt.");return;}
            for(Map<String,Object> item:items){
                int employeeId=HrUi.n(item.get("employee_id"));
                int version=HrUi.n(item.get("version"));
                LinearLayout card=HrUi.card(queue);
                HrUi.title(card,HrUi.s(item.get("full_name"))+" · #"+employeeId);
                HrUi.label(card,"Phòng: "+HrUi.s(item.get("department_name"))
                        +" · Gửi lúc: "+HrUi.s(item.get("requested_at")));
                HrUi.label(card,"Đề nghị: "+HrUi.s(item.get("bank_name"))+" · "+HrUi.s(item.get("bank_account")));
                String oldAccount=HrUi.s(item.get("current_bank_account"));
                if(!oldAccount.isEmpty())HrUi.label(card,"Đang lưu: "
                        +HrUi.s(item.get("current_bank_name"))+" · "+oldAccount);
                if(employeeId==TokenManager.getInstance(this).getUserId()){
                    HrUi.label(card,"Bạn không thể tự duyệt yêu cầu của mình.");
                }else{
                    HrUi.button(card,"Duyệt",()->new AlertDialog.Builder(this)
                            .setTitle("Xác nhận tài khoản ngân hàng")
                            .setMessage(HrUi.s(item.get("full_name"))+"\n"
                                    +HrUi.s(item.get("bank_name"))+" · "+HrUi.s(item.get("bank_account")))
                            .setNegativeButton("Hủy",null)
                            .setPositiveButton("Duyệt",(dialog,which)->review(employeeId,version,"approved",""))
                            .show());
                    HrUi.secondary(card,"Từ chối",()->{
                        EditText note=new EditText(this);note.setHint("Lý do để nhân viên sửa lại");
                        LinearLayout wrap=new LinearLayout(this);
                        wrap.setPadding(HrUi.dp(this,18),0,HrUi.dp(this,18),0);wrap.addView(note);
                        new AlertDialog.Builder(this).setTitle("Từ chối yêu cầu")
                                .setView(wrap).setNegativeButton("Hủy",null)
                                .setPositiveButton("Từ chối",(dialog,which)->{
                                    String reason=note.getText().toString().trim();
                                    if(reason.isEmpty()){
                                        android.widget.Toast.makeText(this,"Cần nhập lý do từ chối",android.widget.Toast.LENGTH_LONG).show();
                                        return;
                                    }
                                    review(employeeId,version,"rejected",reason);
                                }).show();
                    });
                }
            }
        });
    }

    private void review(int employeeId,int version,String decision,String note){
        Map<String,Object> body=new HashMap<>();body.put("employee_id",employeeId);
        body.put("version",version);body.put("decision",decision);body.put("review_note",note);
        HrUi.call(this,HrUi.api(this).reviewBank(body),result->{
            android.widget.Toast.makeText(this,"Đã xử lý yêu cầu",android.widget.Toast.LENGTH_SHORT).show();
            load();
        });
    }
}
