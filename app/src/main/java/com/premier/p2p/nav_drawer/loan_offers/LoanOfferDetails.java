package com.premier.p2p.nav_drawer.loan_offers;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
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
import com.premier.p2p.utility.Constants;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class LoanOfferDetails extends AppCompatActivity {

    MyTextView txtAmount,txtLoanId,txtLoanId2,txtPercentage,txtCell,txtDuration,btnApply;
    private ProgressDialog loading;
    public  String getCell,getLoanId,getAmount,getPercentage,getDuration,userCell;


    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PERCENTAGE = "percentage";
    public static final String KEY_DURATION = "duration";
    public static final String KEY_CELL = "cell";
    public static final String KEY_LOAN_ID = "loan_id";
    public static final String KEY_OWNER_CELL = "owner_cell";

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/apply_loan.php";

    public int  mode=0;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_offer_details);

        txtLoanId=(MyTextView)findViewById(R.id.txtLoanId);
        txtLoanId2=(MyTextView)findViewById(R.id.txtLoanId2);
        txtAmount=(MyTextView)findViewById(R.id.txtAmount);
        txtCell=(MyTextView)findViewById(R.id.txtCell);
        txtPercentage=(MyTextView)findViewById(R.id.txtPercentage);
        txtDuration=(MyTextView)findViewById(R.id.txtDuration);
        btnApply=(MyTextView)findViewById(R.id.btnApply);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Offer Details");

        SharedPreferences sharedPreferences,prefMode;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;

        prefMode=getSharedPreferences(Constants.PREFS_MEMBER_ACTIVE,Context.MODE_PRIVATE);

        mode=prefMode.getInt(Constants.MODE,0);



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
       // txtCell.setText(getCell);

        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (mode == 0) {
                    Toasty.error(LoanOfferDetails.this, "Please Complete Full Registration!", Toast.LENGTH_SHORT).show();
                }

                else if (mode == 2) {
                    Toasty.error(LoanOfferDetails.this, "Your account is rejected!", Toast.LENGTH_SHORT).show();
                }

                else if(mode==1) {

                AlertDialog.Builder builder = new AlertDialog.Builder(LoanOfferDetails.this);

                new AlertDialog.Builder(LoanOfferDetails.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("Are you want to apply for loan?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer();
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
                    Toasty.error(LoanOfferDetails.this, "Something wrong", Toast.LENGTH_SHORT).show();
                }

            }
        });



    }


    public void sendDataToServer()
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Apply Loan");
        loading.setMessage("Please wait....");
        loading.show();


        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, DATA_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


                        //for track response in logcat
                        Log.d("RESPONSE", response);
                       // Log.d("RESPONSE", userCell);


                        //If we are getting success from server
                        if (response.equalsIgnoreCase("success")) {


                            loading.dismiss();
                            //Starting profile activity


                            // Intent intent = new Intent(getActivity(), Registration_Step2.class);
                            Toasty.success(LoanOfferDetails.this, " Successful", Toast.LENGTH_SHORT).show();
                            //startActivity(intent);


                            finish();



                        }


                        else if(response.equalsIgnoreCase("limit_over"))
                        {
                            loading.dismiss();
                            Toasty.error(LoanOfferDetails.this, "You can't apply for loan! Maximum 3 loans are allowed", Toast.LENGTH_SHORT).show();
                        }
                        else if(response.equalsIgnoreCase("exists"))
                        {
                            loading.dismiss();
                            Toasty.warning(LoanOfferDetails.this, "You can't apply for loan!", Toast.LENGTH_SHORT).show();
                        }

                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(LoanOfferDetails.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(LoanOfferDetails.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(LoanOfferDetails.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_AMOUNT, getAmount);
                params.put(KEY_PERCENTAGE, getPercentage);
                params.put(KEY_DURATION, getDuration);
                params.put(KEY_CELL, userCell);
                params.put(KEY_OWNER_CELL, getCell);
                params.put(KEY_LOAN_ID, getLoanId);

                Log.d("Loan ID",getLoanId);

                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(LoanOfferDetails.this);
        requestQueue.add(stringRequest);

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
