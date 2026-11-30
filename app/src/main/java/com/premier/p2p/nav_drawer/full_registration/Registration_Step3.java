package com.premier.p2p.nav_drawer.full_registration;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.Reg3Config;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Registration_Step3 extends AppCompatActivity {

    MyTextView btnNext3,btnBack;
    MyEditText txtBankName,txtBankAcNo,txtCardNo,txtBranchName,txtBankAddress;

    private ProgressDialog loading;
    ImageView imgBack;
    String userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration__step3);
        btnNext3=(MyTextView)findViewById(R.id.btnBankNext);

        txtBankName=(MyEditText)findViewById(R.id.txtBankName);
        txtBankAcNo=(MyEditText)findViewById(R.id.txtBankAcNo);
        txtCardNo=(MyEditText)findViewById(R.id.txtCardNo);
        txtBranchName=(MyEditText)findViewById(R.id.txtBranchName);
        txtBankAddress=(MyEditText)findViewById(R.id.txtBankAddress);
//        txtBankName=(MyEditText)findViewById(R.id.txtBankName);


        imgBack=(ImageView)findViewById(R.id.signinback);

        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        btnBack=(MyTextView)findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Registration_Step3.this,Registration_Step2.class);
                startActivity(intent);

            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Registration_Step3.this,Registration_Step2.class);
                startActivity(intent);

            }
        });


        btnNext3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               sendDataToserver();
            }
        });
    }

    private void sendDataToserver() {
        //Getting values from edit texts
        final String bankName = txtBankName.getText().toString().trim();
        final String ac_no = txtBankAcNo.getText().toString().trim();
        final String card_no = txtCardNo.getText().toString().trim();
        final String branch_name = txtBranchName.getText().toString().trim();
        final String bank_address = txtBankAddress.getText().toString().trim();



        //Checking  field/validation
        if (bankName.isEmpty()) {
            txtBankName.setError("Please enter bank name !");
            requestFocus(txtBankName);
        } else if (ac_no.isEmpty()) {
            txtBankAcNo.setError("Please enter bank ac no !");
            requestFocus(txtBankAcNo);
        } else if (card_no.isEmpty()) {
            txtCardNo.setError("Please enter your card no name !");
            requestFocus(txtCardNo);
        }


        //Checking username field/validation
        else  if (branch_name.isEmpty()) {
            txtBranchName.setError("Please enter branch name !");
            requestFocus(txtBranchName);
        }

        //Checking username field/validation
        else  if (bank_address.isEmpty()) {
            txtBankAddress.setError("Please enter bank address!");
            requestFocus(txtBankAddress);
        }



        //showing progress dialog
        else {
            loading = new ProgressDialog(this);
            loading.setIcon(R.drawable.wait_icon);
            loading.setTitle("Step 3");
            loading.setMessage("Please wait....");
            loading.show();

            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, Reg3Config.STEP3_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);
                            Log.d("RESPONSE", userCell);


                            //If we are getting success from server
                            if (response.equalsIgnoreCase(Reg3Config.STEP3_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity


                                Intent intent = new Intent(Registration_Step3.this, Registration_Step4.class);
                                Toasty.success(Registration_Step3.this, "Step 3 successful", Toast.LENGTH_SHORT).show();
                                startActivity(intent);

                                finish();



                            }

                            else if (response.equalsIgnoreCase(Reg3Config.STEP3_ERROR))
                            {

                                loading.dismiss();
                                Toasty.error(Registration_Step3.this, "Error!!", Toast.LENGTH_SHORT).show();


                            }

                            else
                            {

                                loading.dismiss();
                                Toasty.error(Registration_Step3.this, "Network Error", Toast.LENGTH_SHORT).show();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toasty.error(Registration_Step3.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(Reg3Config.KEY_BANK_NAME, bankName);
                    params.put(Reg3Config.KEY_AC_NO, ac_no);
                    params.put(Reg3Config.KEY_CARD_NO, card_no);
                    params.put(Reg3Config.KEY_BRANCH_NAME,branch_name);
                    params.put(Reg3Config.KEY_BANK_ADDRESS,bank_address);
                    params.put(Reg3Config.KEY_CELL, userCell);



                    //returning parameter
                    return params;
                }
            };

            //Adding the string request to the queue
            RequestQueue requestQueue = Volley.newRequestQueue(this);
            requestQueue.add(stringRequest);


        }

    }

    //for request focus

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

}
