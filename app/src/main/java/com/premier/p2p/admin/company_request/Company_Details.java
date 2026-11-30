package com.premier.p2p.admin.company_request;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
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
import com.premier.p2p.admin.AdminHomeActivity;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Company_Details extends AppCompatActivity {

    String getName,getValue,getCell,getEmail,getAddress,getStatus,getTradeLicence;
    MyTextView btnAccept,txtCompanyName,txtTradeLicence,txtCell,txtEmail,txtWarning,txtAddress;

    private ProgressDialog loading;

    private String KEY_CELL = "cell";
    private String KEY_STATUS = "status";



    public static final String COMPANY_ACCEPT_URL = "http://android.cseiiuc.cf/p2p/company_accept.php?cell=";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company__details);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Company Details");

        txtCompanyName=(MyTextView)findViewById(R.id.txtCompanyName);
        txtTradeLicence=(MyTextView)findViewById(R.id.txtTradeLicence);
        txtCell=(MyTextView)findViewById(R.id.txtCell);
        txtEmail=(MyTextView)findViewById(R.id.txtEmail);
        txtAddress=(MyTextView)findViewById(R.id.txtAddress);
        txtWarning=(MyTextView)findViewById(R.id.txtWarning);

        btnAccept=(MyTextView)findViewById(R.id.btnAccept);


        getValue=getIntent().getExtras().getString("value");
        getName=getIntent().getExtras().getString("name");
        getTradeLicence=getIntent().getExtras().getString("trade_licence");
        getAddress=getIntent().getExtras().getString("address");
        getCell=getIntent().getExtras().getString("cell");
        getEmail=getIntent().getExtras().getString("email");
        getStatus=getIntent().getExtras().getString("status");


        txtCompanyName.setText(getName);
        txtTradeLicence.setText(getTradeLicence);
        txtEmail.setText(getEmail);
        txtCell.setText(getCell);
        txtAddress.setText(getAddress);


       if(getValue.equals("active"))
       {
          btnAccept.setVisibility(View.INVISIBLE);
       }


        if(getStatus.equals("1"))
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: ACTIVE");
            txtWarning.setTextColor(Color.GREEN);

        }
        else
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: Not Activated");

        }



        btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                AlertDialog.Builder builder = new AlertDialog.Builder(Company_Details.this);

                new AlertDialog.Builder(Company_Details.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("want to active this member?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer(1);  //1 for accept, 0 for deactive
                                dialog.cancel();
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {
                                // Perform Your Task Here--When No is pressed
                                dialog.cancel();
                            }
                        }).show();

            }
        });

    }


    public void sendDataToServer(int value)
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Processing");
        loading.setMessage("Please wait....");
        loading.show();


        final int getValue=value;

        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, COMPANY_ACCEPT_URL,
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


                            Intent intent = new Intent(Company_Details.this, AdminHomeActivity.class);

                            startActivity(intent);
                            if(getValue==1)
                            {
                                Toasty.success(Company_Details.this, " Member Accepted Successfully!", Toast.LENGTH_SHORT).show();
                                Intent intent1=new Intent(Company_Details.this,AdminHomeActivity.class);
                                startActivity(intent1);
                            }
                            if (getValue==2)
                            {
                                Toasty.error(Company_Details.this, " Member Rejected!", Toast.LENGTH_SHORT).show();
                            }




                        }

                        else if(response.equalsIgnoreCase("exists"))
                        {
                            loading.dismiss();
                            Toasty.warning(Company_Details.this, "Exits", Toast.LENGTH_SHORT).show();
                        }

                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(Company_Details.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(Company_Details.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(Company_Details.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_CELL, getCell);
                params.put(KEY_STATUS,""+getValue);


                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(Company_Details.this);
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
