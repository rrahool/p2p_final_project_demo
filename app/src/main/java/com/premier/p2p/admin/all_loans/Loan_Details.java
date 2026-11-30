package com.premier.p2p.admin.all_loans;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;

import com.premier.p2p.R;

import customfonts.MyTextView;

public class Loan_Details extends AppCompatActivity {

    MyTextView txtAmount,txtLoanId,txtLoanId2,txtPercentage,txtCell,txtDuration,btnApply;
    private ProgressDialog loading;
    public  String getCell,getLoanId,getAmount,getPercentage,getDuration,userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan__details);

        txtLoanId=(MyTextView)findViewById(R.id.txtLoanId);
        txtLoanId2=(MyTextView)findViewById(R.id.txtLoanId2);
        txtAmount=(MyTextView)findViewById(R.id.txtAmount);
        txtCell=(MyTextView)findViewById(R.id.txtCell);
        txtPercentage=(MyTextView)findViewById(R.id.txtPercentage);
        txtDuration=(MyTextView)findViewById(R.id.txtDuration);
        btnApply=(MyTextView)findViewById(R.id.btnApply);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Loan Details");

        getCell=getIntent().getExtras().getString("cell");
        getAmount=getIntent().getExtras().getString("amount");
        getDuration=getIntent().getExtras().getString("duration");
        getPercentage=getIntent().getExtras().getString("percentage");
        getLoanId=getIntent().getExtras().getString("loan_id");

        txtLoanId.setText("Loan ID :"+getLoanId);
        txtLoanId2.setText(getLoanId);
        txtAmount.setText("Tk. "+getAmount);
        txtPercentage.setText(getPercentage+" %");
        txtDuration.setText(getDuration+" month");

    }


    //for back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // app icon in action bar clicked; goto parent activity.
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}
