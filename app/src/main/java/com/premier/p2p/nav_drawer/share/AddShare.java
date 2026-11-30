package com.premier.p2p.nav_drawer.share;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.utility.Constants;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class AddShare extends AppCompatActivity {

    MyEditText txtPurpose, txtTotalAmount;
    MyTextView btnSubmit;
    public int  mode=0;
    private ProgressDialog loading;

    String purpose,amount,ShareType;




    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER = "share_number";


    String userCell,getStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_share);

        txtPurpose =(MyEditText)findViewById(R.id.txtPurpose);
        txtTotalAmount =(MyEditText)findViewById(R.id.txtTotalAmount);
        btnSubmit=(MyTextView)findViewById(R.id.btnSubmit);


        ShareType=getIntent().getExtras().getString("share_type");

        Log.d("share type",ShareType);

        //for company
        getStatus=""+getIntent().getExtras().getString("status");

        Log.d("getstatus",getStatus);



        if (getStatus.equals(""))
        {
            getStatus="0";
        }

        SharedPreferences sharedPreferences,prefMode;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;



        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Share");

        prefMode=getSharedPreferences(Constants.PREFS_MEMBER_ACTIVE,Context.MODE_PRIVATE);
        mode=prefMode.getInt(Constants.MODE,0);


        if (getStatus.equals("1"))
        {
            mode=1;
        }

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


               purpose=txtPurpose.getText().toString();
               amount=txtTotalAmount.getText().toString();
                //Checking usercell field/validation
                if (amount.isEmpty()) {
                    txtTotalAmount.setError("Amount can't be empty! !");
                    requestFocus(txtTotalAmount);
                }

               else if (purpose.isEmpty()) {
                    txtPurpose.setError("Please write your share purpose! !");
                    requestFocus(txtPurpose);
                }


                else if (mode == 0) {
                    Toasty.error(AddShare.this, "Please Complete Full Registration!", Toast.LENGTH_SHORT).show();
                }


               else if (mode == 3) {
                    Toasty.error(AddShare.this, "Account Pending. Wait for admin approval!", Toast.LENGTH_SHORT).show();
                }

                else if (mode == 2) {
                    Toasty.error(AddShare.this, "Your account is rejected!", Toast.LENGTH_SHORT).show();
                }


                else if(mode==1){

                    AlertDialog.Builder builder = new AlertDialog.Builder(AddShare.this);

                    new AlertDialog.Builder(AddShare.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Want to submit ?")
                            .setCancelable(false)
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {


                                    // Perform Your Task Here--When Yes Is Pressed.
                                     //sendDataToServer();




                                    Intent intent=new Intent(AddShare.this,ShareInfo.class);
                                    intent.putExtra("purpose",purpose);
                                    intent.putExtra("total_amount",amount);
                                    intent.putExtra("share_type",ShareType);
                                    startActivity(intent);

                                    txtPurpose.setText("");
                                    txtTotalAmount.setText("");

                                    dialog.cancel();
                                }
                            })
                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    // Perform Your Task Here--When No is pressed
                                    dialog.cancel();
                                }
                            }).show();


                }


                else
                {
                    Toasty.error(AddShare.this, "Something Wrong !", Toast.LENGTH_SHORT).show();
                }
            }
        });



    }




    //for request focus
    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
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
