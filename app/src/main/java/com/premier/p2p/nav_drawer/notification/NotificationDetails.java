package com.premier.p2p.nav_drawer.notification;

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

import java.util.HashMap;
import java.util.Map;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class NotificationDetails extends AppCompatActivity {


    MyTextView txtName,txtName2,txtAmount,txtPercentage,txtCell,txtDuration,btnAccept,btnReject;
    private ProgressDialog loading;
    public  String getCell,getLoanId,getAmount,getPercentage,getDuration,userCell,getBorrowerName;


    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/accept_loan.php";

    public static final String KEY_VALUE = "value";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PERCENTAGE = "percentage";
    public static final String KEY_LOAN_ID = "id";
    public static final String KEY_CELL = "cell";
    public static final String KEY_DURATION = "duration";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_details);

        txtName=(MyTextView)findViewById(R.id.txtLoanId);
        txtName2=(MyTextView)findViewById(R.id.txtName2);
        txtAmount=(MyTextView)findViewById(R.id.txtAmount);
        txtCell=(MyTextView)findViewById(R.id.txtCell);
        txtPercentage=(MyTextView)findViewById(R.id.txtPercentage);
        txtDuration=(MyTextView)findViewById(R.id.txtDuration);

        btnAccept=(MyTextView)findViewById(R.id.btnAccept);
        btnReject=(MyTextView)findViewById(R.id.btnReject);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Details");
        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;



        getBorrowerName=getIntent().getExtras().getString("borrower_name");
       // getCell=getIntent().getExtras().getString("cell");
        getAmount=getIntent().getExtras().getString("amount");
        getDuration=getIntent().getExtras().getString("duration");
        getPercentage=getIntent().getExtras().getString("percentage");
        getLoanId=getIntent().getExtras().getString("loan_id");

        txtName.setText(getBorrowerName);
        txtName2.setText(getBorrowerName);
        txtAmount.setText("Tk. "+getAmount);
        txtPercentage.setText(getPercentage+" %");
        txtDuration.setText(getDuration+" month");
        // txtCell.setText(getCell);


        btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               // Toast.makeText(NotificationDetails.this, "Accepted", Toast.LENGTH_SHORT).show();


                AlertDialog.Builder builder = new AlertDialog.Builder(NotificationDetails.this);

                new AlertDialog.Builder(NotificationDetails.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("Want to accept?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer("1");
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
        });


        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                AlertDialog.Builder builder = new AlertDialog.Builder(NotificationDetails.this);

                new AlertDialog.Builder(NotificationDetails.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("Want to Reject?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer("2");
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
        });
    }



    public void btnVisibility()
    {

        btnAccept.setVisibility(View.INVISIBLE);
        btnReject.setVisibility(View.INVISIBLE);

    }




    public void sendDataToServer(final String value)
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Accept Loan");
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


                            if(value.equals("2"))
                            {
                                // Intent intent = new Intent(getActivity(), Registration_Step2.class);
                                Toasty.error(NotificationDetails.this, " Rejected", Toast.LENGTH_SHORT).show();
                                finish();
                            }


                          else if(value.equals("1"))

                            {
                                Toasty.success(NotificationDetails.this, " Accepted", Toast.LENGTH_SHORT).show();
                                finish();

                            }


                        }




                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(NotificationDetails.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(NotificationDetails.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(NotificationDetails.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_LOAN_ID, getLoanId);
                params.put(KEY_CELL, userCell);
                params.put(KEY_VALUE, value);
                params.put(KEY_DURATION, getDuration);

                Log.d("loan id",getLoanId);
                Log.d("loan",userCell);
                Log.d("duration",getDuration);

                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(NotificationDetails.this);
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
