package com.premier.p2p.admin;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.premier.p2p.R;
import com.premier.p2p.admin.all_loans.All_Loans;
import com.premier.p2p.admin.company_request.Company_Request;
import com.premier.p2p.admin.current_loan.Current_Loan;
import com.premier.p2p.admin.current_share.Admin_Current_Share;
import com.premier.p2p.admin.general_members.General_Members;
import com.premier.p2p.admin.member_list.Member_List;
import com.premier.p2p.admin.search.Search_Activity;
import com.premier.p2p.admin.share_info.Share_Info;
import com.premier.p2p.signin.SignInActivity;

public class AdminHomeActivity extends AppCompatActivity {

    //for double back press to exit
    private static final int TIME_DELAY = 2000;
    private static long back_pressed;

    ImageView btnAllShare,btnCompanyRequest,btnCompanyList,btnCurrentShare,btnMember,btnSearch, btnGeneralMembers,btnLogout,btnAllLoans,btnCurrentLoan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        btnMember=(ImageView)findViewById(R.id.btnMember);
        btnGeneralMembers =(ImageView)findViewById(R.id.btnGeneralMembers);
        btnLogout=(ImageView)findViewById(R.id.btnLogout);
        btnAllLoans=(ImageView)findViewById(R.id.btnAllLoans);
        btnCurrentLoan=(ImageView)findViewById(R.id.btnCurrentLoan) ;
        btnSearch=(ImageView)findViewById(R.id.btnSearch);

        btnAllShare=(ImageView)findViewById(R.id.btnAllShare) ;
        btnCurrentShare=(ImageView)findViewById(R.id.btnCurrentShare);

        btnCompanyRequest=(ImageView)findViewById(R.id.btnCompanyRequest);
        btnCompanyList=(ImageView)findViewById(R.id.btnCompanyList);


//For action bar
        ActionBar actionBar = getSupportActionBar();
        actionBar.setLogo(R.mipmap.ic_launcher);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setTitle("Admin Panel");



        btnCompanyRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, Company_Request.class);
                intent.putExtra("company","all");
                startActivity(intent);
            }
        });



        btnCompanyList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, Company_Request.class);
                intent.putExtra("company","active");
                startActivity(intent);
            }
        });

        btnCurrentShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(AdminHomeActivity.this, Admin_Current_Share.class);
                startActivity(intent);

            }
        });


        btnAllShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(AdminHomeActivity.this, Share_Info.class);
                startActivity(intent);

            }
        });

        btnGeneralMembers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, General_Members.class);
                startActivity(intent);
            }
        });


        btnMember.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, Member_List.class);
                startActivity(intent);


            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, Search_Activity.class);
                startActivity(intent);


            }
        });

        btnAllLoans.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, All_Loans.class);
                startActivity(intent);
            }
        });

        btnCurrentLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, Current_Loan.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(AdminHomeActivity.this, SignInActivity.class);
                //To clear all activities,when we backpress, others activities not shows
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });
    }



    //double backpress to exit
    @Override
    public void onBackPressed() {
        if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
            super.onBackPressed();
        } else {
            Toast.makeText(this, "Press once again to exit!",
                    Toast.LENGTH_SHORT).show();
        }
        back_pressed = System.currentTimeMillis();
    }
}
